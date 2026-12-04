package com.sarama.motor

import com.sarama.motor.network.LowLightFillController
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class LowLightFillControllerTest {

    @Test
    fun enablesAfterConsecutiveDarkFramesAndHoldsWithHysteresis() {
        val controller = LowLightFillController(
            darkThresholdLuma = 58f,
            brightReleaseLuma = 125f,
            darkFramesToEnable = 2,
            brightFramesToDisable = 4
        )

        // Single dark frame does not trigger immediately
        assertFalse(controller.observe(frameMeanLuma = 40f, isFaceTooDark = false))
        // Second consecutive dark frame enables auto fill-light
        assertTrue(controller.observe(frameMeanLuma = 42f, isFaceTooDark = false))

        // Mid-bright frames (from screen glow itself) keep fill-light active without flickering
        assertTrue(controller.observe(frameMeanLuma = 90f, isFaceTooDark = false))
        assertTrue(controller.observe(frameMeanLuma = 110f, isFaceTooDark = false))

        // Sustained genuinely bright frames disable fill-light cleanly
        assertTrue(controller.observe(frameMeanLuma = 140f, isFaceTooDark = false))
        assertTrue(controller.observe(frameMeanLuma = 145f, isFaceTooDark = false))
        assertTrue(controller.observe(frameMeanLuma = 150f, isFaceTooDark = false))
        assertFalse(controller.observe(frameMeanLuma = 155f, isFaceTooDark = false))
    }

    @Test
    fun enablesWhenFaceStatusIsTooDarkEvenIfSceneLumaIsModerate() {
        val controller = LowLightFillController(darkFramesToEnable = 2)
        assertFalse(controller.observe(frameMeanLuma = 80f, isFaceTooDark = true))
        assertTrue(controller.observe(frameMeanLuma = 80f, isFaceTooDark = true))
    }
}
