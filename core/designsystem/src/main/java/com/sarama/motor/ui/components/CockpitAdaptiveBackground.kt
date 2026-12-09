package com.sarama.motor.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import com.sarama.motor.data.rememberMotorPhotoBitmap
import java.io.File

/**
 * Plain Material 3 surface background with optional custom user photo scrim.
 */
@Composable
fun CockpitAdaptiveBackground(
    @Suppress("UNUSED_PARAMETER") darkTheme: Boolean,
    customBackgroundPath: String = "",
    backgroundDimLevel: Float = 0.45f,
    modifier: Modifier = Modifier
) {
    val surfaceCanvas = MaterialTheme.colorScheme.background
    val customExists = remember(customBackgroundPath) {
        customBackgroundPath.isNotBlank() && File(customBackgroundPath).exists()
    }
    val customBitmap by rememberMotorPhotoBitmap(
        photoPath = customBackgroundPath,
        maxDimension = 1280,
        enabled = customExists
    )
    val hasCustomBg = customExists && customBitmap != null
    val dimFraction = backgroundDimLevel.coerceIn(0.15f, 0.85f)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(surfaceCanvas)
    ) {
        if (hasCustomBg && customBitmap != null) {
            Image(
                bitmap = customBitmap!!,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(surfaceCanvas.copy(alpha = dimFraction))
            )
        }
    }
}
