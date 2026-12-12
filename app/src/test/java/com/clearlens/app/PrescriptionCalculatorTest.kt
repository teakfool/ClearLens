package com.clearlens.app

import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrescriptionCalculatorTest {

    @Test
    fun higherPositiveDiopterProducesLargerSystemFontAndOpticalZoom() {
        val mild = PrescriptionCalculator.calibrate(EyeglassPrescription(sphereDiopters = 1.00f))
        val strong = PrescriptionCalculator.calibrate(EyeglassPrescription(sphereDiopters = 3.25f))

        assertTrue("Stronger +D should increase system font scale", strong.systemFontScale > mild.systemFontScale)
        assertTrue("Stronger +D should increase hardware optical zoom", strong.hardwareOpticalZoomScale > mild.hardwareOpticalZoomScale)
        assertTrue("System font scale should stay within Android 1.0..2.0 bounds", strong.systemFontScale in 1.0f..2.0f)
        assertTrue("Hardware zoom should stay within 1.0..3.0 bounds", strong.hardwareOpticalZoomScale in 1.0f..3.0f)
    }

    @Test
    fun readingAddCombinesWithSpherePower() {
        val combined = PrescriptionCalculator.calibrate(
            EyeglassPrescription(sphereDiopters = 0.50f, readingAddDiopters = 2.00f)
        )
        val equivalent = PrescriptionCalculator.calibrate(
            EyeglassPrescription(sphereDiopters = 2.50f, readingAddDiopters = 0.00f)
        )

        assertEquals(equivalent.systemFontScale, combined.systemFontScale, 0.001f)
        assertEquals(equivalent.hardwareOpticalZoomScale, combined.hardwareOpticalZoomScale, 0.001f)
    }

    @Test
    fun disablingColorFilterProducesZeroTintAndVignette() {
        val state = PrescriptionCalculator.computeRenderState(
            LensSettings(colorFilterEnabled = false, tintIntensity = 0.50f, glareDimming = 0.40f)
        )

        assertEquals(0f, state.tintAlpha, 0.0001f)
        assertEquals(0f, state.glareAlpha, 0.0001f)
        assertEquals(0f, state.vignetteAlpha, 0.0001f)
    }

    @Test
    fun stepSphereRespectsDiopterBounds() {
        var high = LensSettings(prescription = EyeglassPrescription(sphereDiopters = 4.25f))
        high = PrescriptionCalculator.stepSphere(high, 0.75f)
        assertEquals(4.50f, high.prescription.sphereDiopters, 0.001f)

        var low = LensSettings(prescription = EyeglassPrescription(sphereDiopters = -5.75f))
        low = PrescriptionCalculator.stepSphere(low, -0.50f)
        assertEquals(-6.00f, low.prescription.sphereDiopters, 0.001f)
    }
}
