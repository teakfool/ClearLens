package com.clearlens.app.engine

import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensSettings
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Calibrated cross-app optical & font-scaling parameters derived from an eyeglass prescription.
 */
data class CalibratedOpticalParams(
    val systemFontScale: Float,
    val hardwareOpticalZoomScale: Float,
    val clarityContrast: Float,
    val tintIntensity: Float,
    val glareDimming: Float,
    val peripheralVignette: Float,
    val directionalAstigmatismWeight: Float,
    val directionalAxisDegrees: Int
)

/**
 * Ready-to-render full-screen filter layer values calculated from the active [LensSettings]
 * and optional transient scroll-boost factor.
 */
data class FullScreenOpticalRenderState(
    val tintRed: Int,
    val tintGreen: Int,
    val tintBlue: Int,
    val tintAlpha: Float,
    val glareAlpha: Float,
    val vignetteAlpha: Float,
    val vignetteInnerRadiusFraction: Float,
    val astigmatismSweepAlpha: Float,
    val axisDegrees: Int,
    val diopterVisualRatio: Float
)

/**
 * Maps clinical eyeglass prescription values (Sphere, Reading ADD, Cylinder, Axis,
 * and phone holding distance) directly to:
 * 1. Real Android system font scale (`1.00x` to `2.00x`) across browsers and all apps.
 * 2. Native Android GPU full-screen magnification (`1.00x` to `3.00x`).
 * 3. Optional subtle full-screen optical glare & clarity filter layers.
 */
object PrescriptionCalculator {

    private const val REFERENCE_DISTANCE_CM = 33f

    fun calibrate(rx: EyeglassPrescription): CalibratedOpticalParams {
        val effectiveNear = rx.effectiveReadingPower
        val absPower = abs(effectiveNear)
        val absCyl = abs(rx.cylinderDiopters)
        val distanceFactor = (REFERENCE_DISTANCE_CM / rx.readingDistanceCm.coerceIn(20, 50)).coerceIn(0.78f, 1.38f)

        // Real system-wide font scaling:
        // +0.50D -> 1.15x, +1.25D -> 1.30x, +2.00D -> 1.45x, +3.00D -> 1.70x, +4.00D -> 1.95x
        val rawFontScale = if (effectiveNear > 0f) {
            1.0f + (effectiveNear * 0.23f * distanceFactor) + (absCyl * 0.05f)
        } else {
            // Mild legibility boost for astigmatism / myopia without over-enlarging
            1.0f + (absPower * 0.06f) + (absCyl * 0.06f)
        }
        val fontScale = quantize(rawFontScale.coerceIn(1.00f, 2.00f), 0.05f)

        // Real hardware-accelerated full-screen GPU optical zoom:
        // +1.00D -> 1.20x, +2.00D -> 1.40x, +3.00D -> 1.70x, +4.00D -> 2.15x
        val rawZoom = if (effectiveNear > 0f) {
            1.0f + (effectiveNear * 0.22f * distanceFactor) + (absCyl * 0.05f)
        } else {
            1.0f + (absPower * 0.08f) + (absCyl * 0.04f)
        }
        val opticalZoom = quantize(rawZoom.coerceIn(1.00f, 3.00f), 0.05f)

        val clarity = (0.20f + absPower * 0.14f + absCyl * 0.10f).coerceIn(0.10f, 0.90f)
        val tint = (0.04f + absPower * 0.025f).coerceIn(0.02f, 0.35f)
        val glare = (0.04f + absPower * 0.028f + absCyl * 0.03f).coerceIn(0.03f, 0.32f)
        val vignette = (0.08f + absPower * 0.038f + absCyl * 0.03f).coerceIn(0.05f, 0.42f)
        val dirWeight = (absCyl / 2.5f).coerceIn(0f, 1f)

        return CalibratedOpticalParams(
            systemFontScale = fontScale,
            hardwareOpticalZoomScale = opticalZoom,
            clarityContrast = quantize(clarity, 0.02f),
            tintIntensity = quantize(tint, 0.02f),
            glareDimming = quantize(glare, 0.02f),
            peripheralVignette = quantize(vignette, 0.02f),
            directionalAstigmatismWeight = dirWeight,
            directionalAxisDegrees = normalizeAxis(rx.axisDegrees)
        )
    }

