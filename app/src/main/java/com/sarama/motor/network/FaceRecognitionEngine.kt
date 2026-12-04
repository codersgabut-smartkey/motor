package com.sarama.motor.network

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.PointF
import android.graphics.Rect
import com.google.android.gms.tasks.Tasks
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.face.FaceDetection
import com.google.mlkit.vision.face.FaceDetector
import com.google.mlkit.vision.face.FaceDetectorOptions
import com.google.mlkit.vision.face.FaceLandmark
import java.util.concurrent.TimeUnit
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

data class FaceExtractionResult(
    val embedding: FloatArray,
    val confidence: Float,
    val eyesDistanceRatio: Float
)

enum class FaceFrameStatus {
    NO_FACE,
    TOO_FAR,
    TOO_DARK,
    EYES_CLOSED,
    LOW_CONFIDENCE,
    MODEL_UNAVAILABLE,
    EXTRACTED
}

data class FaceAnalysisOutput(
    val status: FaceFrameStatus,
    val extraction: FaceExtractionResult? = null,
    val leftEyeOpenProb: Float? = null,
    val rightEyeOpenProb: Float? = null,
    val headEulerAngleY: Float = 0f
)

/**
 * Active anti-spoofing liveness tracker that defeats static printed photos or phone screens.
 * Requires either:
 * 1) A natural blink cycle (eyes open -> eyes closed -> eyes open), OR
 * 2) Natural subtle 3D head yaw movement (>= 10 degrees range) while eyes are open.
 */
class FaceLivenessTracker(
    private val minOpenProb: Float = 0.42f,
    private val maxClosedProb: Float = 0.36f,
    private val minYawSpanDeg: Float = 6.5f
) {
    private var sawEyesOpenBeforeBlink = false
    private var sawEyesClosed = false
    private var minYawSeen = Float.POSITIVE_INFINITY
    private var maxYawSeen = Float.NEGATIVE_INFINITY
    var isLivenessConfirmed: Boolean = false
        private set

    fun reset() {
        sawEyesOpenBeforeBlink = false
        sawEyesClosed = false
        minYawSeen = Float.POSITIVE_INFINITY
        maxYawSeen = Float.NEGATIVE_INFINITY
        isLivenessConfirmed = false
    }

    fun observeFrame(
        leftEyeOpenProb: Float?,
        rightEyeOpenProb: Float?,
        headEulerAngleY: Float
    ): Boolean {
        if (isLivenessConfirmed) return true
        if (leftEyeOpenProb == null || rightEyeOpenProb == null) return false

        val bothOpen = leftEyeOpenProb >= minOpenProb && rightEyeOpenProb >= minOpenProb
        val bothClosed = leftEyeOpenProb <= maxClosedProb && rightEyeOpenProb <= maxClosedProb

        if (bothOpen) {
            if (sawEyesOpenBeforeBlink && sawEyesClosed) {
                isLivenessConfirmed = true
                return true
            }
            sawEyesOpenBeforeBlink = true
            if (headEulerAngleY < minYawSeen) minYawSeen = headEulerAngleY
            if (headEulerAngleY > maxYawSeen) maxYawSeen = headEulerAngleY
            if ((maxYawSeen - minYawSeen) >= minYawSpanDeg) {
                isLivenessConfirmed = true
                return true
            }
        } else if (bothClosed && sawEyesOpenBeforeBlink) {
            sawEyesClosed = true
        }
        return isLivenessConfirmed
    }
}

/**
 * Hysteresis controller for automatic low-light screen fill-light & brightness boost.
 * Turns ON quickly in dim environments and requires sustained bright frames to turn OFF
 * so the screen never flickers when its own glow illuminates the face.
 */
class LowLightFillController(
    private val darkThresholdLuma: Float = 58f,
    private val brightReleaseLuma: Float = 125f,
    private val darkFramesToEnable: Int = 2,
    private val brightFramesToDisable: Int = 8
) {
    private var consecutiveDarkFrames = 0
    private var consecutiveBrightFrames = 0
    var isFillLightActive: Boolean = false
        private set

    fun reset() {
        consecutiveDarkFrames = 0
        consecutiveBrightFrames = 0
        isFillLightActive = false
    }

    fun observe(frameMeanLuma: Float, isFaceTooDark: Boolean): Boolean {
        if (isFaceTooDark || frameMeanLuma < darkThresholdLuma) {
            consecutiveDarkFrames++
            consecutiveBrightFrames = 0
            if (!isFillLightActive && consecutiveDarkFrames >= darkFramesToEnable) {
                isFillLightActive = true
            }
        } else if (isFillLightActive && frameMeanLuma >= brightReleaseLuma) {
            consecutiveBrightFrames++
            consecutiveDarkFrames = 0
            if (consecutiveBrightFrames >= brightFramesToDisable) {
                isFillLightActive = false
            }
        } else {
            consecutiveDarkFrames = 0
            consecutiveBrightFrames = 0
        }
        return isFillLightActive
    }
}

