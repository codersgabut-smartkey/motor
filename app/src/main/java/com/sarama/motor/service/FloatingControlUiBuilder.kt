package com.sarama.motor.service

import android.animation.Animator
import android.animation.AnimatorListenerAdapter
import android.animation.AnimatorSet
import android.animation.ObjectAnimator
import android.animation.ValueAnimator
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.os.Build
import android.util.TypedValue
import android.view.Gravity
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.animation.AccelerateInterpolator
import android.view.animation.DecelerateInterpolator
import android.view.animation.OvershootInterpolator
import android.widget.FrameLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.core.content.ContextCompat
import com.sarama.motor.data.AccentTheme
import com.sarama.motor.ui.theme.toCarCockpitTheme
import com.sarama.motor.ui.theme.toMotorCockpitTheme
import kotlin.math.abs

internal enum class HudPodId {
    HIDUP, MATI, KONTAK
}

internal data class HudPodRefs(
    val id: HudPodId,
    val container: LinearLayout,
    val edgeBar: View,
    val iconCircle: FrameLayout,
    val iconView: ImageView,
    val labelView: TextView
)

internal data class FloatingMaterialPalette(
    val isDark: Boolean,
    val surfaceContainer: Int,
    val surfaceContainerHigh: Int,
    val surfaceContainerHighest: Int,
    val onSurface: Int,
    val onSurfaceVariant: Int,
    val outlineVariant: Int,
    val primary: Int,
    val onPrimary: Int,
    val primaryContainer: Int,
    val onPrimaryContainer: Int,
    val secondaryContainer: Int,
    val onSecondaryContainer: Int,
    val errorContainer: Int,
    val onErrorContainer: Int,
    val readyAccent: Int,
    val infoAccent: Int,
    val warningAccent: Int,
    val dangerAccent: Int,
    val activeStartBg: Int,
    val activeStartInk: Int,
    val activeStopBg: Int,
    val activeStopInk: Int,
    val activeKontakBg: Int,
    val activeKontakInk: Int
)

internal fun resolveFloatingMaterialPalette(
    context: Context,
    darkTheme: Boolean,
    accentTheme: AccentTheme,
    isCarMode: Boolean = false,
    motorTheme: com.sarama.motor.ui.theme.MotorCockpitTheme = accentTheme.toMotorCockpitTheme(),
    carTheme: com.sarama.motor.ui.theme.CarCockpitTheme = accentTheme.toCarCockpitTheme()
): FloatingMaterialPalette {
    val scheme = com.sarama.motor.ui.theme.resolveCockpitColorScheme(
        isCarMode = isCarMode,
        darkTheme = darkTheme,
        motorTheme = motorTheme,
        carTheme = carTheme
    )
    fun androidx.compose.ui.graphics.Color.toArgbInt(): Int =
        Color.argb(
            (alpha * 255f).toInt().coerceIn(0, 255),
            (red * 255f).toInt().coerceIn(0, 255),
            (green * 255f).toInt().coerceIn(0, 255),
            (blue * 255f).toInt().coerceIn(0, 255)
        )

    return FloatingMaterialPalette(
        isDark = darkTheme,
        surfaceContainer = withAlpha(scheme.surfaceContainer.toArgbInt(), if (darkTheme) 245 else 248),
        surfaceContainerHigh = scheme.surfaceContainerHigh.toArgbInt(),
        surfaceContainerHighest = scheme.surfaceContainerHighest.toArgbInt(),
        onSurface = scheme.onSurface.toArgbInt(),
        onSurfaceVariant = scheme.onSurfaceVariant.toArgbInt(),
        outlineVariant = withAlpha(scheme.outlineVariant.toArgbInt(), if (darkTheme) 160 else 185),
        primary = scheme.primary.toArgbInt(),
        onPrimary = scheme.onPrimary.toArgbInt(),
        primaryContainer = scheme.primaryContainer.toArgbInt(),
        onPrimaryContainer = scheme.onPrimaryContainer.toArgbInt(),
        secondaryContainer = scheme.secondaryContainer.toArgbInt(),
        onSecondaryContainer = scheme.onSecondaryContainer.toArgbInt(),
        errorContainer = scheme.errorContainer.toArgbInt(),
        onErrorContainer = scheme.onErrorContainer.toArgbInt(),
        readyAccent = scheme.tertiary.toArgbInt(),
        infoAccent = scheme.primary.toArgbInt(),
        warningAccent = Color.parseColor(if (darkTheme) "#FFB786" else "#B45309"),
        dangerAccent = scheme.error.toArgbInt(),
        activeStartBg = scheme.tertiaryContainer.toArgbInt(),
        activeStartInk = scheme.onTertiaryContainer.toArgbInt(),
        activeStopBg = scheme.errorContainer.toArgbInt(),
        activeStopInk = scheme.onErrorContainer.toArgbInt(),
        activeKontakBg = scheme.primaryContainer.toArgbInt(),
        activeKontakInk = scheme.onPrimaryContainer.toArgbInt()
    )
}