    fun applyCalibration(settings: LensSettings): LensSettings {
        val params = calibrate(settings.prescription)
        return settings.copy(
            systemFontScale = params.systemFontScale,
            hardwareOpticalZoomScale = params.hardwareOpticalZoomScale,
            clarityContrast = params.clarityContrast,
            glareDimming = params.glareDimming,
            peripheralVignette = params.peripheralVignette
        )
    }

    fun stepSphere(
        settings: LensSettings,
        deltaDiopters: Float,
        updateBase: Boolean = true
    ): LensSettings {
        val nextSphere = quantize((settings.prescription.sphereDiopters + deltaDiopters).coerceIn(-6.0f, 4.5f), 0.25f)
        val updated = settings.copy(
            prescription = settings.prescription.copy(sphereDiopters = nextSphere),
            baseSphereDiopters = if (updateBase) nextSphere else settings.baseSphereDiopters,
            activePresetId = null
        )
        return if (updated.autoCalibrateFromRx) applyCalibration(updated) else updated
    }

    fun setSphere(
        settings: LensSettings,
        sphereDiopters: Float,
        updateBase: Boolean = true
    ): LensSettings {
        val snapped = quantize(sphereDiopters.coerceIn(-6.0f, 4.5f), 0.25f)
        val updated = settings.copy(
            prescription = settings.prescription.copy(sphereDiopters = snapped),
            baseSphereDiopters = if (updateBase) snapped else settings.baseSphereDiopters,
            activePresetId = null
        )
        return if (updated.autoCalibrateFromRx) applyCalibration(updated) else updated
    }

    fun computeRenderState(
        settings: LensSettings,
        transientScrollBoost: Float = 0f
    ): FullScreenOpticalRenderState {
        if (!settings.colorFilterEnabled) {
            return FullScreenOpticalRenderState(
                tintRed = 255,
                tintGreen = 255,
                tintBlue = 255,
                tintAlpha = 0f,
                glareAlpha = 0f,
                vignetteAlpha = 0f,
                vignetteInnerRadiusFraction = 0.80f,
                astigmatismSweepAlpha = 0f,
                axisDegrees = normalizeAxis(settings.prescription.axisDegrees),
                diopterVisualRatio = ((settings.prescription.effectiveReadingPower + 6.0f) / 10.5f).coerceIn(0f, 1f)
            )
        }

        val power = settings.prescription.effectiveReadingPower
        val absPower = abs(power)
        val normalizedPower = (absPower / 4.5f).coerceIn(0f, 1f)
        val boost = transientScrollBoost.coerceIn(0f, 1f)

        val profile = settings.filterProfile
        val tintAlpha = (settings.tintIntensity * 0.50f + boost * 0.04f).coerceIn(0f, 0.52f)
        val glareAlpha = (settings.glareDimming * 0.58f + boost * 0.05f).coerceIn(0f, 0.48f)
        val vignetteAlpha = (settings.peripheralVignette * 0.55f + boost * 0.08f).coerceIn(0f, 0.55f)
        val innerRadius = (0.78f - normalizedPower * 0.14f - boost * 0.04f).coerceIn(0.50f, 0.82f)

        val cylMag = (abs(settings.prescription.cylinderDiopters) / 4.0f).coerceIn(0f, 1f)
        val astigAlpha = if (cylMag > 0.01f && settings.astigmatismAxisGuide) {
            (cylMag * 0.14f).coerceIn(0f, 0.18f)
        } else {
            0f
        }

        return FullScreenOpticalRenderState(
            tintRed = profile.tintRed,
            tintGreen = profile.tintGreen,
            tintBlue = profile.tintBlue,
            tintAlpha = tintAlpha,
            glareAlpha = glareAlpha,
            vignetteAlpha = vignetteAlpha,
            vignetteInnerRadiusFraction = innerRadius,
            astigmatismSweepAlpha = astigAlpha,
            axisDegrees = normalizeAxis(settings.prescription.axisDegrees),
            diopterVisualRatio = ((power + 6.0f) / 10.5f).coerceIn(0f, 1f)
        )
    }

    fun normalizeAxis(degrees: Int): Int {
        val mod = degrees % 180
        return if (mod < 0) mod + 180 else mod
    }

    private fun quantize(value: Float, step: Float): Float {
        return (value / step).roundToInt() * step
    }
}
