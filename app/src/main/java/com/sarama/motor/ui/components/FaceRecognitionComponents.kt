package com.sarama.motor.ui.components

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.pm.PackageManager
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Size
import android.view.Window
import android.view.WindowManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.core.resolutionselector.ResolutionSelector
import androidx.camera.core.resolutionselector.ResolutionStrategy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sarama.motor.network.FaceAnalysisOutput
import com.sarama.motor.network.FaceFrameStatus
import com.sarama.motor.network.FaceRecognitionEngine
import com.sarama.motor.network.HapticHelper
import com.sarama.motor.network.LowLightFillController
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import com.sarama.motor.ui.theme.isCockpitDarkTheme
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong

fun hasCameraPermission(context: Context): Boolean {
    return ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.CAMERA
    ) == PackageManager.PERMISSION_GRANTED
}

private fun Context.findHostActivity(): Activity? {
    var current: Context? = this
    while (current is ContextWrapper) {
        if (current is Activity) return current
        current = current.baseContext
    }
    return current as? Activity
}

/**
 * Temporarily boosts window screenBrightness to 100% when low light is detected during
 * front-camera face scanning, and reliably restores the original brightness on exit.
 */
@Composable
private fun AutoScreenFillLightEffect(active: Boolean) {
    val context = LocalContext.current
    val view = LocalView.current
    DisposableEffect(active, context, view) {
        val windows = buildList<Window> {
            (view.parent as? DialogWindowProvider)?.window?.let { add(it) }
            context.findHostActivity()?.window?.let { hostWindow ->
                if (none { it === hostWindow }) add(hostWindow)
            }
        }
        val originalBrightness = windows.map { it to it.attributes.screenBrightness }
        if (active) {
            windows.forEach { win ->
                runCatching {
                    val lp = win.attributes
                    lp.screenBrightness = WindowManager.LayoutParams.BRIGHTNESS_OVERRIDE_FULL
                    win.attributes = lp
                }
            }
        }
        onDispose {
            if (active) {
                originalBrightness.forEach { (win, orig) ->
                    runCatching {
                        val lp = win.attributes
                        lp.screenBrightness = orig
                        win.attributes = lp
                    }
                }
            }
        }
    }
}

enum class FaceScanUiState {
    SCANNING,
    RECOGNIZED,
    UNRECOGNIZED,
    CAMERA_UNAVAILABLE
}

/**
 * Compact circular live front-camera face verifier used directly on PinLockOverlay.
 * Automatically unlocks after 2 consecutive matching frames without any user tap.
 */
