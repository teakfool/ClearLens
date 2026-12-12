package com.clearlens.app.data

import android.content.Context
import android.content.SharedPreferences
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.AppThemeMode
import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OpticalFilterProfile
import com.clearlens.app.model.OverlayRuntimeState
import com.clearlens.app.model.ScrollRxMode
import com.clearlens.app.model.VisionPreset
import com.clearlens.app.model.WidgetDockSide
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Process-wide reactive repository synchronizing ClearLens v3.0 settings and runtime status
 * between MainActivity, LensOverlayService, and ClearLensScrollService.
 */
object LensSettingsRepository {

    private const val PREFS_NAME = "clearlens_prefs"

    private const val KEY_THEME = "theme_mode_v3"
    private const val KEY_SPHERE = "rx_sphere_v3"
    private const val KEY_BASE_SPHERE = "rx_base_sphere_v3"
    private const val KEY_ADD = "rx_add_v3"
    private const val KEY_CYL = "rx_cyl_v3"
    private const val KEY_AXIS = "rx_axis_v3"
    private const val KEY_DISTANCE = "rx_distance_v3"
    private const val KEY_AUTO_CAL = "auto_cal_v3"
    private const val KEY_FONT_ENABLED = "sys_font_enabled_v3"
    private const val KEY_FONT_SCALE = "sys_font_scale_v3"
    private const val KEY_ZOOM_ENABLED = "hw_zoom_enabled_v3"
    private const val KEY_ZOOM_SCALE = "hw_zoom_scale_v3"
    private const val KEY_COLOR_FILTER_ENABLED = "color_filter_enabled_v3"
    private const val KEY_PROFILE = "filter_profile_v3"
    private const val KEY_TINT = "tint_intensity_v3"
    private const val KEY_CLARITY = "clarity_contrast_v3"
    private const val KEY_GLARE = "glare_dimming_v3"
    private const val KEY_VIGNETTE = "peripheral_vignette_v3"
    private const val KEY_AXIS_GUIDE = "astig_axis_guide_v3"
    private const val KEY_SCROLL_MODE = "scroll_rx_mode_v3"
    private const val KEY_SCROLL_SENS = "scroll_sensitivity_v3"
    private const val KEY_SCROLL_SPAN = "scroll_diopter_span_v3"
    private const val KEY_DOCK_SIDE = "widget_dock_side_v3"
    private const val KEY_WIDGET_OPACITY = "widget_opacity_v3"
    private const val KEY_SHOW_HUD = "show_diopter_hud_v3"
    private const val KEY_FILTER_ENABLED = "filter_enabled_v3"
    private const val KEY_ACTIVE_PRESET = "active_preset_v3"

    private var prefs: SharedPreferences? = null

    private val _settings = MutableStateFlow(LensSettings())
    val settings: StateFlow<LensSettings> = _settings.asStateFlow()

    private val _runtimeState = MutableStateFlow(OverlayRuntimeState())
    val runtimeState: StateFlow<OverlayRuntimeState> = _runtimeState.asStateFlow()

    fun initialize(context: Context) {
        if (prefs != null) return
        val sharedPrefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs = sharedPrefs
        _settings.value = loadFromPrefs(sharedPrefs)
    }

    fun updateSettings(transform: (LensSettings) -> LensSettings) {
        _settings.update { current ->
            val next = transform(current)
            persist(next)
            next
        }
    }

    fun applyPreset(preset: VisionPreset) {
        updateSettings { current ->
            val base = current.copy(
                prescription = preset.prescription,
                baseSphereDiopters = preset.prescription.sphereDiopters,
                filterProfile = preset.filterProfile,
                tintIntensity = preset.tintIntensity,
                glareDimming = preset.glareDimming,
                peripheralVignette = preset.peripheralVignette,
                activePresetId = preset.id,
                isFilterEnabled = true
            )
            PrescriptionCalculator.applyCalibration(base).copy(
                tintIntensity = preset.tintIntensity,
                glareDimming = preset.glareDimming,
                peripheralVignette = preset.peripheralVignette
            )
        }
    }

    fun resetDefaults() {
        val currentTheme = _settings.value.themeMode
        val defaults = PrescriptionCalculator.applyCalibration(LensSettings(themeMode = currentTheme))
        _settings.value = defaults
        persist(defaults)
    }

    fun updateRuntimeState(transform: (OverlayRuntimeState) -> OverlayRuntimeState) {
        _runtimeState.update(transform)
    }

    fun postHudBanner(message: String) {
        _runtimeState.update {
            it.copy(lastHudMessage = message, lastHudTimestampMs = System.currentTimeMillis())
        }
    }