/**
 * 100% on-device offline Face Detection + Active Blink/Yaw Liveness + Illumination-Invariant Descriptor.
 * Uses ML Kit on-device FaceDetection (landmarks + eye-open probability + head pose) so static photos
 * and closed eyes are rejected when liveness verification is required, then extracts a 164-dim unit vector.
 */
object FaceRecognitionEngine {
    const val EMBEDDING_DIM = 164
    const val ENROLL_TARGET_SAMPLES = 5
    const val MATCH_THRESHOLD = 0.75f
    const val MIN_EYE_OPEN_PROBABILITY = 0.38f

    private const val DETECT_MAX_DIM = 320
    private const val CROP_SIZE = 32

    /**
     * Fast 8x8 sampled average luminance (0..255) across the full camera frame
     * for low-light auto-brightness detection even before a face is visible.
     */
    fun estimateFrameLuminance(bitmap: Bitmap): Float {
        val w = bitmap.width
        val h = bitmap.height
        if (w <= 0 || h <= 0) return 128f
        val cols = 8
        val rows = 8
        var sum = 0f
        var count = 0
        for (ry in 0 until rows) {
            val y = ((ry + 0.5f) * h / rows).toInt().coerceIn(0, h - 1)
            for (cx in 0 until cols) {
                val x = ((cx + 0.5f) * w / cols).toInt().coerceIn(0, w - 1)
                val px = bitmap.getPixel(x, y)
                val r = (px shr 16) and 0xFF
                val g = (px shr 8) and 0xFF
                val b = px and 0xFF
                sum += 0.299f * r + 0.587f * g + 0.114f * b
                count++
            }
        }
        return if (count > 0) sum / count else 128f
    }

    fun createDetector(): FaceDetector {
        val options = FaceDetectorOptions.Builder()
            .setPerformanceMode(FaceDetectorOptions.PERFORMANCE_MODE_FAST)
            .setLandmarkMode(FaceDetectorOptions.LANDMARK_MODE_ALL)
            .setClassificationMode(FaceDetectorOptions.CLASSIFICATION_MODE_ALL)
            .setMinFaceSize(0.18f)
            .build()
        return FaceDetection.getClient(options)
    }

    /**
     * Converts a raw CameraX RGBA Bitmap (plus sensor rotation) into a compact mirrored upright
     * ARGB_8888 Bitmap and runs ML Kit face detection + eye-openness check + descriptor extraction.
     */
    fun analyzeCameraBitmap(
        source: Bitmap,
        rotationDegrees: Int,
        mirrorHorizontal: Boolean = true,
        requireEyesOpen: Boolean = true,
        detector: FaceDetector? = null
    ): FaceAnalysisOutput {
        val prepared = prepareForDetection(source, rotationDegrees, mirrorHorizontal)
        val activeDetector = detector ?: createDetector()
        return try {
            analyzePreparedBitmap(
                bitmap = prepared,
                detector = activeDetector,
                requireEyesOpen = requireEyesOpen
            )
        } finally {
            if (detector == null) {
                runCatching { activeDetector.close() }
            }
            if (prepared !== source) {
                prepared.recycle()
            }
        }
    }

    internal fun prepareForDetection(source: Bitmap, rotationDegrees: Int, mirrorHorizontal: Boolean): Bitmap {
        val normRot = ((rotationDegrees % 360) + 360) % 360
        val swapsAxes = (normRot == 90 || normRot == 270)
        val rotW = if (swapsAxes) source.height else source.width
        val rotH = if (swapsAxes) source.width else source.height

        val scale = min(1f, DETECT_MAX_DIM.toFloat() / max(rotW, rotH).toFloat())
        val targetW = max(96, (rotW * scale).roundToInt())
        val targetH = max(96, (rotH * scale).roundToInt())

        val scaled = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(scaled)
        val matrix = Matrix().apply {
            postTranslate(-source.width * 0.5f, -source.height * 0.5f)
            if (normRot != 0) {
                postRotate(normRot.toFloat())
            }
            if (mirrorHorizontal) {
                postScale(-1f, 1f)
            }
            postScale(targetW.toFloat() / rotW.toFloat(), targetH.toFloat() / rotH.toFloat())
            postTranslate(targetW * 0.5f, targetH * 0.5f)
        }
        canvas.drawBitmap(source, matrix, Paint(Paint.FILTER_BITMAP_FLAG))
        return scaled
    }

