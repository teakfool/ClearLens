package com.clearlens.app

import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PrescriptionCalculatorTest {

    @Test
    fun higherPositiveDiopterProducesHigherMagnificationAndSharpening() {
        val mild = PrescriptionCalculator.calibrate(EyeglassPrescription(sphereDiopters = 1.00f))
        val strong = PrescriptionCalculator.calibrate(EyeglassPrescription(sphereDiopters = 3.00f))

        assertTrue("Stronger +D should increase magnification", strong.magnification > mild.magnification)
        assertTrue("Stronger +D should increase sharpening", strong.edgeSharpening > mild.edgeSharpening)
        assertTrue("Stronger +D should tighten pinhole band", strong.recommendedApertureHeightFraction < mild.recommendedApertureHeightFraction)
    }

    @Test
    fun readingAddCombinesWithSpherePower() {
        val combined = PrescriptionCalculator.calibrate(
            EyeglassPrescription(sphereDiopters = 0.50f, readingAddDiopters = 2.00f)
        )
        val equivalent = PrescriptionCalculator.calibrate(
            EyeglassPrescription(sphereDiopters = 2.50f, readingAddDiopters = 0.00f)
        )

        assertEquals(equivalent.magnification, combined.magnification, 0.001f)
        assertEquals(equivalent.edgeSharpening, combined.edgeSharpening, 0.001f)
    }

    @Test
    fun astigmatismCylinderActivatesDirectionalSharpening() {
        val noCyl = PrescriptionCalculator.calibrate(EyeglassPrescription(sphereDiopters = 1.50f, cylinderDiopters = 0.0f))
        val withCyl = PrescriptionCalculator.calibrate(
            EyeglassPrescription(sphereDiopters = 1.50f, cylinderDiopters = -1.75f, axisDegrees = 135)
        )

        assertEquals(0f, noCyl.directionalSharpeningWeight, 0.001f)
        assertTrue(withCyl.directionalSharpeningWeight > 0.5f)
        assertEquals(135, withCyl.directionalAxisDegrees)
    }

    @Test
    fun stepSphereRespectsDiopterBounds() {
        var settings = LensSettings(prescription = EyeglassPrescription(sphereDiopters = 3.75f))
        settings = PrescriptionCalculator.stepSphere(settings, 0.50f)
        assertEquals(4.00f, settings.prescription.sphereDiopters, 0.001f)

        var low = LensSettings(prescription = EyeglassPrescription(sphereDiopters = -5.75f))
        low = PrescriptionCalculator.stepSphere(low, -0.50f)
        assertEquals(-6.00f, low.prescription.sphereDiopters, 0.001f)
    }
}
