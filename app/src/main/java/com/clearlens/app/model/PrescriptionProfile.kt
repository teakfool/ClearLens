package com.clearlens.app.model

import kotlin.math.abs

/**
 * User-selectable appearance theme for ClearLens UI, Edge Capsule, and Floating Drawer.
 */
enum class AppThemeMode(val displayName: String) {
    LIGHT("Light"),
    DARK("Dark"),
    SYSTEM("Auto")
}

/**
 * Full-screen optical clarity tint profiles (defaulting to crystal-clear / subtle sky clarity
 * so text remains crisp without an overpowering color cast unless desired).
 */
enum class OpticalFilterProfile(
    val displayName: String,
    val shortName: String,
    val tintRed: Int,
    val tintGreen: Int,
    val tintBlue: Int,
    val defaultTintIntensity: Float
) {
    CRYSTAL_CLEAR("Crystal Clear", "Clear", 240, 248, 255, 0.02f),
    SKY_CLARITY("Ice Daylight", "Sky", 214, 240, 255, 0.10f),
    WARM_PAPER("Warm Paper", "Warm", 255, 226, 178, 0.18f),
    HIGH_CONTRAST("Crisp Contrast", "Contrast", 255, 245, 190, 0.14f),
    AMBER_SHIELD("Amber Blue-Cut", "Amber", 255, 186, 86, 0.28f),
    NIGHT_SOFT("Night Comfort", "Night", 255, 152, 92, 0.38f)
}

/**
 * Controls how scrolling on the phone interacts with ClearLens's prescription engine.
 */
enum class ScrollRxMode(
    val displayName: String,
    val shortName: String,
    val description: String
) {
    APP_SCROLL_LIVE(
        displayName = "App-Scroll Live Rx",
        shortName = "App Scroll",
        description = "Scrolling inside your browser or apps dynamically adjusts your optical zoom, font scale, and filter within your comfort span."
    ),
    SCROLL_CLARITY_BOOST(
        displayName = "Scroll Focus Boost",
        shortName = "Focus Boost",
        description = "Smoothly boosts optical clarity and glare control while scrolling, then settles back when you pause to read."
    ),
    WIDGET_RAIL_ONLY(
        displayName = "Edge Capsule Dial",
        shortName = "Capsule Dial",
        description = "Keeps normal browsing untouched; slide vertically on the translucent edge capsule (or use Scroll-to-Tune) to dial prescription."
    )
}

enum class WidgetDockSide(val displayName: String) {
    RIGHT("Right Edge"),
    LEFT("Left Edge")
}

/**
 * Clinical eyeglass prescription parameters.
 */
data class EyeglassPrescription(
    val sphereDiopters: Float = 2.00f,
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
 * Complete persisted and live-synchronized ClearLens v3.0 configuration.
 *
 * Combines three real cross-app visual layers:
 * 1. [systemFontScaleEnabled] + [systemFontScale]: Resizes actual Android system fonts across browsers & apps.
 * 2. [hardwareOpticalZoomEnabled] + [hardwareOpticalZoomScale]: Drives Android's native GPU full-screen magnifier.
 * 3. [colorFilterEnabled] + [filterProfile]: Optional full-screen clarity tint, anti-glare, and peripheral vignette.
 */
data class LensSettings(
    val themeMode: AppThemeMode = AppThemeMode.LIGHT,
    val prescription: EyeglassPrescription = EyeglassPrescription(),
    val baseSphereDiopters: Float = 2.00f,
    val autoCalibrateFromRx: Boolean = true,
    val systemFontScaleEnabled: Boolean = true,
    val systemFontScale: Float = 1.45f,
    val hardwareOpticalZoomEnabled: Boolean = true,
    val hardwareOpticalZoomScale: Float = 1.40f,
    val colorFilterEnabled: Boolean = true,
    val filterProfile: OpticalFilterProfile = OpticalFilterProfile.CRYSTAL_CLEAR,
    val tintIntensity: Float = 0.06f,
    val clarityContrast: Float = 0.45f,
    val glareDimming: Float = 0.08f,
    val peripheralVignette: Float = 0.14f,
    val astigmatismAxisGuide: Boolean = false,
    val scrollRxMode: ScrollRxMode = ScrollRxMode.APP_SCROLL_LIVE,
    val scrollSensitivity: Float = 0.50f,
    val scrollDiopterSpan: Float = 1.25f,
    val widgetDockSide: WidgetDockSide = WidgetDockSide.RIGHT,
    val widgetOpacity: Float = 0.50f,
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
            subtitle = "1.25x font • crisp view",
            prescription = EyeglassPrescription(sphereDiopters = 1.25f, readingDistanceCm = 36),
            filterProfile = OpticalFilterProfile.CRYSTAL_CLEAR,
            tintIntensity = 0.02f,
            glareDimming = 0.04f,
            peripheralVignette = 0.08f
        ),
        VisionPreset(
            id = "reader_everyday",
            title = "+2.00 Reader",
            subtitle = "1.45x font • 1.4x zoom",
            prescription = EyeglassPrescription(sphereDiopters = 2.00f, readingDistanceCm = 33),
            filterProfile = OpticalFilterProfile.CRYSTAL_CLEAR,
            tintIntensity = 0.05f,
            glareDimming = 0.06f,
            peripheralVignette = 0.12f
        ),
        VisionPreset(
            id = "reader_strong",
            title = "+3.25 Strong",
            subtitle = "1.75x font • 1.85x zoom",
            prescription = EyeglassPrescription(sphereDiopters = 3.25f, readingDistanceCm = 29),
            filterProfile = OpticalFilterProfile.HIGH_CONTRAST,
            tintIntensity = 0.12f,
            glareDimming = 0.10f,
            peripheralVignette = 0.18f
        ),
        VisionPreset(
            id = "myopia_crisp",
            title = "-1.50 Myopia",
            subtitle = "Ice clarity • glare cut",
            prescription = EyeglassPrescription(sphereDiopters = -1.50f, readingDistanceCm = 36),
            filterProfile = OpticalFilterProfile.SKY_CLARITY,
            tintIntensity = 0.10f,
            glareDimming = 0.14f,
            peripheralVignette = 0.14f
        ),
        VisionPreset(
            id = "astigmatism_axis",
            title = "Astigmatism",
            subtitle = "-1.25 CYL • enlarged text",
            prescription = EyeglassPrescription(
                sphereDiopters = 1.25f,
                cylinderDiopters = -1.25f,
                axisDegrees = 90,
                readingDistanceCm = 33
            ),
            filterProfile = OpticalFilterProfile.SKY_CLARITY,
            tintIntensity = 0.08f,
            glareDimming = 0.12f,
            peripheralVignette = 0.16f
        ),
        VisionPreset(
            id = "night_read",
            title = "Night Reader",
            subtitle = "1.40x font • warm cut",
            prescription = EyeglassPrescription(sphereDiopters = 1.75f, readingDistanceCm = 34),
            filterProfile = OpticalFilterProfile.NIGHT_SOFT,
            tintIntensity = 0.34f,
            glareDimming = 0.28f,
            peripheralVignette = 0.20f
        )
    )
}