    private fun loadFromPrefs(sp: SharedPreferences): LensSettings {
        val theme = sp.getString(KEY_THEME, AppThemeMode.LIGHT.name)
            ?.let { runCatching { AppThemeMode.valueOf(it) }.getOrNull() }
            ?: AppThemeMode.LIGHT

        val sphere = sp.getFloat(KEY_SPHERE, 2.00f)
        val rx = EyeglassPrescription(
            sphereDiopters = sphere,
            readingAddDiopters = sp.getFloat(KEY_ADD, 0.00f),
            cylinderDiopters = sp.getFloat(KEY_CYL, 0.00f),
            axisDegrees = sp.getInt(KEY_AXIS, 90),
            readingDistanceCm = sp.getInt(KEY_DISTANCE, 33)
        )
        val profile = sp.getString(KEY_PROFILE, OpticalFilterProfile.CRYSTAL_CLEAR.name)
            ?.let { runCatching { OpticalFilterProfile.valueOf(it) }.getOrNull() }
            ?: OpticalFilterProfile.CRYSTAL_CLEAR

        val scrollMode = sp.getString(KEY_SCROLL_MODE, ScrollRxMode.APP_SCROLL_LIVE.name)
            ?.let { runCatching { ScrollRxMode.valueOf(it) }.getOrNull() }
            ?: ScrollRxMode.APP_SCROLL_LIVE

        val dockSide = sp.getString(KEY_DOCK_SIDE, WidgetDockSide.RIGHT.name)
            ?.let { runCatching { WidgetDockSide.valueOf(it) }.getOrNull() }
            ?: WidgetDockSide.RIGHT

        return LensSettings(
            themeMode = theme,
            prescription = rx,
            baseSphereDiopters = sp.getFloat(KEY_BASE_SPHERE, sphere),
            autoCalibrateFromRx = sp.getBoolean(KEY_AUTO_CAL, true),
            systemFontScaleEnabled = sp.getBoolean(KEY_FONT_ENABLED, true),
            systemFontScale = sp.getFloat(KEY_FONT_SCALE, 1.45f),
            hardwareOpticalZoomEnabled = sp.getBoolean(KEY_ZOOM_ENABLED, true),
            hardwareOpticalZoomScale = sp.getFloat(KEY_ZOOM_SCALE, 1.40f),
            colorFilterEnabled = sp.getBoolean(KEY_COLOR_FILTER_ENABLED, true),
            filterProfile = profile,
            tintIntensity = sp.getFloat(KEY_TINT, 0.06f),
            clarityContrast = sp.getFloat(KEY_CLARITY, 0.45f),
            glareDimming = sp.getFloat(KEY_GLARE, 0.08f),
            peripheralVignette = sp.getFloat(KEY_VIGNETTE, 0.14f),
            astigmatismAxisGuide = sp.getBoolean(KEY_AXIS_GUIDE, false),
            scrollRxMode = scrollMode,
            scrollSensitivity = sp.getFloat(KEY_SCROLL_SENS, 0.50f),
            scrollDiopterSpan = sp.getFloat(KEY_SCROLL_SPAN, 1.25f),
            widgetDockSide = dockSide,
            widgetOpacity = sp.getFloat(KEY_WIDGET_OPACITY, 0.50f),
            showDiopterHud = sp.getBoolean(KEY_SHOW_HUD, true),
            isFilterEnabled = sp.getBoolean(KEY_FILTER_ENABLED, true),
            activePresetId = sp.getString(KEY_ACTIVE_PRESET, "reader_everyday")
        )
    }

    private fun persist(s: LensSettings) {
        prefs?.edit()?.apply {
            putString(KEY_THEME, s.themeMode.name)
            putFloat(KEY_SPHERE, s.prescription.sphereDiopters)
            putFloat(KEY_BASE_SPHERE, s.baseSphereDiopters)
            putFloat(KEY_ADD, s.prescription.readingAddDiopters)
            putFloat(KEY_CYL, s.prescription.cylinderDiopters)
            putInt(KEY_AXIS, s.prescription.axisDegrees)
            putInt(KEY_DISTANCE, s.prescription.readingDistanceCm)
            putBoolean(KEY_AUTO_CAL, s.autoCalibrateFromRx)
            putBoolean(KEY_FONT_ENABLED, s.systemFontScaleEnabled)
            putFloat(KEY_FONT_SCALE, s.systemFontScale)
            putBoolean(KEY_ZOOM_ENABLED, s.hardwareOpticalZoomEnabled)
            putFloat(KEY_ZOOM_SCALE, s.hardwareOpticalZoomScale)
            putBoolean(KEY_COLOR_FILTER_ENABLED, s.colorFilterEnabled)
            putString(KEY_PROFILE, s.filterProfile.name)
            putFloat(KEY_TINT, s.tintIntensity)
            putFloat(KEY_CLARITY, s.clarityContrast)
            putFloat(KEY_GLARE, s.glareDimming)
            putFloat(KEY_VIGNETTE, s.peripheralVignette)
            putBoolean(KEY_AXIS_GUIDE, s.astigmatismAxisGuide)
            putString(KEY_SCROLL_MODE, s.scrollRxMode.name)
            putFloat(KEY_SCROLL_SENS, s.scrollSensitivity)
            putFloat(KEY_SCROLL_SPAN, s.scrollDiopterSpan)
            putString(KEY_DOCK_SIDE, s.widgetDockSide.name)
            putFloat(KEY_WIDGET_OPACITY, s.widgetOpacity)
            putBoolean(KEY_SHOW_HUD, s.showDiopterHud)
            putBoolean(KEY_FILTER_ENABLED, s.isFilterEnabled)
            putString(KEY_ACTIVE_PRESET, s.activePresetId)
            apply()
        }
    }
}