@Composable
fun FaceLiveScannerRing(
    enrolledTemplates: List<FloatArray>,
    onMatched: () -> Unit,
    onStatusChanged: (FaceScanUiState, String) -> Unit,
    modifier: Modifier = Modifier,
    ringSize: Dp = 84.dp,
    hideCameraPreview: Boolean = false,
    requireEyesOpen: Boolean = true,
    onLowLightChanged: ((Boolean) -> Unit)? = null
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = isCockpitDarkTheme()
    val latestOnMatched by rememberUpdatedState(onMatched)
    val latestOnStatus by rememberUpdatedState(onStatusChanged)
    val latestOnLowLight by rememberUpdatedState(onLowLightChanged)
    val templates by rememberUpdatedState(enrolledTemplates)

    var scanState by remember { mutableStateOf(FaceScanUiState.SCANNING) }
    var lowLightBoostActive by remember { mutableStateOf(false) }
    val matchedOnce = remember { AtomicBoolean(false) }
    val mainHandler = remember { Handler(Looper.getMainLooper()) }
    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val effectiveLowLight = lowLightBoostActive && scanState != FaceScanUiState.RECOGNIZED
    AutoScreenFillLightEffect(active = effectiveLowLight)
    LaunchedEffect(effectiveLowLight) {
        latestOnLowLight?.invoke(effectiveLowLight)
    }
    DisposableEffect(Unit) {
        onDispose { latestOnLowLight?.invoke(false) }
    }

    val infiniteTransition = rememberInfiniteTransition(label = "face_ring_spin")
    val sweepAngleOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "face_ring_angle"
    )

    val ringColor by animateColorAsState(
        targetValue = when (scanState) {
            FaceScanUiState.RECOGNIZED -> if (isDark) StatusOnline else StatusOnlineLight
            FaceScanUiState.UNRECOGNIZED -> MaterialTheme.colorScheme.error
            FaceScanUiState.CAMERA_UNAVAILABLE -> MaterialTheme.colorScheme.outline
            FaceScanUiState.SCANNING -> MaterialTheme.colorScheme.primary
        },
        label = "face_ring_color"
    )

    DisposableEffect(lifecycleOwner, context, hideCameraPreview, requireEyesOpen) {
        val isDisposed = AtomicBoolean(false)
        val analyzerExecutor = Executors.newSingleThreadExecutor()
        val lastAnalyzeMs = AtomicLong(0L)
        var consecutiveMatches = 0
        var consecutiveMismatches = 0
        val livenessTracker = com.sarama.motor.network.FaceLivenessTracker()
        val lowLightController = LowLightFillController()
        var boundProvider: ProcessCameraProvider? = null
        var boundAnalysis: ImageAnalysis? = null
        val faceDetector = runCatching { FaceRecognitionEngine.createDetector() }.getOrNull()
        if (faceDetector == null) {
            mainHandler.post {
                if (isDisposed.get()) return@post
                scanState = FaceScanUiState.CAMERA_UNAVAILABLE
                latestOnStatus(
                    FaceScanUiState.CAMERA_UNAVAILABLE,
                    "Layanan Face ID tidak tersedia — gunakan PIN/Pola"
                )
            }
            return@DisposableEffect onDispose {
                isDisposed.set(true)
                runCatching { analyzerExecutor.shutdown() }
            }
        }

        val cameraProviderFuture = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
        if (cameraProviderFuture == null) {
            mainHandler.post {
                if (isDisposed.get()) return@post
                scanState = FaceScanUiState.CAMERA_UNAVAILABLE
                latestOnStatus(
                    FaceScanUiState.CAMERA_UNAVAILABLE,
                    "Kamera tidak tersedia"
                )
            }
            return@DisposableEffect onDispose {
                isDisposed.set(true)
                val scheduled = runCatching {
                    analyzerExecutor.execute { runCatching { faceDetector.close() } }
                }.isSuccess
                if (!scheduled) runCatching { faceDetector.close() }
                runCatching { analyzerExecutor.shutdown() }
            }
        }
        cameraProviderFuture.addListener({
            try {
                val provider = cameraProviderFuture.get()
                if (isDisposed.get()) {
                    runCatching { provider.unbindAll() }
                    return@addListener
                }
                boundProvider = provider
                val preview = if (!hideCameraPreview) {
                    Preview.Builder().build().also {
                        it.surfaceProvider = previewView.surfaceProvider
                    }
                } else null
                val analysisResolution = ResolutionSelector.Builder()
                    .setResolutionStrategy(
                        ResolutionStrategy(
                            Size(480, 360),
                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                        )
                    )
                    .build()
                val analysis = ImageAnalysis.Builder()
                    .setResolutionSelector(analysisResolution)
                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                    .build()
                boundAnalysis = analysis

                analysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                    try {
                        if (isDisposed.get() || matchedOnce.get()) return@setAnalyzer
                        val now = SystemClock.elapsedRealtime()
                        val throttleMs = if (requireEyesOpen && !livenessTracker.isLivenessConfirmed) 45L else 90L
                        if (now - lastAnalyzeMs.get() < throttleMs) return@setAnalyzer
                        lastAnalyzeMs.set(now)

                        val bmp = imageProxy.toBitmap()
                        val frameLuma = FaceRecognitionEngine.estimateFrameLuminance(bmp)
                        val result = FaceRecognitionEngine.analyzeCameraBitmap(
                            source = bmp,
                            rotationDegrees = imageProxy.imageInfo.rotationDegrees,
                            mirrorHorizontal = true,
                            requireEyesOpen = requireEyesOpen,
                            detector = faceDetector
                        )
                        bmp.recycle()
                        if (isDisposed.get()) return@setAnalyzer

                        val shouldBoostLight = lowLightController.observe(
                            frameMeanLuma = frameLuma,
                            isFaceTooDark = result.status == FaceFrameStatus.TOO_DARK
                        )
                        mainHandler.post {
                            if (!isDisposed.get() && lowLightBoostActive != shouldBoostLight) {
                                lowLightBoostActive = shouldBoostLight
                            }
                        }

                        if (requireEyesOpen) {
                            livenessTracker.observeFrame(
                                leftEyeOpenProb = result.leftEyeOpenProb,
                                rightEyeOpenProb = result.rightEyeOpenProb,
                                headEulerAngleY = result.headEulerAngleY
                            )
                        }

                        when (result.status) {
                            FaceFrameStatus.EXTRACTED -> {
                                val extraction = result.extraction ?: return@setAnalyzer
                                val score = FaceRecognitionEngine.matchScore(extraction.embedding, templates)
                                if (score >= FaceRecognitionEngine.MATCH_THRESHOLD) {
                                    consecutiveMatches++
                                    consecutiveMismatches = 0
                                    val livenessOk = !requireEyesOpen || livenessTracker.isLivenessConfirmed
                                    if (consecutiveMatches >= 2 && livenessOk && matchedOnce.compareAndSet(false, true)) {
                                        mainHandler.post {
                                            if (isDisposed.get()) return@post
                                            scanState = FaceScanUiState.RECOGNIZED
                                            HapticHelper.vibrateTick(context, strong = false)
                                            latestOnStatus(FaceScanUiState.RECOGNIZED, "Wajah dikenali")
                                            latestOnMatched()
                                        }
                                    } else if (consecutiveMatches >= 2 && !livenessOk) {
                                        mainHandler.post {
                                            if (isDisposed.get()) return@post
                                            scanState = FaceScanUiState.SCANNING
                                            latestOnStatus(
                                                FaceScanUiState.SCANNING,
                                                "Kedipkan mata / gerakkan kepala"
                                            )
                                        }
                                    }
                                } else {
                                    consecutiveMatches = (consecutiveMatches - 1).coerceAtLeast(0)
                                    consecutiveMismatches++
                                    if (consecutiveMismatches >= 6) {
                                        mainHandler.post {
                                            if (isDisposed.get()) return@post
                                            scanState = FaceScanUiState.UNRECOGNIZED
                                            latestOnStatus(
                                                FaceScanUiState.UNRECOGNIZED,
                                                "Wajah tidak dikenali"
                                            )
                                        }
                                    }
                                }
                            }
                            FaceFrameStatus.EYES_CLOSED -> {
                                // Do not reset consecutiveMatches while user blinks for liveness confirmation
                                val msg = if (consecutiveMatches >= 1) "Buka mata kembali" else "Buka mata"
                                mainHandler.post {
                                    if (isDisposed.get()) return@post
                                    scanState = FaceScanUiState.SCANNING
                                    latestOnStatus(FaceScanUiState.SCANNING, msg)
                                }
                            }
                            FaceFrameStatus.TOO_DARK -> {
                                consecutiveMatches = 0
                                mainHandler.post {
                                    if (isDisposed.get()) return@post
                                    scanState = FaceScanUiState.SCANNING
                                    latestOnStatus(
                                        FaceScanUiState.SCANNING,
                                        "Cahaya redup — layar dicerahkan otomatis"
                                    )
                                }
                            }
                            FaceFrameStatus.TOO_FAR -> {
                                consecutiveMatches = 0
                                mainHandler.post {
                                    if (isDisposed.get()) return@post
                                    scanState = FaceScanUiState.SCANNING
                                    latestOnStatus(FaceScanUiState.SCANNING, "Dekatkan wajah")
                                }
                            }
                            FaceFrameStatus.MODEL_UNAVAILABLE -> {
                                consecutiveMatches = 0
                                livenessTracker.reset()
                                mainHandler.post {
                                    if (isDisposed.get()) return@post
                                    scanState = FaceScanUiState.CAMERA_UNAVAILABLE
                                    latestOnStatus(
                                        FaceScanUiState.CAMERA_UNAVAILABLE,
                                        "Menyiapkan modul Face ID (Play Services) — pakai PIN/Pola"
                                    )
                                }
                            }
                            else -> {
                                consecutiveMatches = 0
                                livenessTracker.reset()
                                mainHandler.post {
                                    if (isDisposed.get()) return@post
                                    if (scanState != FaceScanUiState.SCANNING) {
                                        scanState = FaceScanUiState.SCANNING
                                        latestOnStatus(FaceScanUiState.SCANNING, "Pindai wajah")
                                    }
                                }
                            }
                        }
                    } catch (_: Throwable) {
                        // Ignore occasional malformed frame
                    } finally {
                        imageProxy.close()
                    }
                }

                if (isDisposed.get()) {
                    runCatching { analysis.clearAnalyzer() }
                    runCatching { provider.unbindAll() }
                    return@addListener
                }
                provider.unbindAll()
                val selector = if (provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                    CameraSelector.DEFAULT_FRONT_CAMERA
                } else {
                    CameraSelector.DEFAULT_BACK_CAMERA
                }
                if (preview != null) {
                    provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                } else {
                    provider.bindToLifecycle(lifecycleOwner, selector, analysis)
                }
            } catch (_: Throwable) {
                if (!isDisposed.get()) {
                    mainHandler.post {
                        if (isDisposed.get()) return@post
                        scanState = FaceScanUiState.CAMERA_UNAVAILABLE
                        latestOnStatus(
                            FaceScanUiState.CAMERA_UNAVAILABLE,
                            "Kamera tidak tersedia"
                        )
                    }
                }
            }
        }, ContextCompat.getMainExecutor(context))

        onDispose {
            isDisposed.set(true)
            runCatching { boundAnalysis?.clearAnalyzer() }
            runCatching { boundProvider?.unbindAll() }
            val closeScheduled = runCatching {
                analyzerExecutor.execute { runCatching { faceDetector.close() } }
            }.isSuccess
            if (!closeScheduled) {
                runCatching { faceDetector.close() }
            }
            runCatching { analyzerExecutor.shutdown() }
        }
    }

    Box(
        modifier = modifier
            .size(ringSize)
            .testTag("face_live_scanner_ring"),
        contentAlignment = Alignment.Center
    ) {
        val innerSize = (ringSize - 12.dp).coerceAtLeast(56.dp)
        if (hideCameraPreview) {
            Box(
                modifier = Modifier
                    .size(innerSize)
                    .clip(CircleShape)
                    .background(ringColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Face,
                    contentDescription = "Pemindaian wajah otomatis aktif",
                    tint = ringColor,
                    modifier = Modifier.size(ringSize * 0.40f)
                )
            }
        } else {
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .size(innerSize)
                    .clip(CircleShape)
            )
        }
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokePx = 4.dp.toPx()
            if (lowLightBoostActive && scanState != FaceScanUiState.RECOGNIZED) {
                drawCircle(
                    color = Color(0xFFFFFBF0).copy(alpha = 0.85f),
                    style = Stroke(width = 10.dp.toPx())
                )
            }
            drawCircle(
                color = ringColor.copy(alpha = 0.24f),
                style = Stroke(width = strokePx)
            )
            if (scanState == FaceScanUiState.SCANNING) {
                drawArc(
                    color = ringColor,
                    startAngle = sweepAngleOffset,
                    sweepAngle = 115f,
                    useCenter = false,
                    style = Stroke(width = strokePx, cap = StrokeCap.Round)
                )
            } else {
                drawCircle(
                    color = ringColor,
                    style = Stroke(width = strokePx)
                )
            }
        }
        if (scanState == FaceScanUiState.RECOGNIZED) {
            Box(
                modifier = Modifier
                    .size(innerSize)
                    .clip(CircleShape)
                    .background(ringColor.copy(alpha = 0.28f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.CheckCircle,
                    contentDescription = "Wajah dikenali",
                    tint = ringColor,
                    modifier = Modifier.size(44.dp)
                )
            }
        }
    }
}