internal fun Context.dp(value: Int): Int = dpFloat(value.toFloat()).toInt()

internal fun Context.dpFloat(value: Float): Float = TypedValue.applyDimension(
    TypedValue.COMPLEX_UNIT_DIP,
    value,
    resources.displayMetrics
)

internal fun withAlpha(color: Int, alpha: Int): Int {
    return Color.argb(alpha.coerceIn(0, 255), Color.red(color), Color.green(color), Color.blue(color))
}

internal fun buildM3RoundedDrawable(
    fillColor: Int,
    strokeColor: Int = Color.TRANSPARENT,
    strokeWidthPx: Int = 0,
    cornerRadiusPx: Float
): GradientDrawable {
    return GradientDrawable().apply {
        shape = GradientDrawable.RECTANGLE
        cornerRadius = cornerRadiusPx
        setColor(fillColor)
        if (strokeWidthPx > 0 && strokeColor != Color.TRANSPARENT) {
            setStroke(strokeWidthPx, strokeColor)
        }
    }
}

internal fun Context.createMaterialYouPod(
    id: HudPodId,
    label: String,
    iconRes: Int,
    weight: Float,
    marginEndDp: Int,
    onClick: () -> Unit
): HudPodRefs {
    val edgeBar = View(this).apply {
        visibility = View.GONE
    }

    val iconView = ImageView(this).apply {
        setImageResource(iconRes)
        layoutParams = FrameLayout.LayoutParams(dp(16), dp(16), Gravity.CENTER)
    }

    val iconCircle = FrameLayout(this).apply {
        layoutParams = LinearLayout.LayoutParams(dp(28), dp(28)).apply {
            marginEnd = dp(7)
        }
        addView(iconView)
    }

    val labelView = TextView(this).apply {
        text = label
        gravity = Gravity.CENTER_VERTICAL
        typeface = Typeface.DEFAULT_BOLD
        letterSpacing = 0.02f
        setTextSize(TypedValue.COMPLEX_UNIT_SP, 12f)
        maxLines = 1
    }

    val container = LinearLayout(this).apply {
        orientation = LinearLayout.HORIZONTAL
        gravity = Gravity.CENTER
        minimumHeight = dp(48)
        setPadding(dp(10), dp(8), dp(10), dp(8))
        elevation = 0f
        layoutParams = LinearLayout.LayoutParams(
            0,
            LinearLayout.LayoutParams.WRAP_CONTENT,
            weight
        ).apply {
            marginEnd = dp(marginEndDp)
        }
        addView(edgeBar)
        addView(iconCircle)
        addView(labelView)
        contentDescription = label

        setOnClickListener { pod ->
            runCatching { pod.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY) }
            animateTapPop(pod)
            onClick()
        }
    }

    return HudPodRefs(
        id = id,
        container = container,
        edgeBar = edgeBar,
        iconCircle = iconCircle,
        iconView = iconView,
        labelView = labelView
    )
}

/**
 * Material You tonal pod state styling:
 * - Active pod adopts its tonal container fill (e.g., primaryContainer / errorContainer / green container)
 * - Inactive pods sit cleanly on borderless surfaceContainerHigh with tinted icon badges
 */
internal fun Context.applyPodVisualStateToRefs(
    podRefs: Map<HudPodId, HudPodRefs>,
    selected: HudPodId?,
    palette: FloatingMaterialPalette
) {
    val cornerRadius = dpFloat(20f)
    podRefs.values.forEach { pod ->
        val isActive = pod.id == selected
        val (activeBg, activeInk, idleIconTint) = when (pod.id) {
            HudPodId.HIDUP -> Triple(palette.activeStartBg, palette.activeStartInk, palette.readyAccent)
            HudPodId.MATI -> Triple(palette.activeStopBg, palette.activeStopInk, palette.dangerAccent)
            HudPodId.KONTAK -> Triple(palette.activeKontakBg, palette.activeKontakInk, palette.primary)
        }

        if (isActive) {
            pod.container.background = buildM3RoundedDrawable(
                fillColor = activeBg,
                cornerRadiusPx = cornerRadius
            )
            pod.iconCircle.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(withAlpha(activeInk, 34))
            }
            pod.iconView.setColorFilter(activeInk)
            pod.labelView.setTextColor(activeInk)
        } else {
            pod.container.background = buildM3RoundedDrawable(
                fillColor = palette.surfaceContainerHigh,
                cornerRadiusPx = cornerRadius
            )
            pod.iconCircle.background = GradientDrawable().apply {
                shape = GradientDrawable.OVAL
                setColor(palette.surfaceContainerHighest)
            }
            pod.iconView.setColorFilter(idleIconTint)
            pod.labelView.setTextColor(palette.onSurface)
        }
    }
}

