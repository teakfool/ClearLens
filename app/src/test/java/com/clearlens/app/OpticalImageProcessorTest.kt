package com.clearlens.app

import com.clearlens.app.engine.OpticalImageProcessor
import com.clearlens.app.model.ColorFilterPreset
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class OpticalImageProcessorTest {

    private fun argb(r: Int, g: Int, b: Int): Int {
        return (0xFF shl 24) or ((r and 0xFF) shl 16) or ((g and 0xFF) shl 8) or (b and 0xFF)
    }

    @Test
    fun edgeSharpeningAmplifiesCenterEdgeContrast() {
        // 3x3 image with a slightly brighter center pixel surrounded by darker gray
        val width = 3
        val height = 3
        val src = IntArray(width * height) { argb(100, 100, 100) }
        src[4] = argb(140, 140, 140)
        val dst = IntArray(width * height)

        OpticalImageProcessor.processPixels(
            src = src,
            dst = dst,
            width = width,
            height = height,
            config = OpticalImageProcessor.ProcessingConfig(
                edgeSharpening = 0.8f,
                contrastBoost = 0.0f,
                tintIntensity = 0.0f,
                glareDimming = 0.0f
            )
        )

        val sharpenedCenterR = (dst[4] ushr 16) and 0xFF
        assertTrue("Sharpening should boost center pixel above 140 (was $sharpenedCenterR)", sharpenedCenterR > 160)
    }

    @Test
    fun glareDimmingReducesLuminanceSafely() {
        val src = intArrayOf(argb(200, 200, 200))
        val dst = IntArray(1)

        OpticalImageProcessor.processPixels(
            src = src,
            dst = dst,
            width = 1,
            height = 1,
            config = OpticalImageProcessor.ProcessingConfig(
                edgeSharpening = 0.0f,
                contrastBoost = 0.0f,
                tintIntensity = 0.0f,
                glareDimming = 0.5f
            )
        )

        val outR = (dst[0] ushr 16) and 0xFF
        assertTrue("Glare dimming should darken pixel below 200 (was $outR)", outR in 120..165)
    }

    @Test
    fun warmAmberTintShiftsBlueChannelLowerThanRed() {
        val src = intArrayOf(argb(180, 180, 180))
        val dst = IntArray(1)

        OpticalImageProcessor.processPixels(
            src = src,
            dst = dst,
            width = 1,
            height = 1,
            config = OpticalImageProcessor.ProcessingConfig(
                edgeSharpening = 0.0f,
                contrastBoost = 0.0f,
                colorPreset = ColorFilterPreset.AMBER_GUARD,
                tintIntensity = 0.6f,
                glareDimming = 0.0f
            )
        )

        val outR = (dst[0] ushr 16) and 0xFF
        val outB = dst[0] and 0xFF
        assertTrue("Amber filter should produce warmer red ($outR) > blue ($outB)", outR > outB + 30)
        assertEquals(0xFF, (dst[0] ushr 24) and 0xFF)
    }
}
