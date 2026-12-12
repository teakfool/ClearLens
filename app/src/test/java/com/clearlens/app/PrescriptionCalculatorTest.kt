package com.clearlens.app

import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrescriptionCalculatorTest {

    @Test
    fun higherPositiveDiopterProducesStrongerFullScreenClarityAndVignette() {
        val mild = PrescriptionCalculator.calibrate(EyeglassPrescription(sphereDiopters = 1.00f))
        val strong = PrescriptionCalculator.calibrate(EyeglassPrescription(sphereDiopters = 3.25f))

        assertTrue("Stronger +D should increase clarity", strong.clarityContrast > mild.clarityContrast)
        assertTrue("Stronger +D should increase tint", strong.tintIntensity > mild.tintIntensity)
        assertTrue("Stronger +D should increase peripheral glare vignette", strong.peripheralVignette > mild.peripheralVignette)
    }

    @Test
    fun readingAddCombinesWithSpherePower() {
        val combined = PrescriptionCalculator.calibrate(
            EyeglassPrescription(sphereDiopters = 0.50f, readingAddDiopters = 2.00f)
        )
        val equivalent = PrescriptionCalculator.calibrate(
            EyeglassPrescription(sphereDiopters = 2.50f, readingAddDiopters = 0.00f)
        )

        assertEquals(equivalent.clarityContrast, combined.clarityContrast, 0.001f)
        assertEquals(equivalent.peripheralVignette, combined.peripheralVignette, 0.001f)
    }

    @Test
    fun computeRenderStateRespondsToDiopterAndScrollBoost() {
        val low = PrescriptionCalculator.computeRenderState(
            LensSettings(prescription = EyeglassPrescription(sphereDiopters = 0.50f))
        )
        val high = PrescriptionCalculator.computeRenderState(
            LensSettings(prescription = EyeglassPrescription(sphereDiopters = 3.50f)),
            transientScrollBoost = 0.6f
        )

        assertTrue("Higher diopter + scroll boost should increase vignette alpha", high.vignetteAlpha > low.vignetteAlpha)
        assertTrue("Higher diopter should tighten inner focus radius", high.vignetteInnerRadiusFraction < low.vignetteInnerRadiusFraction)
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