/**
 * Clean 2-second circular front-camera Face Enrollment dialog.
 * Captures 5 high-confidence on-device face samples and returns the serialized template string.
 */
@Composable
fun FaceEnrollmentDialog(
    hasExistingFace: Boolean,
    onEnrolled: (String) -> Unit,
    onDeleteFace: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val isDark = isCockpitDarkTheme()
    val onlineTint = if (isDark) StatusOnline else StatusOnlineLight

    var cameraGranted by remember { mutableStateOf(hasCameraPermission(context)) }
    var permissionDenied by remember { mutableStateOf(false) }
    var capturedCount by remember { mutableIntStateOf(0) }
    var statusText by remember { mutableStateOf("Hadapkan wajah lurus ke kamera di tempat cukup terang") }
    var enrolledTemplate by remember { mutableStateOf<String?>(null) }
    var restartNonce by remember { mutableIntStateOf(0) }
    var lowLightBoostActive by remember { mutableStateOf(false) }

    AutoScreenFillLightEffect(active = cameraGranted && lowLightBoostActive && enrolledTemplate == null)

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
        permissionDenied = !granted
    }

    LaunchedEffect(Unit) {
        if (!cameraGranted) {
            cameraPermLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val progress by animateFloatAsState(
        targetValue = (capturedCount.toFloat() / FaceRecognitionEngine.ENROLL_TARGET_SAMPLES).coerceIn(0f, 1f),
        animationSpec = tween(220),
        label = "face_enroll_progress"
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Face,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (hasExistingFace) "Kelola Pengenalan Wajah" else "Daftarkan Wajah",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (!cameraGranted) {
                    Text(
                        text = if (permissionDenied) {
                            "Izin kamera ditolak. Aktifkan izin Kamera agar pengenalan wajah otomatis dapat bekerja."
                        } else {
                            "Meminta izin kamera depan untuk memindai wajah secara lokal di perangkat Anda..."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                    Button(
                        onClick = { cameraPermLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("btn_request_camera_for_face")
                    ) {
                        Text("Izinkan Kamera")
                    }
                } else {
                    val mainHandler = remember { Handler(Looper.getMainLooper()) }
                    val previewView = remember {
                        PreviewView(context).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }
                    }

                    DisposableEffect(lifecycleOwner, cameraGranted, restartNonce) {
                        val isDisposed = AtomicBoolean(false)
                        val analyzerExecutor = Executors.newSingleThreadExecutor()
                        val samples = mutableListOf<FloatArray>()
                        val lastSampleMs = AtomicLong(0L)
                        var boundProvider: ProcessCameraProvider? = null
                        var boundAnalysis: ImageAnalysis? = null
                        val enrollDetector = runCatching { FaceRecognitionEngine.createDetector() }.getOrNull()
                        if (enrollDetector == null) {
                            mainHandler.post {
                                if (isDisposed.get()) return@post
                                statusText = "Layanan Face ID tidak siap di perangkat ini. Pastikan Google Play Services aktif."
                            }
                            return@DisposableEffect onDispose {
                                isDisposed.set(true)
                                runCatching { analyzerExecutor.shutdown() }
                            }
                        }

                        val future = runCatching { ProcessCameraProvider.getInstance(context) }.getOrNull()
                        if (future == null) {
                            mainHandler.post {
                                if (isDisposed.get()) return@post
                                statusText = "Kamera depan tidak dapat dibuka di perangkat ini."
                            }
                            return@DisposableEffect onDispose {
                                isDisposed.set(true)
                                val scheduled = runCatching {
                                    analyzerExecutor.execute { runCatching { enrollDetector.close() } }
                                }.isSuccess
                                if (!scheduled) runCatching { enrollDetector.close() }
                                runCatching { analyzerExecutor.shutdown() }
                            }
                        }
                        future.addListener({
                            try {
                                val provider = future.get()
                                if (isDisposed.get()) {
                                    runCatching { provider.unbindAll() }
                                    return@addListener
                                }
                                boundProvider = provider
                                val preview = Preview.Builder().build().also {
                                    it.surfaceProvider = previewView.surfaceProvider
                                }
                                val enrollResolution = ResolutionSelector.Builder()
                                    .setResolutionStrategy(
                                        ResolutionStrategy(
                                            Size(480, 360),
                                            ResolutionStrategy.FALLBACK_RULE_CLOSEST_HIGHER_THEN_LOWER
                                        )
                                    )
                                    .build()
                                val analysis = ImageAnalysis.Builder()
                                    .setResolutionSelector(enrollResolution)
                                    .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                                    .setOutputImageFormat(ImageAnalysis.OUTPUT_IMAGE_FORMAT_RGBA_8888)
                                    .build()
                                boundAnalysis = analysis

                                val lowLightController = LowLightFillController()
                                analysis.setAnalyzer(analyzerExecutor) { imageProxy ->
                                    try {
                                        if (isDisposed.get() || samples.size >= FaceRecognitionEngine.ENROLL_TARGET_SAMPLES) return@setAnalyzer
                                        val now = SystemClock.elapsedRealtime()
                                        if (now - lastSampleMs.get() < 300L) return@setAnalyzer

                                        val bmp = imageProxy.toBitmap()
                                        val frameLuma = FaceRecognitionEngine.estimateFrameLuminance(bmp)
                                        val result: FaceAnalysisOutput = FaceRecognitionEngine.analyzeCameraBitmap(
                                            source = bmp,
                                            rotationDegrees = imageProxy.imageInfo.rotationDegrees,
                                            mirrorHorizontal = true,
                                            requireEyesOpen = true,
                                            detector = enrollDetector
                                        )
                                        bmp.recycle()
                                        if (isDisposed.get()) return@setAnalyzer

                                        val shouldBoostLight = lowLightController.observe(
                                            frameMeanLuma = frameLuma,
                                            isFaceTooDark = result.status == FaceFrameStatus.TOO_DARK
                                        )
                                        mainHandler.post {
                                            if (!isDisposed.get() && lowLightBoostActive != shouldBoostLight) {
                                                lowLightBoostActive = shouldBoostLight
                                            }
                                        }

                                        when (result.status) {
                                            FaceFrameStatus.EXTRACTED -> {
                                                val ext = result.extraction ?: return@setAnalyzer
                                                lastSampleMs.set(now)
                                                samples.add(ext.embedding)
                                                val countNow = samples.size
                                                val finishedStr = if (countNow >= FaceRecognitionEngine.ENROLL_TARGET_SAMPLES) {
                                                    FaceRecognitionEngine.serializeTemplates(samples.toList())
                                                } else null
                                                mainHandler.post {
                                                    if (isDisposed.get()) return@post
                                                    capturedCount = countNow
                                                    HapticHelper.vibrateTick(context, strong = false)
                                                    if (finishedStr != null) {
                                                        enrolledTemplate = finishedStr
                                                        statusText = "Wajah berhasil direkam! Ketuk Simpan untuk mengaktifkan."
                                                    } else {
                                                        statusText = "Merekam wajah ($countNow/${FaceRecognitionEngine.ENROLL_TARGET_SAMPLES})... tahan sebentar"
                                                    }
                                                }
                                            }
                                            FaceFrameStatus.EYES_CLOSED -> mainHandler.post {
                                                if (isDisposed.get()) return@post
                                                statusText = "Buka kedua mata Anda saat mendaftar wajah"
                                            }
                                            FaceFrameStatus.TOO_DARK -> mainHandler.post {
                                                if (isDisposed.get()) return@post
                                                statusText = "Cahaya redup — layar dicerahkan otomatis"
                                            }
                                            FaceFrameStatus.TOO_FAR -> mainHandler.post {
                                                if (isDisposed.get()) return@post
                                                statusText = "Dekatkan wajah sedikit ke kamera depan"
                                            }
                                            FaceFrameStatus.MODEL_UNAVAILABLE -> mainHandler.post {
                                                if (isDisposed.get()) return@post
                                                statusText = "Menyiapkan modul Face ID lewat Google Play Services... pastikan internet aktif sebentar"
                                            }
                                            else -> {
                                                val isSamplesEmpty = samples.isEmpty()
                                                mainHandler.post {
                                                    if (!isDisposed.get() && isSamplesEmpty) {
                                                        statusText = "Posisikan wajah di tengah lingkaran kamera"
                                                    }
                                                }
                                            }
                                        }
                                    } catch (_: Throwable) {
                                        // Ignore frame error
                                    } finally {
                                        imageProxy.close()
                                    }
                                }

                                if (isDisposed.get()) {
                                    runCatching { analysis.clearAnalyzer() }
                                    runCatching { provider.unbindAll() }
                                    return@addListener
                                }
                                provider.unbindAll()
                                val selector = if (provider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA)) {
                                    CameraSelector.DEFAULT_FRONT_CAMERA
                                } else {
                                    CameraSelector.DEFAULT_BACK_CAMERA
                                }
                                provider.bindToLifecycle(lifecycleOwner, selector, preview, analysis)
                            } catch (_: Throwable) {
                                if (!isDisposed.get()) {
                                    mainHandler.post {
                                        if (isDisposed.get()) return@post
                                        statusText = "Kamera depan tidak dapat dibuka di perangkat ini."
                                    }
                                }
                            }
                        }, ContextCompat.getMainExecutor(context))

                        onDispose {
                            isDisposed.set(true)
                            runCatching { boundAnalysis?.clearAnalyzer() }
                            runCatching { boundProvider?.unbindAll() }
                            val closeScheduled = runCatching {
                                analyzerExecutor.execute { runCatching { enrollDetector.close() } }
                            }.isSuccess
                            if (!closeScheduled) {
                                runCatching { enrollDetector.close() }
                            }
                            runCatching { analyzerExecutor.shutdown() }
                        }
                    }

                    Box(
                        modifier = Modifier.size(196.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        AndroidView(
                            factory = { previewView },
                            modifier = Modifier
                                .size(176.dp)
                                .clip(CircleShape)
                        )
                        val ringAccent = if (enrolledTemplate != null) onlineTint else MaterialTheme.colorScheme.primary
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val stroke = 5.dp.toPx()
                            if (lowLightBoostActive && enrolledTemplate == null) {
                                drawCircle(
                                    color = Color(0xFFFFFBF0).copy(alpha = 0.85f),
                                    style = Stroke(width = 12.dp.toPx())
                                )
                            }
                            drawCircle(
                                color = ringAccent.copy(alpha = 0.2f),
                                style = Stroke(width = stroke)
                            )
                            drawArc(
                                color = ringAccent,
                                startAngle = -90f,
                                sweepAngle = progress * 360f,
                                useCenter = false,
                                style = Stroke(width = stroke, cap = StrokeCap.Round)
                            )
                        }
                        if (enrolledTemplate != null) {
                            Box(
                                modifier = Modifier
                                    .size(176.dp)
                                    .clip(CircleShape)
                                    .background(onlineTint.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = "Perekaman wajah selesai",
                                    tint = onlineTint,
                                    modifier = Modifier.size(48.dp)
                                )
                            }
                        }
                    }

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = if (enrolledTemplate != null) FontWeight.SemiBold else FontWeight.Normal,
                        color = if (enrolledTemplate != null) onlineTint else MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("text_face_enroll_status")
                    )

                    if (enrolledTemplate != null) {
                        TextButton(
                            onClick = {
                                capturedCount = 0
                                enrolledTemplate = null
                                statusText = "Posisikan wajah di tengah lingkaran kamera"
                                restartNonce++
                            },
                            modifier = Modifier.minimumInteractiveComponentSize()
                        ) {
                            Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pindai Ulang")
                        }
                    }
                }

                if (hasExistingFace) {
                    Spacer(modifier = Modifier.height(2.dp))
                    OutlinedButton(
                        onClick = {
                            onDeleteFace()
                            onDismiss()
                        },
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .fillMaxWidth()
                            .minimumInteractiveComponentSize()
                            .testTag("btn_delete_enrolled_face")
                    ) {
                        Icon(Icons.Filled.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Hapus Data Wajah")
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    enrolledTemplate?.let { tpl ->
                        onEnrolled(tpl)
                        onDismiss()
                    }
                },
                enabled = enrolledTemplate != null,
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .testTag("btn_save_enrolled_face")
            ) {
                Text("Simpan & Aktifkan")
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Batal")
            }
        }
    )
}

/**
 * Dialog kontrol langsung Hidupkan / Matikan kendaraan melalui kamera depan HP.
 * Memakai ulang [FaceLiveScannerRing] dan template wajah yang sudah terdaftar
 * tanpa mengganggu alur kunci buka aplikasi maupun kontrol lainnya.
 */
@Composable
fun FaceMotorControlDialog(
    isMotorOn: Boolean,
    enrolledTemplates: List<FloatArray>,
    requireEyesOpen: Boolean = true,
    onMatchedAction: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var cameraGranted by remember { mutableStateOf(hasCameraPermission(context)) }
    var scanState by remember { mutableStateOf(FaceScanUiState.SCANNING) }
    var statusText by remember(isMotorOn) {
        mutableStateOf(
            if (isMotorOn) "Arahkan wajah untuk mematikan kendaraan"
            else "Arahkan wajah untuk menghidupkan kendaraan"
        )
    }
    var actionTriggered by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
    }

    LaunchedEffect(Unit) {
        if (!cameraGranted && enrolledTemplates.isNotEmpty()) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val titleText = if (isMotorOn) "Matikan Motor via Wajah" else "Hidupkan Motor via Wajah"
    val accentColor = if (isMotorOn) MaterialTheme.colorScheme.error else Color(0xFF10B981)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.Face,
                    contentDescription = null,
                    tint = accentColor
                )
                Text(
                    text = titleText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (enrolledTemplates.isEmpty()) {
                    Text(
                        text = "Wajah pemilik belum didaftarkan.\n\nBuka Pengaturan → Keamanan → Kunci Wajah untuk mendaftarkan wajah terlebih dahulu.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else if (!cameraGranted) {
                    Text(
                        text = "Izin kamera depan diperlukan untuk memindai wajah pemilik.",
                        style = MaterialTheme.typography.bodyMedium,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Text("Izinkan Kamera")
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = accentColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = if (isMotorOn) "Aksi: Matikan Kontak & Mesin" else "Aksi: Langsung Hidupkan Mesin",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    FaceLiveScannerRing(
                        enrolledTemplates = enrolledTemplates,
                        onMatched = {
                            if (!actionTriggered) {
                                actionTriggered = true
                                onMatchedAction()
                                onDismiss()
                            }
                        },
                        onStatusChanged = { st, msg ->
                            scanState = st
                            statusText = msg
                        },
                        ringSize = 156.dp,
                        hideCameraPreview = false,
                        requireEyesOpen = requireEyesOpen
                    )

                    Text(
                        text = statusText,
                        style = MaterialTheme.typography.bodySmall,
                        textAlign = TextAlign.Center,
                        color = when (scanState) {
                            FaceScanUiState.RECOGNIZED -> Color(0xFF10B981)
                            FaceScanUiState.UNRECOGNIZED, FaceScanUiState.CAMERA_UNAVAILABLE -> MaterialTheme.colorScheme.error
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("text_face_motor_control_status")
                    )
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.minimumInteractiveComponentSize()
            ) {
                Text("Tutup")
            }
        }
    )
}
