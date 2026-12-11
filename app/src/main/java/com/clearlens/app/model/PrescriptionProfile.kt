package com.clearlens.app.model

import kotlin.math.abs

/**
 * Overlay presentation mode controlling how ClearLens augments the user's screen.
 */
enum class LensMode(
    val displayName: String,
    val shortName: String,
    val description: String,
    val requiresScreenCapture: Boolean
) {
    MAGNIFIER_LOUPE(
        displayName = "Live Magnifier Lens",
        shortName = "Magnifier",
        description = "Real-time optical reading lens with diopter zoom, edge sharpening, and astigmatism axis clarity.",
        requiresScreenCapture = true
    ),
    READING_APERTURE(
        displayName = "Pinhole Reading Band",
        shortName = "Aperture",
        description = "Focus reading strip that masks peripheral glare to emulate the pinhole depth-of-field effect (100% touch-through).",
        requiresScreenCapture = false
    ),
    FULL_FILTER(
        displayName = "Full-Screen Clarity Filter",
        shortName = "Filter",
        description = "Touch-through color temperature, anti-glare, and blue-light optical comfort filter across the entire display.",
        requiresScreenCapture = false
    )
}

/**
 * Optical color tint presets tailored for glare reduction, high-contrast reading, and night comfort.
 */
enum class ColorFilterPreset(
    val displayName: String,
    val tintRed: Int,
    val tintGreen: Int,
    val tintBlue: Int,
    val defaultIntensity: Float
) {
    CLEAR_OPTIC("Crystal Clear", 230, 245, 255, 0.04f),
    WARM_PAPER("Warm Paper", 255, 214, 148, 0.24f),
    AMBER_GUARD("Amber Blue-Block", 255, 168, 56, 0.32f),
    HIGH_CONTRAST("Crisp High-Contrast", 255, 244, 194, 0.16f),
    NIGHT_SOFT("Night Soft", 255, 138, 61, 0.44f),
    COOL_CRISP("Cool Daylight", 180, 228, 255, 0.14f)
}

/**
 * Represents a user's eyeglass prescription parameters.
 *
 * - [sphereDiopters]: Spherical power (SPH) in diopters (+0.25 to +4.00 for reading/hyperopia,
 *   -0.25 to -6.00 for myopia).
 * - [readingAddDiopters]: Additional near-vision reading power (ADD, 0.00 to +3.50).
 * - [cylinderDiopters]: Astigmatism cylinder correction (CYL, -4.00 to 0.00).
 * - [axisDegrees]: Astigmatism axis orientation (0 to 180 degrees).
 * - [readingDistanceCm]: Typical phone holding distance in centimeters (20 to 50 cm).
 */
data class EyeglassPrescription(
    val sphereDiopters: Float = 1.75f,
    val readingAddDiopters: Float = 0.00f,
    val cylinderDiopters: Float = 0.00f,
    val axisDegrees: Int = 90,
    val readingDistanceCm: Int = 33
) {
    /**
     * Effective near-reading diopter strength combining Sphere and Reading ADD.
     */
    val effectiveReadingPower: Float
        get() = sphereDiopters + readingAddDiopters

    /**
     * Absolute refractive correction magnitude used for visual clarity calibration.
     */
    val totalCorrectionMagnitude: Float
        get() = abs(effectiveReadingPower) + abs(cylinderDiopters) * 0.5f

    fun formattedDiopterBadge(): String {
        val power = effectiveReadingPower
        val sign = if (power >= 0f) "+" else ""
        return "$sign${"%.2f".format(power)}D"
    }

    fun formattedShortBadge(): String {
        val power = effectiveReadingPower
        val sign = if (power >= 0f) "+" else ""
        return "$sign${"%.1f".format(power)}D"
    }
}

/**
 * Complete persisted and live-synchronized ClearLens overlay configuration.
 */
