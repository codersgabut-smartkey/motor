package com.sarama.motor.ui.components

import android.Manifest
import android.app.Activity
import android.os.CancellationSignal
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Fingerprint
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Password
import androidx.compose.material.icons.filled.TwoWheeler
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sarama.motor.data.AppLockMethod
import com.sarama.motor.network.BiometricAuthHelper
import com.sarama.motor.network.BiometricAvailability
import com.sarama.motor.network.BiometricPromptMode
import com.sarama.motor.network.FaceRecognitionEngine
import com.sarama.motor.network.HapticHelper
import com.sarama.motor.ui.theme.JetBrainsMonoFamily
import com.sarama.motor.ui.theme.StatusOnline
import com.sarama.motor.ui.theme.StatusOnlineLight
import kotlinx.coroutines.delay
import kotlin.math.roundToInt

@Composable
fun PinLockOverlay(
    darkTheme: Boolean,
    hasPin: Boolean,
    hasPattern: Boolean,
    preferredLockMethod: AppLockMethod,
    fingerprintEnabled: Boolean,
    faceEnabled: Boolean,
    faceTemplateData: String = "",
    hideFaceCameraPreview: Boolean = false,
    faceRequireEyesOpen: Boolean = true,
    failedAttempts: Int = 0,
    lockoutUntilElapsedMs: Long = 0L,
    maxAttempts: Int = 5,
    onVerifyPin: (String, (Boolean) -> Unit) -> Unit,
    onVerifyPattern: (String, (Boolean) -> Unit) -> Unit,
    onBiometricUnlocked: () -> Unit,
    modifier: Modifier = Modifier,
    customBackgroundPath: String = "",
    backgroundDimLevel: Float = 0.45f,
    activeMotorName: String? = null,
    isCarMode: Boolean = false
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val windowInfo = LocalWindowInfo.current
    var availability by remember { mutableStateOf(BiometricAuthHelper.checkAvailability(context)) }
    var cameraGranted by remember { mutableStateOf(hasCameraPermission(context)) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        cameraGranted = granted
    }

    val enrolledFaceTemplates = remember(faceTemplateData) {
        FaceRecognitionEngine.deserializeTemplates(faceTemplateData)
    }
    val hasFaceEnrolled = enrolledFaceTemplates.isNotEmpty()
    val faceRequested = faceEnabled && hasFaceEnrolled

    // STRICTLY only allow system Fingerprint prompt if user explicitly turned ON Sidik Jari!
    val fingerprintReady = fingerprintEnabled &&
        (availability == BiometricAvailability.READY || availability == BiometricAvailability.DEVICE_CREDENTIAL_ONLY)

    val initialMethod = when {
        preferredLockMethod == AppLockMethod.PATTERN && hasPattern -> AppLockMethod.PATTERN
        preferredLockMethod == AppLockMethod.PIN && hasPin -> AppLockMethod.PIN
        hasPattern -> AppLockMethod.PATTERN
        else -> AppLockMethod.PIN
    }
    var activeMethod by remember(hasPin, hasPattern, preferredLockMethod) { mutableStateOf(initialMethod) }

    var entered by remember { mutableStateOf("") }
    var isVerifying by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }
    var faceStatusState by remember { mutableStateOf(FaceScanUiState.SCANNING) }
    var faceStatusMessage by remember { mutableStateOf<String?>(null) }
    var errorShakeNonce by remember { mutableIntStateOf(0) }
    var patternFeedback by remember { mutableStateOf(PatternPadFeedback.NORMAL) }
    var patternResetNonce by remember { mutableIntStateOf(0) }
    var activeSignal by remember { mutableStateOf<CancellationSignal?>(null) }
    var hasAutoTriggeredFingerprint by remember { mutableStateOf(false) }
    var lastBackPressAtMs by remember { mutableLongStateOf(0L) }
    var lockoutRemainingSec by remember { mutableIntStateOf(0) }
    val isLockedOut = lockoutRemainingSec > 0 ||
        (lockoutUntilElapsedMs > 0L && SystemClock.elapsedRealtime() < lockoutUntilElapsedMs)
    val faceAutoScanActive = faceRequested && cameraGranted && !isLockedOut
    val shakeOffset = remember { Animatable(0f) }

    LaunchedEffect(lockoutUntilElapsedMs) {
        if (lockoutUntilElapsedMs <= 0L) {
            lockoutRemainingSec = 0
            return@LaunchedEffect
        }
        while (true) {
            val remainingMs = lockoutUntilElapsedMs - SystemClock.elapsedRealtime()
            if (remainingMs <= 0L) {
                lockoutRemainingSec = 0
                errorText = null
                break
            }
            lockoutRemainingSec = ((remainingMs + 999L) / 1000L).toInt()
            delay(250L)
        }
    }

    LaunchedEffect(isLockedOut) {
        if (isLockedOut) {
            activeSignal?.cancel()
            activeSignal = null
        }
    }

    BackHandler(enabled = true) {
        val nowMs = SystemClock.elapsedRealtime()
        if (nowMs - lastBackPressAtMs <= 2_000L) {
            (context as? Activity)?.finish()
        } else {
            lastBackPressAtMs = nowMs
            Toast.makeText(
                context,
                "Tekan kembali sekali lagi untuk keluar",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                availability = BiometricAuthHelper.checkAvailability(context)
                cameraGranted = hasCameraPermission(context)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(errorShakeNonce) {
        if (errorShakeNonce > 0) {
            val offsets = listOf(-18f, 18f, -12f, 12f, -6f, 6f, 0f)
            offsets.forEach { target ->
                shakeOffset.animateTo(
                    targetValue = target,
                    animationSpec = tween(durationMillis = 38)
                )
            }
        }
    }

    fun triggerFingerprint() {
        if (!fingerprintReady || isLockedOut) return
        activeSignal?.cancel()
        errorText = null
        val fallbackLabel = if (activeMethod == AppLockMethod.PATTERN) "Pakai Pola" else "Pakai PIN 4 Digit"
        activeSignal = BiometricAuthHelper.authenticate(
            context = context,
            title = "Verifikasi Sidik Jari",
            mode = BiometricPromptMode.FINGERPRINT,
            negativeButtonText = fallbackLabel,
            onSuccess = {
                errorText = null
                onBiometricUnlocked()
            },
            onAttemptFailed = { msg ->
                errorText = msg
            },
            onError = { msg ->
                errorText = msg
            }
        )
    }

    // Auto-trigger Sidik Jari ONLY if Sidik Jari is explicitly ON AND automatic Face Scan isn't occupying the launch
    LaunchedEffect(fingerprintReady, faceAutoScanActive, windowInfo.isWindowFocused, isLockedOut) {
        if (fingerprintReady && !faceAutoScanActive && !isLockedOut && windowInfo.isWindowFocused && !hasAutoTriggeredFingerprint) {
            delay(220L)
            if (windowInfo.isWindowFocused && !hasAutoTriggeredFingerprint && !isLockedOut) {
                hasAutoTriggeredFingerprint = true
                triggerFingerprint()
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activeSignal?.cancel()
        }
    }

    fun appendDigit(digit: String) {
        if (isLockedOut || isVerifying || entered.length >= 4) return
        val next = entered + digit
        entered = next
        errorText = null
        if (next.length == 4) {
            isVerifying = true
            onVerifyPin(next) { valid ->
                isVerifying = false
                if (!valid) {
                    HapticHelper.vibrateTick(context, strong = true)
                    val nextCount = failedAttempts + 1
                    val remaining = (maxAttempts - nextCount).coerceAtLeast(0)
                    errorText = if (remaining > 0) "PIN salah ($remaining)" else "Coba lagi nanti"
                    errorShakeNonce++
                    entered = ""
                } else {
                    HapticHelper.vibrateTick(context, strong = false)
                }
            }
        } else {
            HapticHelper.vibrateTick(context, strong = false)
        }
    }

    fun handlePatternAttempt(patternStr: String) {
        if (isLockedOut || isVerifying) return
        val nodeCount = patternStr.split('-').count { it.isNotEmpty() }
        if (nodeCount < 4) {
            HapticHelper.vibrateTick(context, strong = true)
            errorText = "Minimal 4 titik"
            patternFeedback = PatternPadFeedback.ERROR
            patternResetNonce++
            return
        }
        isVerifying = true
        onVerifyPattern(patternStr) { valid ->
            isVerifying = false
            if (valid) {
                HapticHelper.vibrateTick(context, strong = false)
                errorText = null
                patternFeedback = PatternPadFeedback.SUCCESS
            } else {
                HapticHelper.vibrateTick(context, strong = true)
                val nextCount = failedAttempts + 1
                val remaining = (maxAttempts - nextCount).coerceAtLeast(0)
                errorText = if (remaining > 0) "Pola salah ($remaining)" else "Coba lagi nanti"
                patternFeedback = PatternPadFeedback.ERROR
                patternResetNonce++
            }
        }
    }

    var faceLowLightFillActive by remember { mutableStateOf(false) }
    val fillLightAlpha by animateFloatAsState(
        targetValue = if (faceLowLightFillActive && faceAutoScanActive) 1f else 0f,
        label = "face_fill_light_alpha"
    )

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        CockpitAdaptiveBackground(
            darkTheme = darkTheme,
            customBackgroundPath = customBackgroundPath,
            backgroundDimLevel = backgroundDimLevel
        )
        if (fillLightAlpha > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color(0xFFFFFBF2).copy(alpha = 0.88f * fillLightAlpha),
                            0.42f to Color(0xFFFFFBF2).copy(alpha = 0.50f * fillLightAlpha),
                            0.72f to Color.Transparent
                        )
                    )
            )
        }
        val viewportHeight = maxHeight
        val compactHeight = viewportHeight < 640.dp
        val keySize = if (compactHeight) 58.dp else if (faceAutoScanActive) 64.dp else 68.dp
        val rowSpacing = if (compactHeight) 9.dp else 12.dp
        val sectionSpacing = if (compactHeight) 8.dp else 12.dp
        val faceRingSize = when {
            compactHeight -> 128.dp
            activeMethod == AppLockMethod.PATTERN -> 148.dp
            else -> 160.dp
        }
        val onlineTint = if (darkTheme) StatusOnline else StatusOnlineLight

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .heightIn(min = viewportHeight)
                .safeDrawingPadding()
                .padding(horizontal = 24.dp, vertical = if (compactHeight) 10.dp else 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top section: Enlarged Face Scanner / Emblem + Title + Status + Lockout Countdown
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(sectionSpacing),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = if (compactHeight) 2.dp else 8.dp)
            ) {
                if (faceAutoScanActive) {
                    FaceLiveScannerRing(
                        enrolledTemplates = enrolledFaceTemplates,
                        onMatched = onBiometricUnlocked,
                        onStatusChanged = { st, msg ->
                            faceStatusState = st
                            faceStatusMessage = msg
                        },
                        ringSize = faceRingSize,
                        hideCameraPreview = hideFaceCameraPreview,
                        requireEyesOpen = faceRequireEyesOpen,
                        onLowLightChanged = { faceLowLightFillActive = it }
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(if (compactHeight) 50.dp else 58.dp)
                            .clip(CircleShape)
                            .background(
                                if (isLockedOut) {
                                    MaterialTheme.colorScheme.error.copy(alpha = 0.16f)
                                } else {
                                    MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                                }
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (faceRequested && !isLockedOut) Icons.Filled.Face else Icons.Filled.Lock,
                            contentDescription = "Kunci Bikora SmartKey",
                            tint = if (isLockedOut) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(if (compactHeight) 24.dp else 28.dp)
                        )
                    }
                }

                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (!activeMotorName.isNullOrBlank()) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                            modifier = Modifier.padding(bottom = 4.dp)
                        ) {
                            Icon(
                                imageVector = SaramaDesignTokens.filledVehicleIcon(isCarMode),
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = activeMotorName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                    Text(
                        text = "Bikora SmartKey",
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))

                    val subtitleText = when {
                        isLockedOut -> "Coba lagi dalam $lockoutRemainingSec dtk"
                        errorText != null -> errorText!!
                        faceAutoScanActive && !faceStatusMessage.isNullOrBlank() -> faceStatusMessage!!
                        faceAutoScanActive -> "Pindai wajah"
                        activeMethod == AppLockMethod.PATTERN -> "Gambar pola"
                        else -> "Masukkan PIN"
                    }
                    val subtitleColor = when {
                        isLockedOut -> MaterialTheme.colorScheme.error
                        errorText != null -> MaterialTheme.colorScheme.error
                        faceAutoScanActive && faceStatusState == FaceScanUiState.RECOGNIZED -> onlineTint
                        faceAutoScanActive && faceStatusState == FaceScanUiState.UNRECOGNIZED -> MaterialTheme.colorScheme.error
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    Text(
                        text = subtitleText,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = if (isLockedOut || faceStatusState == FaceScanUiState.RECOGNIZED) {
                            FontWeight.SemiBold
                        } else {
                            FontWeight.Normal
                        },
                        color = subtitleColor,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.testTag("text_lock_subtitle")
                    )

                    if (faceRequested && !cameraGranted) {
                        Spacer(modifier = Modifier.height(4.dp))
                        TextButton(
                            onClick = { cameraPermissionLauncher.launch(Manifest.permission.CAMERA) },
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("btn_lock_enable_camera_face")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Face,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Izinkan Kamera")
                        }
                    }
                }
            }

            // Bottom ergonomic thumb-zone: Mode Switcher + PIN Keypad / Pattern Pad
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (compactHeight) 12.dp else 16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = if (compactHeight) 4.dp else 12.dp)
            ) {
                if (hasPin && hasPattern) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(24.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AppLockMethod.entries.forEach { method ->
                            val selected = activeMethod == method
                            val tint by animateColorAsState(
                                targetValue = if (selected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurface.copy(alpha = 0.56f)
                                },
                                label = "lock_mode_${method.name}"
                            )
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = !isVerifying) {
                                        HapticHelper.vibrateTick(context, strong = false)
                                        activeMethod = method
                                        errorText = null
                                        entered = ""
                                        patternFeedback = PatternPadFeedback.NORMAL
                                        patternResetNonce++
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                                    .testTag("lock_switch_${method.name.lowercase()}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (method == AppLockMethod.PIN) Icons.Filled.Password else PatternGridIcon,
                                        contentDescription = null,
                                        tint = tint,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = method.shortLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = tint
                                    )
                                }
                                Spacer(modifier = Modifier.height(3.dp))
                                Box(
                                    modifier = Modifier
                                        .width(if (selected) 26.dp else 0.dp)
                                        .height(2.dp)
                                        .clip(CircleShape)
                                        .background(MaterialTheme.colorScheme.primary)
                                )
                            }
                        }
                    }
                }

                AnimatedContent(
                    targetState = activeMethod,
                    transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                    label = "lock_method_content"
                ) { method ->
                    if (method == AppLockMethod.PATTERN && hasPattern) {
                        val padSize = when {
                            compactHeight -> 212.dp
                            faceAutoScanActive -> 228.dp
                            else -> 260.dp
                        }
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.50f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("frame_lock_pattern_pad")
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 16.dp)
                            ) {
                                PatternLockPad(
                                    onPatternCompleted = ::handlePatternAttempt,
                                    feedbackState = patternFeedback,
                                    resetNonce = patternResetNonce,
                                    enabled = !isLockedOut && !isVerifying,
                                    modifier = Modifier
                                        .size(padSize)
                                        .graphicsLayer { alpha = if (isLockedOut) 0.42f else 1f },
                                    testTagName = "lock_pattern_pad"
                                )
                                if (fingerprintReady) {
                                    FilledTonalIconButton(
                                        onClick = {
                                            HapticHelper.vibrateTick(context, strong = false)
                                            triggerFingerprint()
                                        },
                                        enabled = !isLockedOut && !isVerifying,
                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                        ),
                                        modifier = Modifier
                                            .size(52.dp)
                                            .testTag("pin_key_biometric")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Filled.Fingerprint,
                                            contentDescription = "Sidik Jari",
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(if (compactHeight) 14.dp else 18.dp)
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(18.dp),
                                modifier = Modifier.offset { IntOffset(shakeOffset.value.roundToInt(), 0) }
                            ) {
                                repeat(4) { idx ->
                                    val filled = idx < entered.length
                                    val dotScaleState = animateFloatAsState(
                                        targetValue = if (filled) 1.18f else 1.0f,
                                        animationSpec = spring(
                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                            stiffness = Spring.StiffnessMedium
                                        ),
                                        label = "pin_dot_scale_$idx"
                                    )
                                    val dotTint by animateColorAsState(
                                        targetValue = when {
                                            isLockedOut || errorText != null -> MaterialTheme.colorScheme.error
                                            filled -> MaterialTheme.colorScheme.primary
                                            else -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.55f)
                                        },
                                        label = "pin_dot_color_$idx"
                                    )
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .graphicsLayer {
                                                val s = dotScaleState.value
                                                scaleX = s
                                                scaleY = s
                                            }
                                            .clip(CircleShape)
                                            .then(
                                                if (filled || isLockedOut || errorText != null) {
                                                    Modifier.background(dotTint)
                                                } else {
                                                    Modifier.border(1.6.dp, dotTint, CircleShape)
                                                }
                                            )
                                    )
                                }
                            }

                            val rows = listOf(
                                listOf("1", "2", "3"),
                                listOf("4", "5", "6"),
                                listOf("7", "8", "9"),
                                listOf("BIO", "0", "DEL")
                            )

                            Column(
                                verticalArrangement = Arrangement.spacedBy(rowSpacing),
                                modifier = Modifier.graphicsLayer { alpha = if (isLockedOut) 0.42f else 1f }
                            ) {
                                rows.forEach { row ->
                                    Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                                        row.forEach { key ->
                                            when (key) {
                                                "BIO" -> if (fingerprintReady) {
                                                    FilledTonalIconButton(
                                                        onClick = {
                                                            HapticHelper.vibrateTick(context, strong = false)
                                                            triggerFingerprint()
                                                        },
                                                        enabled = !isLockedOut && !isVerifying,
                                                        colors = IconButtonDefaults.filledTonalIconButtonColors(
                                                            containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                                                            contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                                                        ),
                                                        modifier = Modifier
                                                            .size(keySize)
                                                            .testTag("pin_key_biometric")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Filled.Fingerprint,
                                                            contentDescription = "Sidik Jari",
                                                            modifier = Modifier.size(28.dp)
                                                        )
                                                    }
                                                } else {
                                                    Spacer(modifier = Modifier.size(keySize))
                                                }
                                                "DEL" -> IconButton(
                                                    onClick = {
                                                        if (!isLockedOut && !isVerifying && entered.isNotEmpty()) {
                                                            HapticHelper.vibrateTick(context, strong = false)
                                                            entered = entered.dropLast(1)
                                                            errorText = null
                                                        }
                                                    },
                                                    enabled = !isLockedOut && !isVerifying,
                                                    modifier = Modifier
                                                        .size(keySize)
                                                        .testTag("pin_key_del")
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.AutoMirrored.Filled.Backspace,
                                                        contentDescription = "Hapus digit",
                                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        modifier = Modifier.size(24.dp)
                                                    )
                                                }
                                                else -> Surface(
                                                    onClick = { appendDigit(key) },
                                                    enabled = !isLockedOut && !isVerifying,
                                                    shape = CircleShape,
                                                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.86f),
                                                    modifier = Modifier
                                                        .size(keySize)
                                                        .testTag("pin_key_$key")
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = key,
                                                            fontFamily = JetBrainsMonoFamily,
                                                            style = MaterialTheme.typography.headlineMedium,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onSurface
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
