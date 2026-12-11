package com.clearlens.app.engine

import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensSettings
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Optical calibration parameters derived from an eyeglass prescription.
 */
data class CalibratedOpticalParams(
    val magnification: Float,
    val edgeSharpening: Float,
    val contrastBoost: Float,
    val directionalSharpeningWeight: Float,
    val directionalAxisDegrees: Int,
    val recommendedApertureHeightFraction: Float,
    val recommendedGlareDimming: Float
)

/**
 * Translates clinical eyeglass prescription metrics (Sphere, Reading ADD, Cylinder, Axis,
 * and working reading distance) into software visual-aid compensation parameters.
 *
 * Optical rationale:
 * - Positive near power (+D, presbyopia/hyperopia) maps smoothly to angular magnification
 *   scaled by holding distance (standard 25–40 cm reference) plus micro-contrast sharpening.
 * - Negative spherical power (-D, myopia) emphasizes high-contrast edge deconvolution and
 *   anti-glare pupil constriction (pinhole reading band) with gentler magnification.
 * - Astigmatism cylinder (CYL) introduces anisotropic directional sharpening aligned
 *   perpendicular to the blurred meridian ([axisDegrees]).
 */
object PrescriptionCalculator {

    private const val REFERENCE_DISTANCE_CM = 33f

    fun calibrate(rx: EyeglassPrescription): CalibratedOpticalParams {
        val effectiveNear = rx.effectiveReadingPower
        val absPower = abs(effectiveNear)
        val absCyl = abs(rx.cylinderDiopters)

        // Shorter reading distances increase accommodative demand for presbyopic users.
        val distanceFactor = (REFERENCE_DISTANCE_CM / rx.readingDistanceCm.coerceIn(20, 50)).coerceIn(0.75f, 1.45f)

        // Magnification: +1.00D -> ~1.35x, +2.00D -> ~1.75x, +3.00D -> ~2.20x, +4.00D -> ~2.75x
        val rawMag = if (effectiveNear >= 0f) {
            1.0f + (effectiveNear * 0.36f * distanceFactor) + (absCyl * 0.08f)
        } else {
            // Mild magnification helps myopic users when holding phone slightly further away
            1.0f + (absPower * 0.14f) + (absCyl * 0.08f)
        }
        val magnification = quantize(rawMag.coerceIn(1.0f, 4.0f), 0.05f)

        // Edge sharpening counteracts blur spread; scales with refractive error magnitude.
        val rawSharpen = (0.14f + absPower * 0.19f + absCyl * 0.15f).coerceIn(0.10f, 0.95f)
        val edgeSharpening = quantize(rawSharpen, 0.02f)

        // Contrast boost improves figure-ground separation for blurred letterforms.
        val rawContrast = (0.12f + absPower * 0.11f + absCyl * 0.10f).coerceIn(0.08f, 0.85f)
        val contrastBoost = quantize(rawContrast, 0.02f)

        // Directional astigmatism sharpening weight (0.0 when no cylinder, up to 1.0 at -3.00D+)
        val directionalWeight = (absCyl / 2.5f).coerceIn(0f, 1f)

        // Higher prescription benefits from a slightly tighter pinhole reading band to cut glare.
        val apertureHeight = (0.34f - (absPower * 0.032f)).coerceIn(0.16f, 0.38f)

        // Moderate glare dimming helps constrict the pupil, increasing natural depth of field.
        val glareDim = (0.08f + absPower * 0.04f + absCyl * 0.03f).coerceIn(0.05f, 0.35f)

        return CalibratedOpticalParams(
            magnification = magnification,
            edgeSharpening = edgeSharpening,
            contrastBoost = contrastBoost,
            directionalSharpeningWeight = directionalWeight,
            directionalAxisDegrees = normalizeAxis(rx.axisDegrees),
            recommendedApertureHeightFraction = quantize(apertureHeight, 0.02f),
            recommendedGlareDimming = quantize(glareDim, 0.02f)
        )
    }

    /**
     * Applies calibrated parameters onto an existing [LensSettings] instance while preserving
     * the user's selected mode, color filter preset, and widget preferences.
     */
    fun applyCalibration(settings: LensSettings): LensSettings {
        val params = calibrate(settings.prescription)
        return settings.copy(
            magnification = params.magnification,
            edgeSharpening = params.edgeSharpening,
            contrastBoost = params.contrastBoost,
            apertureHeightFraction = params.recommendedApertureHeightFraction,
            glareDimming = params.recommendedGlareDimming
        )
    }

    /**
     * Steps the effective spherical reading strength by [deltaDiopters] (typically ±0.25D)
     * and optionally recalculates optical compensation parameters.
     */
    fun stepSphere(settings: LensSettings, deltaDiopters: Float): LensSettings {
        val nextSphere = quantize((settings.prescription.sphereDiopters + deltaDiopters).coerceIn(-6.0f, 4.0f), 0.25f)
        val updated = settings.copy(
            prescription = settings.prescription.copy(sphereDiopters = nextSphere),
            activePresetId = null
        )
        return if (updated.autoCalibrateFromRx) applyCalibration(updated) else updated
    }

    fun normalizeAxis(degrees: Int): Int {
        val mod = degrees % 180
        return if (mod < 0) mod + 180 else mod
    }

    private fun quantize(value: Float, step: Float): Float {
        return (value / step).roundToInt() * step
    }
}