data class LensSettings(
    val prescription: EyeglassPrescription = EyeglassPrescription(),
    val autoCalibrateFromRx: Boolean = true,
    val lensMode: LensMode = LensMode.READING_APERTURE,
    val magnification: Float = 1.65f,
    val edgeSharpening: Float = 0.48f,
    val contrastBoost: Float = 0.30f,
    val colorPreset: ColorFilterPreset = ColorFilterPreset.WARM_PAPER,
    val tintIntensity: Float = 0.22f,
    val glareDimming: Float = 0.14f,
    val apertureHeightFraction: Float = 0.26f,
    val apertureSurroundOpacity: Float = 0.58f,
    val apertureVerticalCenter: Float = 0.45f,
    val widgetOpacity: Float = 0.42f,
    val isLensEnabled: Boolean = true,
    val activePresetId: String? = "reader_standard"
)

data class VisionPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val prescription: EyeglassPrescription,
    val lensMode: LensMode,
    val colorPreset: ColorFilterPreset,
    val tintIntensity: Float,
    val glareDimming: Float
)

object BuiltInPresets {
    val all: List<VisionPreset> = listOf(
        VisionPreset(
            id = "reader_light",
            title = "+1.25 Light",
            subtitle = "Mild reading glasses",
            prescription = EyeglassPrescription(sphereDiopters = 1.25f, readingDistanceCm = 36),
            lensMode = LensMode.READING_APERTURE,
            colorPreset = ColorFilterPreset.CLEAR_OPTIC,
            tintIntensity = 0.10f,
            glareDimming = 0.08f
        ),
        VisionPreset(
            id = "reader_standard",
            title = "+2.00 Reader",
            subtitle = "Everyday reading",
            prescription = EyeglassPrescription(sphereDiopters = 2.00f, readingDistanceCm = 33),
            lensMode = LensMode.MAGNIFIER_LOUPE,
            colorPreset = ColorFilterPreset.WARM_PAPER,
            tintIntensity = 0.22f,
            glareDimming = 0.14f
        ),
        VisionPreset(
            id = "reader_strong",
            title = "+3.00 Strong",
            subtitle = "Small print & labels",
            prescription = EyeglassPrescription(sphereDiopters = 3.00f, readingDistanceCm = 30),
            lensMode = LensMode.MAGNIFIER_LOUPE,
            colorPreset = ColorFilterPreset.HIGH_CONTRAST,
            tintIntensity = 0.18f,
            glareDimming = 0.12f
        ),
        VisionPreset(
            id = "myopia_mild",
            title = "-1.50 Myopia",
            subtitle = "Crisp edges & glare cut",
            prescription = EyeglassPrescription(sphereDiopters = -1.50f, readingDistanceCm = 35),
            lensMode = LensMode.READING_APERTURE,
            colorPreset = ColorFilterPreset.COOL_CRISP,
            tintIntensity = 0.14f,
            glareDimming = 0.18f
        ),
        VisionPreset(
            id = "astigmatism_focus",
            title = "Astigmatism",
            subtitle = "-1.25 CYL directional",
            prescription = EyeglassPrescription(
                sphereDiopters = 1.00f,
                cylinderDiopters = -1.25f,
                axisDegrees = 90,
                readingDistanceCm = 33
            ),
            lensMode = LensMode.MAGNIFIER_LOUPE,
            colorPreset = ColorFilterPreset.HIGH_CONTRAST,
            tintIntensity = 0.16f,
            glareDimming = 0.20f
        ),
        VisionPreset(
            id = "night_read",
            title = "Night Read",
            subtitle = "Warm anti-glare comfort",
            prescription = EyeglassPrescription(sphereDiopters = 1.75f, readingDistanceCm = 34),
            lensMode = LensMode.FULL_FILTER,
            colorPreset = ColorFilterPreset.NIGHT_SOFT,
            tintIntensity = 0.44f,
            glareDimming = 0.36f
        )
    )
}
