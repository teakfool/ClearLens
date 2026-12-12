package com.clearlens.app.engine

import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensSettings
import kotlin.math.abs
import kotlin.math.roundToInt

/**
 * Calibrated optical parameters derived from an eyeglass prescription.
 */
data class CalibratedOpticalParams(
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
 * and working reading distance) to continuous full-screen optical filter parameters.
 */
object PrescriptionCalculator {

    private const val REFERENCE_DISTANCE_CM = 33f

    fun calibrate(rx: EyeglassPrescription): CalibratedOpticalParams {
        val effectiveNear = rx.effectiveReadingPower
        val absPower = abs(effectiveNear)
        val absCyl = abs(rx.cylinderDiopters)
        val distanceFactor = (REFERENCE_DISTANCE_CM / rx.readingDistanceCm.coerceIn(20, 50)).coerceIn(0.75f, 1.45f)

        val clarity = (0.18f + absPower * 0.16f * distanceFactor + absCyl * 0.12f).coerceIn(0.10f, 0.95f)
        val tint = if (effectiveNear >= 0f) {
            (0.12f + effectiveNear * 0.085f * distanceFactor).coerceIn(0.08f, 0.62f)
        } else {
            (0.10f + absPower * 0.05f).coerceIn(0.08f, 0.42f)
        }
        val glare = (0.08f + absPower * 0.048f + absCyl * 0.04f).coerceIn(0.06f, 0.45f)
        val vignette = (0.14f + absPower * 0.075f + absCyl * 0.05f).coerceIn(0.10f, 0.65f)
        val dirWeight = (absCyl / 2.5f).coerceIn(0f, 1f)

        return CalibratedOpticalParams(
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
            clarityContrast = params.clarityContrast,
            tintIntensity = params.tintIntensity,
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

    /**
     * Computes full-screen optical rendering channels so every 0.25D prescription change
     * produces a smooth, optically coherent change across the entire display.
     */
    fun computeRenderState(
        settings: LensSettings,
        transientScrollBoost: Float = 0f
    ): FullScreenOpticalRenderState {
        val power = settings.prescription.effectiveReadingPower
        val absPower = abs(power)
        val normalizedPower = (absPower / 4.5f).coerceIn(0f, 1f)
        val boost = transientScrollBoost.coerceIn(0f, 1f)

        // Blend base profile color slightly warmer for positive (+D) reading power,
        // and slightly crisper/cooler for negative (-D) myopic compensation.
        val profile = settings.filterProfile
        val warmBias = if (power > 0f) (power / 4.5f).coerceIn(0f, 1f) * 0.28f else 0f
        val coolBias = if (power < 0f) (abs(power) / 6.0f).coerceIn(0f, 1f) * 0.26f else 0f

        val r = (profile.tintRed * (1f - coolBias) + 255f * warmBias + 185f * coolBias)
            .roundToInt().coerceIn(0, 255)
        val g = (profile.tintGreen * (1f - warmBias * 0.2f) + 225f * coolBias * 0.25f)
            .roundToInt().coerceIn(0, 255)
        val b = (profile.tintBlue * (1f - warmBias * 0.65f) + 255f * coolBias * 0.35f)
            .roundToInt().coerceIn(0, 255)

        val tintAlpha = (
            settings.tintIntensity * 0.56f +
                normalizedPower * 0.08f +
                settings.clarityContrast * 0.05f +
                boost * 0.05f
            ).coerceIn(0f, 0.58f)

        val glareAlpha = (
            settings.glareDimming * 0.68f +
                boost * 0.06f
            ).coerceIn(0f, 0.56f)

        // Peripheral glare-reduction vignette tightens gently at higher prescription strengths
        val vignetteAlpha = (
            settings.peripheralVignette * 0.64f +
                normalizedPower * 0.12f +
                boost * 0.10f
            ).coerceIn(0f, 0.68f)

        val innerRadius = (0.76f - normalizedPower * 0.16f - boost * 0.05f).coerceIn(0.46f, 0.80f)

        val cylMag = (abs(settings.prescription.cylinderDiopters) / 4.0f).coerceIn(0f, 1f)
        val astigAlpha = if (cylMag > 0.01f) {
            (cylMag * 0.16f + if (settings.astigmatismAxisGuide) 0.06f else 0f).coerceIn(0f, 0.24f)
        } else {
            0f
        }

        return FullScreenOpticalRenderState(
            tintRed = r,
            tintGreen = g,
            tintBlue = b,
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
