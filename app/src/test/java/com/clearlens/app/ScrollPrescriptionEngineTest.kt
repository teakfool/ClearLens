package com.clearlens.app

import com.clearlens.app.engine.ScrollPrescriptionEngine
import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.ScrollRxMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ScrollPrescriptionEngineTest {

    @Test
    fun appScrollLiveModeShiftsDiopterWithinComfortSpan() {
        val engine = ScrollPrescriptionEngine()
        var settings = LensSettings(
            prescription = EyeglassPrescription(sphereDiopters = 2.00f),
            baseSphereDiopters = 2.00f,
            scrollRxMode = ScrollRxMode.APP_SCROLL_LIVE,
            scrollSensitivity = 0.75f,
            scrollDiopterSpan = 1.00f
        )

        val res = engine.onAppScrolled(settings, deltaY = 300f)
        assertNotNull("Sufficient app scroll should update prescription", res.updatedSettings)
        settings = res.updatedSettings!!
        assertTrue("Sphere should increase from 2.00D", settings.prescription.sphereDiopters > 2.00f)
        assertTrue("Sphere should remain clamped at base + span (3.00D)", settings.prescription.sphereDiopters <= 3.00f)
        assertEquals("Base sphere should stay anchored during app scroll", 2.00f, settings.baseSphereDiopters, 0.001f)
    }

    @Test
    fun scrollClarityBoostDoesNotMutateBaseSphere() {
        val engine = ScrollPrescriptionEngine()
        val settings = LensSettings(
            prescription = EyeglassPrescription(sphereDiopters = 1.75f),
            scrollRxMode = ScrollRxMode.SCROLL_CLARITY_BOOST
        )

        val res = engine.onAppScrolled(settings, deltaY = 180f)
        assertNull("Clarity boost mode should not overwrite sphere", res.updatedSettings)
        assertTrue("Clarity boost should emit positive dynamic boost", res.dynamicBoost > 0.1f)
    }

    @Test
    fun directCapsuleDialSwipingUpIncreasesDiopterAndUpdatesBase() {
        val engine = ScrollPrescriptionEngine()
        val initial = LensSettings(
            prescription = EyeglassPrescription(sphereDiopters = 1.50f),
            baseSphereDiopters = 1.50f
        )

        // Swiping UP is negative deltaY -> increases +0.25D
        val up = engine.onDirectDialDrag(initial, deltaY = -80f, pxPerQuarterDiopter = 36f)
        assertNotNull(up.updatedSettings)
        assertEquals(2.00f, up.updatedSettings!!.prescription.sphereDiopters, 0.001f)
        assertEquals(2.00f, up.updatedSettings!!.baseSphereDiopters, 0.001f)
    }
}