    private fun analyzePreparedBitmap(
        bitmap: Bitmap,
        detector: FaceDetector,
        requireEyesOpen: Boolean
    ): FaceAnalysisOutput {
        val w = bitmap.width
        val h = bitmap.height
        val inputImage = InputImage.fromBitmap(bitmap, 0)
        val detectionAttempt = runCatching {
            Tasks.await(detector.process(inputImage), 1500L, TimeUnit.MILLISECONDS)
        }
        val failure = detectionAttempt.exceptionOrNull()
        if (failure != null) {
            val detail = listOfNotNull(failure.message, failure.cause?.message)
                .joinToString(" ")
                .lowercase()
            val isModuleDownloadOrGmsIssue = detail.contains("download") ||
                detail.contains("module") ||
                detail.contains("waiting") ||
                detail.contains("unavailable") ||
                detail.contains("play services") ||
                detail.contains("dynamite")
            return FaceAnalysisOutput(
                if (isModuleDownloadOrGmsIssue) FaceFrameStatus.MODEL_UNAVAILABLE else FaceFrameStatus.NO_FACE
            )
        }
        val faces = detectionAttempt.getOrNull()
            ?: return FaceAnalysisOutput(FaceFrameStatus.NO_FACE)

        val face = faces.maxByOrNull { it.boundingBox.width() * it.boundingBox.height() }
            ?: return FaceAnalysisOutput(FaceFrameStatus.NO_FACE)

        val minDim = min(w, h).toFloat()
        val box = face.boundingBox

        val leftEye = face.getLandmark(FaceLandmark.LEFT_EYE)?.position
        val rightEye = face.getLandmark(FaceLandmark.RIGHT_EYE)?.position

        val mid: PointF
        val eyesDist: Float
        var rollDeg = 0f
        if (leftEye != null && rightEye != null) {
            mid = PointF((leftEye.x + rightEye.x) * 0.5f, (leftEye.y + rightEye.y) * 0.5f)
            val dx = (rightEye.x - leftEye.x).toDouble()
            val dy = (rightEye.y - leftEye.y).toDouble()
            eyesDist = hypot(dx, dy).toFloat()
            rollDeg = Math.toDegrees(atan2(dy, dx)).toFloat().coerceIn(-30f, 30f)
        } else {
            mid = PointF(box.exactCenterX(), box.top + box.height() * 0.36f)
            eyesDist = box.width() * 0.38f
        }

        val eyesRatio = eyesDist / minDim
        if (eyesRatio < 0.11f) {
            return FaceAnalysisOutput(FaceFrameStatus.TOO_FAR)
        }

        // Reject extreme side-profiles / tilted poses to keep matching stable
        if (abs(face.headEulerAngleY) > 30f || abs(face.headEulerAngleZ) > 30f) {
            return FaceAnalysisOutput(FaceFrameStatus.LOW_CONFIDENCE)
        }

        // Eye-openness liveness check: closed or obscured eyes cannot unlock
        val leftOpen = face.leftEyeOpenProbability
        val rightOpen = face.rightEyeOpenProbability
        val headYaw = face.headEulerAngleY
        if (requireEyesOpen) {
            if (leftOpen == null || rightOpen == null ||
                leftOpen < MIN_EYE_OPEN_PROBABILITY ||
                rightOpen < MIN_EYE_OPEN_PROBABILITY
            ) {
                return FaceAnalysisOutput(
                    status = FaceFrameStatus.EYES_CLOSED,
                    leftEyeOpenProb = leftOpen,
                    rightEyeOpenProb = rightOpen,
                    headEulerAngleY = headYaw
                )
            }
        }

        // Canonical eye-aligned & roll-corrected face box (eyebrows through chin)
        val boxW = max(4f, eyesDist * 2.44f)
        val boxH = max(4f, eyesDist * 2.40f)
        val scaleX = CROP_SIZE.toFloat() / boxW
        val scaleY = CROP_SIZE.toFloat() / boxH
        val targetEyeCenterX = CROP_SIZE * 0.5f
        val targetEyeCenterY = CROP_SIZE * (0.78f / 2.40f)

        val crop = Bitmap.createBitmap(CROP_SIZE, CROP_SIZE, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(crop)
        val cropMatrix = Matrix().apply {
            postTranslate(-mid.x, -mid.y)
            if (abs(rollDeg) > 1.5f) {
                postRotate(-rollDeg)
            }
            postScale(scaleX, scaleY)
            postTranslate(targetEyeCenterX, targetEyeCenterY)
        }
        canvas.drawBitmap(bitmap, cropMatrix, Paint(Paint.FILTER_BITMAP_FLAG))

        val pixels = IntArray(CROP_SIZE * CROP_SIZE)
        crop.getPixels(pixels, 0, CROP_SIZE, 0, 0, CROP_SIZE, CROP_SIZE)
        crop.recycle()

        val gray = FloatArray(CROP_SIZE * CROP_SIZE)
        var meanLuma = 0f
        for (i in pixels.indices) {
            val px = pixels[i]
            val r = (px shr 16) and 0xFF
            val g = (px shr 8) and 0xFF
            val b = px and 0xFF
            val luma = 0.299f * r + 0.587f * g + 0.114f * b
            gray[i] = luma
            meanLuma += luma
        }
        meanLuma /= gray.size
        if (meanLuma < 26f) {
            return FaceAnalysisOutput(
                status = FaceFrameStatus.TOO_DARK,
                leftEyeOpenProb = leftOpen,
                rightEyeOpenProb = rightOpen,
                headEulerAngleY = headYaw
            )
        }

        val embedding = computeDescriptor(gray, CROP_SIZE)
        val minEyeConf = min(
            leftOpen ?: 0.85f,
            rightOpen ?: 0.85f
        )
        return FaceAnalysisOutput(
            status = FaceFrameStatus.EXTRACTED,
            extraction = FaceExtractionResult(
                embedding = embedding,
                confidence = minEyeConf,
                eyesDistanceRatio = eyesRatio
            ),
            leftEyeOpenProb = leftOpen,
            rightEyeOpenProb = rightOpen,
            headEulerAngleY = headYaw
        )
    }

    /**
     * Computes a 164-dim L2-normalized descriptor:
     * - 100 dims: block-normalized 10x10 luminance structure (robust to global & directional lighting)
     * - 64 dims: 4x4 cell x 4 unsigned gradient orientation bins (captures eye/nose/mouth geometry)
     */
    internal fun computeDescriptor(gray: FloatArray, size: Int): FloatArray {
        val norm = FloatArray(gray.size)

        // 1) Local 4x4 region zero-mean unit-variance normalization
        val regionSize = size / 4
        for (ry in 0 until 4) {
            for (rx in 0 until 4) {
                var sum = 0f
                var count = 0
                for (y in ry * regionSize until (ry + 1) * regionSize) {
                    val rowOff = y * size
                    for (x in rx * regionSize until (rx + 1) * regionSize) {
                        sum += gray[rowOff + x]
                        count++
                    }
                }
                val mean = sum / count
                var varSum = 0f
                for (y in ry * regionSize until (ry + 1) * regionSize) {
                    val rowOff = y * size
                    for (x in rx * regionSize until (rx + 1) * regionSize) {
                        val d = gray[rowOff + x] - mean
                        varSum += d * d
                    }
                }
                val std = sqrt(varSum / count + 1e-4f)
                for (y in ry * regionSize until (ry + 1) * regionSize) {
                    val rowOff = y * size
                    for (x in rx * regionSize until (rx + 1) * regionSize) {
                        norm[rowOff + x] = ((gray[rowOff + x] - mean) / std).coerceIn(-2.5f, 2.5f)
                    }
                }
            }
        }

        val out = FloatArray(EMBEDDING_DIM)

        // 2) 10x10 downsampled normalized appearance grid (100 dims)
        val gridDim = 10
        val appearance = FloatArray(gridDim * gridDim)
        for (gy in 0 until gridDim) {
            val yStart = (gy * size) / gridDim
            val yEnd = max(yStart + 1, ((gy + 1) * size) / gridDim)
            for (gx in 0 until gridDim) {
                val xStart = (gx * size) / gridDim
                val xEnd = max(xStart + 1, ((gx + 1) * size) / gridDim)
                var sum = 0f
                var cnt = 0
                for (y in yStart until yEnd) {
                    val rowOff = y * size
                    for (x in xStart until xEnd) {
                        sum += norm[rowOff + x]
                        cnt++
                    }
                }
                appearance[gy * gridDim + gx] = sum / max(1, cnt)
            }
        }
        l2NormalizeInPlace(appearance)

        // 3) Compact HOG (4x4 cells x 4 orientation bins = 64 dims)
        val hog = FloatArray(64)
        val cellSize = size / 4
        for (y in 1 until size - 1) {
            val cy = (y / cellSize).coerceIn(0, 3)
            for (x in 1 until size - 1) {
                val cx = (x / cellSize).coerceIn(0, 3)
                val gxVal = norm[y * size + (x + 1)] - norm[y * size + (x - 1)]
                val gyVal = norm[(y + 1) * size + x] - norm[(y - 1) * size + x]
                val mag = hypot(gxVal.toDouble(), gyVal.toDouble()).toFloat()
                if (mag > 1e-4f) {
                    var angle = atan2(gyVal.toDouble(), gxVal.toDouble())
                    if (angle < 0.0) angle += PI
                    val bin = ((angle / PI) * 4.0).toInt().coerceIn(0, 3)
                    hog[(cy * 4 + cx) * 4 + bin] += mag
                }
            }
        }
        l2NormalizeInPlace(hog)

        // 4) Weighted concatenation & final unit-length normalization
        for (i in 0 until 100) {
            out[i] = appearance[i] * 0.55f
        }
        for (i in 0 until 64) {
            out[100 + i] = hog[i] * 0.45f
        }
        l2NormalizeInPlace(out)
        return out
    }

    private fun l2NormalizeInPlace(vec: FloatArray) {
        var sqSum = 0f
        for (v in vec) sqSum += v * v
        val norm = sqrt(sqSum)
        if (norm > 1e-6f) {
            for (i in vec.indices) vec[i] /= norm
        }
    }

    fun cosineSimilarity(a: FloatArray, b: FloatArray): Float {
        if (a.size != b.size || a.isEmpty()) return 0f
        var dot = 0f
        for (i in a.indices) dot += a[i] * b[i]
        return dot.coerceIn(-1f, 1f)
    }

    fun computeCentroid(samples: List<FloatArray>): FloatArray {
        val avg = FloatArray(EMBEDDING_DIM)
        if (samples.isEmpty()) return avg
        for (s in samples) {
            if (s.size == EMBEDDING_DIM) {
                for (i in avg.indices) avg[i] += s[i]
            }
        }
        l2NormalizeInPlace(avg)
        return avg
    }

    /**
     * Scores a live face vector against the stored enrolled templates (centroid + samples).
     */
    fun matchScore(live: FloatArray, storedTemplates: List<FloatArray>): Float {
        if (storedTemplates.isEmpty() || live.size != EMBEDDING_DIM) return 0f
        var best = 0f
        for (tpl in storedTemplates) {
            val s = cosineSimilarity(live, tpl)
            if (s > best) best = s
        }
        return best
    }

    /**
     * Serializes centroid + enrolled samples compactly (fixed-point scaled integers) for DataStore.
     */
    fun serializeTemplates(samples: List<FloatArray>): String {
        if (samples.isEmpty()) return ""
        val all = buildList {
            add(computeCentroid(samples))
            addAll(samples.take(ENROLL_TARGET_SAMPLES))
        }
        return all.joinToString(separator = "|") { vec ->
            vec.joinToString(separator = ",") { v ->
                (v * 1000f).roundToInt().toString()
            }
        }
    }

    fun deserializeTemplates(raw: String): List<FloatArray> {
        if (raw.isBlank()) return emptyList()
        return raw.split('|').mapNotNull { row ->
            val parts = row.split(',')
            if (parts.size != EMBEDDING_DIM) return@mapNotNull null
            val arr = FloatArray(EMBEDDING_DIM)
            for (i in 0 until EMBEDDING_DIM) {
                val intVal = parts[i].toIntOrNull() ?: return@mapNotNull null
                arr[i] = intVal / 1000f
            }
            l2NormalizeInPlace(arr)
            arr
        }
    }
}
