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
    accentTheme: AccentTheme
): FloatingMaterialPalette {
    val useDynamicWallpaper = accentTheme == AccentTheme.DYNAMIC && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    if (useDynamicWallpaper && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val neutral50 = ContextCompat.getColor(context, android.R.color.system_neutral1_50)
        val neutral100 = ContextCompat.getColor(context, android.R.color.system_neutral1_100)
        val neutral200 = ContextCompat.getColor(context, android.R.color.system_neutral1_200)
        val neutral700 = ContextCompat.getColor(context, android.R.color.system_neutral1_700)
        val neutral800 = ContextCompat.getColor(context, android.R.color.system_neutral1_800)
        val neutral900 = ContextCompat.getColor(context, android.R.color.system_neutral1_900)
        val accent1_100 = ContextCompat.getColor(context, android.R.color.system_accent1_100)
        val accent1_200 = ContextCompat.getColor(context, android.R.color.system_accent1_200)
        val accent1_600 = ContextCompat.getColor(context, android.R.color.system_accent1_600)
        val accent1_700 = ContextCompat.getColor(context, android.R.color.system_accent1_700)
        val accent1_900 = ContextCompat.getColor(context, android.R.color.system_accent1_900)
        val accent2_100 = ContextCompat.getColor(context, android.R.color.system_accent2_100)
        val accent2_700 = ContextCompat.getColor(context, android.R.color.system_accent2_700)
        val accent2_900 = ContextCompat.getColor(context, android.R.color.system_accent2_900)

        return if (darkTheme) {
            FloatingMaterialPalette(
                isDark = true,
                surfaceContainer = withAlpha(neutral900, 244),
                surfaceContainerHigh = neutral800,
                surfaceContainerHighest = neutral700,
                onSurface = neutral50,
                onSurfaceVariant = neutral200,
                outlineVariant = withAlpha(neutral700, 150),
                primary = accent1_200,
                onPrimary = accent1_900,
                primaryContainer = accent1_700,
                onPrimaryContainer = accent1_100,
                secondaryContainer = accent2_700,
                onSecondaryContainer = accent2_100,
                errorContainer = Color.parseColor("#93000A"),
                onErrorContainer = Color.parseColor("#FFDAD6"),
                readyAccent = Color.parseColor("#8CD9B2"),
                infoAccent = accent1_200,
                warningAccent = Color.parseColor("#FFB786"),
                dangerAccent = Color.parseColor("#FFB4AB"),
                activeStartBg = Color.parseColor("#0A5136"),
                activeStartInk = Color.parseColor("#A8F5CD"),
                activeStopBg = Color.parseColor("#93000A"),
                activeStopInk = Color.parseColor("#FFDAD6"),
                activeKontakBg = accent1_700,
                activeKontakInk = accent1_100
            )
        } else {
            FloatingMaterialPalette(
                isDark = false,
                surfaceContainer = withAlpha(neutral50, 246),
                surfaceContainerHigh = neutral100,
                surfaceContainerHighest = neutral200,
                onSurface = neutral900,
                onSurfaceVariant = neutral700,
                outlineVariant = withAlpha(neutral200, 180),
                primary = accent1_600,
                onPrimary = Color.WHITE,
                primaryContainer = accent1_100,
                onPrimaryContainer = accent1_900,
                secondaryContainer = accent2_100,
                onSecondaryContainer = accent2_900,
                errorContainer = Color.parseColor("#FFDAD6"),
                onErrorContainer = Color.parseColor("#410002"),
                readyAccent = Color.parseColor("#006C47"),
                infoAccent = accent1_600,
                warningAccent = Color.parseColor("#964900"),
                dangerAccent = Color.parseColor("#BA1A1A"),
                activeStartBg = Color.parseColor("#A8F5CD"),
                activeStartInk = Color.parseColor("#002112"),
                activeStopBg = Color.parseColor("#FFDAD6"),
                activeStopInk = Color.parseColor("#410002"),
                activeKontakBg = accent1_100,
                activeKontakInk = accent1_900
            )
        }
    }

    return if (darkTheme) {
        when (accentTheme) {
            AccentTheme.DYNAMIC -> FloatingMaterialPalette(
                isDark = true,
                surfaceContainer = withAlpha(0xFF211F26.toInt(), 245),
                surfaceContainerHigh = 0xFF2B2930.toInt(),
                surfaceContainerHighest = 0xFF36343B.toInt(),
                onSurface = 0xFFE6E0E9.toInt(),
                onSurfaceVariant = 0xFFCAC4D0.toInt(),
                outlineVariant = withAlpha(0xFF49454F.toInt(), 150),
                primary = 0xFFD0BCFF.toInt(),
                onPrimary = 0xFF381E72.toInt(),
                primaryContainer = 0xFF4F378B.toInt(),
                onPrimaryContainer = 0xFFEADDFF.toInt(),
                secondaryContainer = 0xFF4A4458.toInt(),
                onSecondaryContainer = 0xFFE8DEF8.toInt(),
                errorContainer = Color.parseColor("#93000A"),
                onErrorContainer = Color.parseColor("#FFDAD6"),
                readyAccent = Color.parseColor("#8CD9B2"),
                infoAccent = 0xFFD0BCFF.toInt(),
                warningAccent = Color.parseColor("#FFB786"),
                dangerAccent = Color.parseColor("#FFB4AB"),
                activeStartBg = Color.parseColor("#0A5136"),
                activeStartInk = Color.parseColor("#A8F5CD"),
                activeStopBg = Color.parseColor("#93000A"),
                activeStopInk = Color.parseColor("#FFDAD6"),
                activeKontakBg = 0xFF4F378B.toInt(),
                activeKontakInk = 0xFFEADDFF.toInt()
            )
            AccentTheme.AMBER -> FloatingMaterialPalette(
                isDark = true,
                surfaceContainer = withAlpha(0xFF251E1A.toInt(), 245),
                surfaceContainerHigh = 0xFF302824.toInt(),
                surfaceContainerHighest = 0xFF3B332F.toInt(),
                onSurface = 0xFFEDE0D9.toInt(),
                onSurfaceVariant = 0xFFD7C2B7.toInt(),
                outlineVariant = withAlpha(0xFF52443C.toInt(), 150),
                primary = 0xFFFFB786.toInt(),
                onPrimary = 0xFF502400.toInt(),
                primaryContainer = 0xFF723600.toInt(),
                onPrimaryContainer = 0xFFFFDCC5.toInt(),
                secondaryContainer = 0xFF5B4130.toInt(),
                onSecondaryContainer = 0xFFFFDCC5.toInt(),
                errorContainer = Color.parseColor("#93000A"),
                onErrorContainer = Color.parseColor("#FFDAD6"),
                readyAccent = Color.parseColor("#8CD9B2"),
                infoAccent = 0xFFFFB786.toInt(),
                warningAccent = Color.parseColor("#FFB786"),
                dangerAccent = Color.parseColor("#FFB4AB"),
                activeStartBg = Color.parseColor("#0A5136"),
                activeStartInk = Color.parseColor("#A8F5CD"),
                activeStopBg = Color.parseColor("#93000A"),
                activeStopInk = Color.parseColor("#FFDAD6"),
                activeKontakBg = 0xFF723600.toInt(),
                activeKontakInk = 0xFFFFDCC5.toInt()
            )
            AccentTheme.RED -> FloatingMaterialPalette(
                isDark = true,
                surfaceContainer = withAlpha(0xFF271D1D.toInt(), 245),
                surfaceContainerHigh = 0xFF322827.toInt(),
                surfaceContainerHighest = 0xFF3D3232.toInt(),
                onSurface = 0xFFF0DEDD.toInt(),
                onSurfaceVariant = 0xFFD8C2BF.toInt(),
                outlineVariant = withAlpha(0xFF534341.toInt(), 150),
                primary = 0xFFFFB4AC.toInt(),
                onPrimary = 0xFF68030A.toInt(),
                primaryContainer = 0xFF911319.toInt(),
                onPrimaryContainer = 0xFFFFDAD6.toInt(),
                secondaryContainer = 0xFF5D3F3C.toInt(),
                onSecondaryContainer = 0xFFFFDAD6.toInt(),
                errorContainer = Color.parseColor("#93000A"),
                onErrorContainer = Color.parseColor("#FFDAD6"),
                readyAccent = Color.parseColor("#8CD9B2"),
                infoAccent = 0xFFFFB4AC.toInt(),
                warningAccent = Color.parseColor("#FFB786"),
                dangerAccent = Color.parseColor("#FFB4AB"),
                activeStartBg = Color.parseColor("#0A5136"),
                activeStartInk = Color.parseColor("#A8F5CD"),
                activeStopBg = Color.parseColor("#93000A"),
                activeStopInk = Color.parseColor("#FFDAD6"),
                activeKontakBg = 0xFF911319.toInt(),
                activeKontakInk = 0xFFFFDAD6.toInt()
            )
            AccentTheme.BLUE -> FloatingMaterialPalette(
                isDark = true,
                surfaceContainer = withAlpha(0xFF1D2028.toInt(), 245),
                surfaceContainerHigh = 0xFF282A33.toInt(),
                surfaceContainerHighest = 0xFF33353E.toInt(),
                onSurface = 0xFFE2E2EB.toInt(),
                onSurfaceVariant = 0xFFC4C6D0.toInt(),
                outlineVariant = withAlpha(0xFF44474F.toInt(), 150),
                primary = 0xFFADC6FF.toInt(),
                onPrimary = 0xFF002E69.toInt(),
                primaryContainer = 0xFF004494.toInt(),
                onPrimaryContainer = 0xFFD8E2FF.toInt(),
                secondaryContainer = 0xFF3F4759.toInt(),
                onSecondaryContainer = 0xFFDBE2F9.toInt(),
                errorContainer = Color.parseColor("#93000A"),
                onErrorContainer = Color.parseColor("#FFDAD6"),
                readyAccent = Color.parseColor("#8CD9B2"),
                infoAccent = 0xFFADC6FF.toInt(),
                warningAccent = Color.parseColor("#FFB786"),
                dangerAccent = Color.parseColor("#FFB4AB"),
                activeStartBg = Color.parseColor("#0A5136"),
                activeStartInk = Color.parseColor("#A8F5CD"),
                activeStopBg = Color.parseColor("#93000A"),
                activeStopInk = Color.parseColor("#FFDAD6"),
                activeKontakBg = 0xFF004494.toInt(),
                activeKontakInk = 0xFFD8E2FF.toInt()
            )
            AccentTheme.GREEN -> FloatingMaterialPalette(
                isDark = true,
                surfaceContainer = withAlpha(0xFF1C211D.toInt(), 245),
                surfaceContainerHigh = 0xFF262B27.toInt(),
                surfaceContainerHighest = 0xFF313632.toInt(),
                onSurface = 0xFFDFE4DD.toInt(),
                onSurfaceVariant = 0xFFC0C9C0.toInt(),
                outlineVariant = withAlpha(0xFF404942.toInt(), 150),
                primary = 0xFF7ADBA5.toInt(),
                onPrimary = 0xFF003821.toInt(),
                primaryContainer = 0xFF005232.toInt(),
                onPrimaryContainer = 0xFF96F8C0.toInt(),
                secondaryContainer = 0xFF364B3D.toInt(),
                onSecondaryContainer = 0xFFD0E8D5.toInt(),
                errorContainer = Color.parseColor("#93000A"),
                onErrorContainer = Color.parseColor("#FFDAD6"),
                readyAccent = Color.parseColor("#8CD9B2"),
                infoAccent = 0xFF7ADBA5.toInt(),
                warningAccent = Color.parseColor("#FFB786"),
                dangerAccent = Color.parseColor("#FFB4AB"),
                activeStartBg = Color.parseColor("#0A5136"),
                activeStartInk = Color.parseColor("#A8F5CD"),
                activeStopBg = Color.parseColor("#93000A"),
                activeStopInk = Color.parseColor("#FFDAD6"),
                activeKontakBg = 0xFF005232.toInt(),
                activeKontakInk = 0xFF96F8C0.toInt()
            )
            AccentTheme.CYAN -> FloatingMaterialPalette(
                isDark = true,
                surfaceContainer = withAlpha(0xFF1B2023.toInt(), 245),
                surfaceContainerHigh = 0xFF252B2E.toInt(),
                surfaceContainerHighest = 0xFF303639.toInt(),
                onSurface = 0xFFDFE3E6.toInt(),
                onSurfaceVariant = 0xFFBFC8CD.toInt(),
                outlineVariant = withAlpha(0xFF40484C.toInt(), 150),
                primary = 0xFF7DD3F5.toInt(),
                onPrimary = 0xFF003546.toInt(),
                primaryContainer = 0xFF004D64.toInt(),
                onPrimaryContainer = 0xFFBBEBFF.toInt(),
                secondaryContainer = 0xFF344A52.toInt(),
                onSecondaryContainer = 0xFFCFE6F0.toInt(),
                errorContainer = Color.parseColor("#93000A"),
                onErrorContainer = Color.parseColor("#FFDAD6"),
                readyAccent = Color.parseColor("#8CD9B2"),
                infoAccent = 0xFF7DD3F5.toInt(),
                warningAccent = Color.parseColor("#FFB786"),
                dangerAccent = Color.parseColor("#FFB4AB"),
                activeStartBg = Color.parseColor("#0A5136"),
                activeStartInk = Color.parseColor("#A8F5CD"),
                activeStopBg = Color.parseColor("#93000A"),
                activeStopInk = Color.parseColor("#FFDAD6"),
                activeKontakBg = 0xFF004D64.toInt(),
                activeKontakInk = 0xFFBBEBFF.toInt()
            )
        }
    } else {
        when (accentTheme) {
            AccentTheme.DYNAMIC -> FloatingMaterialPalette(
                isDark = false,
                surfaceContainer = withAlpha(0xFFF3EDF7.toInt(), 248),
                surfaceContainerHigh = 0xFFECE6F0.toInt(),
                surfaceContainerHighest = 0xFFE6E0E9.toInt(),
                onSurface = 0xFF1D1B20.toInt(),
                onSurfaceVariant = 0xFF49454F.toInt(),
                outlineVariant = withAlpha(0xFFCAC4D0.toInt(), 180),
                primary = 0xFF6750A4.toInt(),
                onPrimary = Color.WHITE,
                primaryContainer = 0xFFEADDFF.toInt(),
                onPrimaryContainer = 0xFF21005D.toInt(),
                secondaryContainer = 0xFFE8DEF8.toInt(),
                onSecondaryContainer = 0xFF1D192B.toInt(),
                errorContainer = Color.parseColor("#FFDAD6"),
                onErrorContainer = Color.parseColor("#410002"),
                readyAccent = Color.parseColor("#006C47"),
                infoAccent = 0xFF6750A4.toInt(),
                warningAccent = Color.parseColor("#964900"),
                dangerAccent = Color.parseColor("#BA1A1A"),
                activeStartBg = Color.parseColor("#A8F5CD"),
                activeStartInk = Color.parseColor("#002112"),
                activeStopBg = Color.parseColor("#FFDAD6"),
                activeStopInk = Color.parseColor("#410002"),
                activeKontakBg = 0xFFEADDFF.toInt(),
                activeKontakInk = 0xFF21005D.toInt()
            )
            AccentTheme.AMBER -> FloatingMaterialPalette(
                isDark = false,
                surfaceContainer = withAlpha(0xFFF9EBE3.toInt(), 248),
                surfaceContainerHigh = 0xFFF3E5DD.toInt(),
                surfaceContainerHighest = 0xFFEDE0D8.toInt(),
                onSurface = 0xFF221A15.toInt(),
                onSurfaceVariant = 0xFF52443C.toInt(),
                outlineVariant = withAlpha(0xFFD7C2B7.toInt(), 180),
                primary = 0xFF964900.toInt(),
                onPrimary = Color.WHITE,
                primaryContainer = 0xFFFFDCC5.toInt(),
                onPrimaryContainer = 0xFF311300.toInt(),
                secondaryContainer = 0xFFFFDCC5.toInt(),
                onSecondaryContainer = 0xFF2B1709.toInt(),
                errorContainer = Color.parseColor("#FFDAD6"),
                onErrorContainer = Color.parseColor("#410002"),
                readyAccent = Color.parseColor("#006C47"),
                infoAccent = 0xFF964900.toInt(),
                warningAccent = Color.parseColor("#964900"),
                dangerAccent = Color.parseColor("#BA1A1A"),
                activeStartBg = Color.parseColor("#A8F5CD"),
                activeStartInk = Color.parseColor("#002112"),
                activeStopBg = Color.parseColor("#FFDAD6"),
                activeStopInk = Color.parseColor("#410002"),
                activeKontakBg = 0xFFFFDCC5.toInt(),
                activeKontakInk = 0xFF311300.toInt()
            )
            AccentTheme.RED -> FloatingMaterialPalette(
                isDark = false,
                surfaceContainer = withAlpha(0xFFFCEAE9.toInt(), 248),
                surfaceContainerHigh = 0xFFF6E4E3.toInt(),
                surfaceContainerHighest = 0xFFF0DEDD.toInt(),
                onSurface = 0xFF231919.toInt(),
                onSurfaceVariant = 0xFF534341.toInt(),
                outlineVariant = withAlpha(0xFFD8C2BF.toInt(), 180),
                primary = 0xFFB3261E.toInt(),
                onPrimary = Color.WHITE,
                primaryContainer = 0xFFFFDAD6.toInt(),
                onPrimaryContainer = 0xFF410002.toInt(),
                secondaryContainer = 0xFFFFDAD6.toInt(),
                onSecondaryContainer = 0xFF2C1513.toInt(),
                errorContainer = Color.parseColor("#FFDAD6"),
                onErrorContainer = Color.parseColor("#410002"),
                readyAccent = Color.parseColor("#006C47"),
                infoAccent = 0xFFB3261E.toInt(),
                warningAccent = Color.parseColor("#964900"),
                dangerAccent = Color.parseColor("#BA1A1A"),
                activeStartBg = Color.parseColor("#A8F5CD"),
                activeStartInk = Color.parseColor("#002112"),
                activeStopBg = Color.parseColor("#FFDAD6"),
                activeStopInk = Color.parseColor("#410002"),
                activeKontakBg = 0xFFFFDAD6.toInt(),
                activeKontakInk = 0xFF410002.toInt()
            )
            AccentTheme.BLUE -> FloatingMaterialPalette(
                isDark = false,
                surfaceContainer = withAlpha(0xFFEDEDF5.toInt(), 248),
                surfaceContainerHigh = 0xFFE7E7EF.toInt(),
                surfaceContainerHighest = 0xFFE2E2EB.toInt(),
                onSurface = 0xFF1A1B22.toInt(),
                onSurfaceVariant = 0xFF44474F.toInt(),
                outlineVariant = withAlpha(0xFFC4C6D0.toInt(), 180),
                primary = 0xFF1B5BB6.toInt(),
                onPrimary = Color.WHITE,
                primaryContainer = 0xFFD8E2FF.toInt(),
                onPrimaryContainer = 0xFF001A41.toInt(),
                secondaryContainer = 0xFFDBE2F9.toInt(),
                onSecondaryContainer = 0xFF131B2C.toInt(),
                errorContainer = Color.parseColor("#FFDAD6"),
                onErrorContainer = Color.parseColor("#410002"),
                readyAccent = Color.parseColor("#006C47"),
                infoAccent = 0xFF1B5BB6.toInt(),
                warningAccent = Color.parseColor("#964900"),
                dangerAccent = Color.parseColor("#BA1A1A"),
                activeStartBg = Color.parseColor("#A8F5CD"),
                activeStartInk = Color.parseColor("#002112"),
                activeStopBg = Color.parseColor("#FFDAD6"),
                activeStopInk = Color.parseColor("#410002"),
                activeKontakBg = 0xFFD8E2FF.toInt(),
                activeKontakInk = 0xFF001A41.toInt()
            )
            AccentTheme.GREEN -> FloatingMaterialPalette(
                isDark = false,
                surfaceContainer = withAlpha(0xFFEAEFE8.toInt(), 248),
                surfaceContainerHigh = 0xFFE5EAE3.toInt(),
                surfaceContainerHighest = 0xFFDFE4DD.toInt(),
                onSurface = 0xFF181D19.toInt(),
                onSurfaceVariant = 0xFF404942.toInt(),
                outlineVariant = withAlpha(0xFFC0C9C0.toInt(), 180),
                primary = 0xFF006D43.toInt(),
                onPrimary = Color.WHITE,
                primaryContainer = 0xFF96F8C0.toInt(),
                onPrimaryContainer = 0xFF002111.toInt(),
                secondaryContainer = 0xFFD0E8D5.toInt(),
                onSecondaryContainer = 0xFF0B1F14.toInt(),
                errorContainer = Color.parseColor("#FFDAD6"),
                onErrorContainer = Color.parseColor("#410002"),
                readyAccent = Color.parseColor("#006C47"),
                infoAccent = 0xFF006D43.toInt(),
                warningAccent = Color.parseColor("#964900"),
                dangerAccent = Color.parseColor("#BA1A1A"),
                activeStartBg = Color.parseColor("#A8F5CD"),
                activeStartInk = Color.parseColor("#002112"),
                activeStopBg = Color.parseColor("#FFDAD6"),
                activeStopInk = Color.parseColor("#410002"),
                activeKontakBg = 0xFF96F8C0.toInt(),
                activeKontakInk = 0xFF002111.toInt()
            )
            AccentTheme.CYAN -> FloatingMaterialPalette(
                isDark = false,
                surfaceContainer = withAlpha(0xFFEAEFF2.toInt(), 248),
                surfaceContainerHigh = 0xFFE4E9EC.toInt(),
                surfaceContainerHighest = 0xFFDFE3E6.toInt(),
                onSurface = 0xFF171C1F.toInt(),
                onSurfaceVariant = 0xFF40484C.toInt(),
                outlineVariant = withAlpha(0xFFBFC8CD.toInt(), 180),
                primary = 0xFF006684.toInt(),
                onPrimary = Color.WHITE,
                primaryContainer = 0xFFBBEBFF.toInt(),
                onPrimaryContainer = 0xFF001F2A.toInt(),
                secondaryContainer = 0xFFCFE6F0.toInt(),
                onSecondaryContainer = 0xFF071E26.toInt(),
                errorContainer = Color.parseColor("#FFDAD6"),
                onErrorContainer = Color.parseColor("#410002"),
                readyAccent = Color.parseColor("#006C47"),
                infoAccent = 0xFF006684.toInt(),
                warningAccent = Color.parseColor("#964900"),
                dangerAccent = Color.parseColor("#BA1A1A"),
                activeStartBg = Color.parseColor("#A8F5CD"),
                activeStartInk = Color.parseColor("#002112"),
                activeStopBg = Color.parseColor("#FFDAD6"),
                activeStopInk = Color.parseColor("#410002"),
                activeKontakBg = 0xFFBBEBFF.toInt(),
                activeKontakInk = 0xFF001F2A.toInt()
            )
        }
    }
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