internal fun animateTapPop(view: View) {
    view.animate().cancel()
    view.scaleX = 0.93f
    view.scaleY = 0.93f
    view.animate()
        .scaleX(1f)
        .scaleY(1f)
        .setDuration(150L)
        .setInterpolator(OvershootInterpolator(1.35f))
        .start()
}

internal fun createDotPulseAnimator(dot: View): ObjectAnimator {
    return ObjectAnimator.ofFloat(dot, View.ALPHA, 1f, 0.35f).apply {
        duration = 1100L
        repeatMode = ValueAnimator.REVERSE
        repeatCount = ValueAnimator.INFINITE
        start()
    }
}

internal fun createOverlayEnterAnimator(target: View, durationMs: Long): AnimatorSet {
    target.visibility = View.VISIBLE
    target.isEnabled = true

    val alphaAnim = ObjectAnimator.ofFloat(target, View.ALPHA, target.alpha, 1f).apply {
        duration = durationMs
        interpolator = DecelerateInterpolator(1.8f)
    }
    val scaleXAnim = ObjectAnimator.ofFloat(target, View.SCALE_X, target.scaleX, 1f).apply {
        duration = durationMs
        interpolator = DecelerateInterpolator(1.6f)
    }
    val scaleYAnim = ObjectAnimator.ofFloat(target, View.SCALE_Y, target.scaleY, 1f).apply {
        duration = durationMs
        interpolator = OvershootInterpolator(1.08f)
    }
    val translateYAnim = ObjectAnimator.ofFloat(target, View.TRANSLATION_Y, target.translationY, 0f).apply {
        duration = durationMs
        interpolator = DecelerateInterpolator(1.8f)
    }

    return AnimatorSet().apply {
        playTogether(alphaAnim, scaleXAnim, scaleYAnim, translateYAnim)
        start()
    }
}

internal fun Context.createOverlayExitAnimator(
    target: View,
    durationMs: Long,
    isDismissingProvider: () -> Boolean,
    onCompleted: () -> Unit
): AnimatorSet {
    val alphaAnim = ObjectAnimator.ofFloat(target, View.ALPHA, target.alpha, 0f)
    val scaleYAnim = ObjectAnimator.ofFloat(target, View.SCALE_Y, target.scaleY, 0.88f)
    val translateYAnim = ObjectAnimator.ofFloat(target, View.TRANSLATION_Y, target.translationY, -dp(10).toFloat())

    return AnimatorSet().apply {
        duration = durationMs
        interpolator = AccelerateInterpolator(1.6f)
        playTogether(alphaAnim, scaleYAnim, translateYAnim)
        addListener(object : AnimatorListenerAdapter() {
            private var cancelled = false

            override fun onAnimationCancel(animation: Animator) {
                cancelled = true
            }

            override fun onAnimationEnd(animation: Animator) {
                if (cancelled || !isDismissingProvider()) return
                onCompleted()
            }
        })
        start()
    }
}

/**
 * Keeps the HUD dock locked edge-to-edge horizontally (x = 0) while allowing gentle vertical
 * adjustment along the screen height if the user drags the feedback bar up or down.
 */
internal fun Context.attachVerticalSlideListener(
    handleView: View,
    wm: WindowManager,
    root: View,
    params: WindowManager.LayoutParams,
    isDismissingProvider: () -> Boolean
) {
    var initialY = 0
    var touchY = 0f
    var moved = false

    handleView.setOnTouchListener { view, event ->
        if (isDismissingProvider()) return@setOnTouchListener true
        when (event.action) {
            MotionEvent.ACTION_DOWN -> {
                initialY = params.y
                touchY = event.rawY
                moved = false
                true
            }
            MotionEvent.ACTION_MOVE -> {
                val dy = (event.rawY - touchY).toInt()
                if (abs(dy) > dp(4)) {
                    moved = true
                    val maxY = (resources.displayMetrics.heightPixels - dp(150)).coerceAtLeast(dp(48))
                    params.x = 0
                    params.y = (initialY + dy).coerceIn(dp(24), maxY)
                    runCatching { wm.updateViewLayout(root, params) }
                }
                true
            }
            MotionEvent.ACTION_UP -> {
                if (!moved) {
                    view.performClick()
                }
                true
            }
            else -> true
        }
    }
}
