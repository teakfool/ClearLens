package com.clearlens.app.model

import kotlin.math.abs

/**
 * Full-screen optical filter tint profiles applied edge-to-edge over all apps.
 */
enum class OpticalFilterProfile(
    val displayName: String,
    val shortName: String,
    val tintRed: Int,
    val tintGreen: Int,
    val tintBlue: Int,
    val defaultTintIntensity: Float
) {
    WARM_BOOK("Warm Book", "Warm", 255, 222, 166, 0.24f),
    DAYLIGHT_CRISP("Daylight Crisp", "Crisp", 224, 244, 255, 0.14f),
    EMERALD_COMFORT("Emerald Ease", "Emerald", 184, 236, 218, 0.20f),
    AMBER_SHIELD("Amber Shield", "Amber", 255, 180, 74, 0.34f),
    HIGH_CONTRAST("Gold Contrast", "Contrast", 255, 240, 158, 0.22f),
    MIDNIGHT_SOFT("Sunset Night", "Night", 255, 146, 86, 0.44f)
}

/**
 * Controls how scrolling on the phone interacts with the full-screen optical prescription filter.
 */
enum class ScrollRxMode(
    val displayName: String,
    val shortName: String,
    val description: String
) {
    APP_SCROLL_LIVE(
        displayName = "App-Scroll Live Rx",
        shortName = "App Scroll",
        description = "Scrolling inside any app smoothly adjusts the full-screen filter prescription in real time within your comfort span."
    ),
    SCROLL_CLARITY_BOOST(
        displayName = "Scroll Focus Boost",
        shortName = "Focus Boost",
        description = "Boosts full-screen reading clarity and glare control dynamically while scrolling, then settles cleanly when you pause."
    ),
    WIDGET_RAIL_ONLY(
        displayName = "Edge Capsule Dial",
        shortName = "Capsule Dial",
        description = "Keeps app scrolling untouched; slide vertically on the translucent edge capsule (or use Scroll-to-Tune) to dial prescription."
    )
}

enum class WidgetDockSide(val displayName: String) {
    RIGHT("Right Edge"),
    LEFT("Left Edge")
}

/**
 * Represents a user's eyeglass prescription parameters.
 */
data class EyeglassPrescription(
    val sphereDiopters: Float = 1.75f,
    val readingAddDiopters: Float = 0.00f,
    val cylinderDiopters: Float = 0.00f,
    val axisDegrees: Int = 90,
    val readingDistanceCm: Int = 33
) {
    val effectiveReadingPower: Float
        get() = (sphereDiopters + readingAddDiopters).coerceIn(-6.00f, 4.50f)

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
        return "$sign${"%.1f".format(power)}"
    }
}

/**
 * Complete persisted and live-synchronized ClearLens v2.0 full-screen filter configuration.
 */
data class LensSettings(
    val prescription: EyeglassPrescription = EyeglassPrescription(),
    val baseSphereDiopters: Float = 1.75f,
    val autoCalibrateFromRx: Boolean = true,
    val filterProfile: OpticalFilterProfile = OpticalFilterProfile.WARM_BOOK,
    val tintIntensity: Float = 0.24f,
    val clarityContrast: Float = 0.42f,
    val glareDimming: Float = 0.16f,
    val peripheralVignette: Float = 0.28f,
    val astigmatismAxisGuide: Boolean = false,
    val scrollRxMode: ScrollRxMode = ScrollRxMode.APP_SCROLL_LIVE,
    val scrollSensitivity: Float = 0.50f,
    val scrollDiopterSpan: Float = 1.50f,
    val widgetDockSide: WidgetDockSide = WidgetDockSide.RIGHT,
    val widgetOpacity: Float = 0.46f,
    val showDiopterHud: Boolean = true,
    val isFilterEnabled: Boolean = true,
    val activePresetId: String? = "reader_everyday"
)

data class VisionPreset(
    val id: String,
    val title: String,
    val subtitle: String,
    val prescription: EyeglassPrescription,
    val filterProfile: OpticalFilterProfile,
    val tintIntensity: Float,
    val glareDimming: Float,
    val peripheralVignette: Float
)

object BuiltInPresets {
    val all: List<VisionPreset> = listOf(
        VisionPreset(
            id = "reader_light",
            title = "+1.25 Light",
            subtitle = "Mild reading comfort",
            prescription = EyeglassPrescription(sphereDiopters = 1.25f, readingDistanceCm = 36),
            filterProfile = OpticalFilterProfile.DAYLIGHT_CRISP,
            tintIntensity = 0.14f,
            glareDimming = 0.10f,
            peripheralVignette = 0.18f
        ),
        VisionPreset(
            id = "reader_everyday",
            title = "+2.00 Reader",
            subtitle = "Warm book clarity",
            prescription = EyeglassPrescription(sphereDiopters = 2.00f, readingDistanceCm = 33),
            filterProfile = OpticalFilterProfile.WARM_BOOK,
            tintIntensity = 0.24f,
            glareDimming = 0.16f,
            peripheralVignette = 0.28f
        ),
        VisionPreset(
            id = "reader_strong",
            title = "+3.25 Strong",
            subtitle = "Deep focus & contrast",
            prescription = EyeglassPrescription(sphereDiopters = 3.25f, readingDistanceCm = 29),
            filterProfile = OpticalFilterProfile.HIGH_CONTRAST,
            tintIntensity = 0.28f,
            glareDimming = 0.20f,
            peripheralVignette = 0.40f
        ),
        VisionPreset(
            id = "myopia_crisp",
            title = "-1.50 Myopia",
            subtitle = "Crisp anti-glare shield",
            prescription = EyeglassPrescription(sphereDiopters = -1.50f, readingDistanceCm = 36),
            filterProfile = OpticalFilterProfile.EMERALD_COMFORT,
            tintIntensity = 0.18f,
            glareDimming = 0.22f,
            peripheralVignette = 0.22f
        ),
        VisionPreset(
            id = "astigmatism_axis",
            title = "Astigmatism",
            subtitle = "-1.25 CYL axis balance",
            prescription = EyeglassPrescription(
                sphereDiopters = 1.00f,
                cylinderDiopters = -1.25f,
                axisDegrees = 90,
                readingDistanceCm = 33
            ),
            filterProfile = OpticalFilterProfile.HIGH_CONTRAST,
            tintIntensity = 0.22f,
            glareDimming = 0.24f,
            peripheralVignette = 0.34f
        ),
        VisionPreset(
            id = "evening_warm",
            title = "Evening Amber",
            subtitle = "Blue-block night read",
            prescription = EyeglassPrescription(sphereDiopters = 1.75f, readingDistanceCm = 34),
            filterProfile = OpticalFilterProfile.MIDNIGHT_SOFT,
            tintIntensity = 0.42f,
            glareDimming = 0.34f,
            peripheralVignette = 0.32f
        )
    )
}
