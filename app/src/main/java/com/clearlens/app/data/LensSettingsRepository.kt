package com.clearlens.app.data

import android.content.Context
import android.content.SharedPreferences
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.ColorFilterPreset
import com.clearlens.app.model.EyeglassPrescription
import com.clearlens.app.model.LensMode
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OverlayRuntimeState
import com.clearlens.app.model.VisionPreset
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Process-wide reactive repository synchronizing ClearLens settings and service status
 * between the MainActivity configuration dashboard and the live LensOverlayService.
 */
object LensSettingsRepository {

    private const val PREFS_NAME = "clearlens_prefs"

    private const val KEY_SPHERE = "rx_sphere"
    private const val KEY_ADD = "rx_add"
    private const val KEY_CYL = "rx_cyl"
    private const val KEY_AXIS = "rx_axis"
    private const val KEY_DISTANCE = "rx_distance"
    private const val KEY_AUTO_CAL = "auto_cal"
    private const val KEY_MODE = "lens_mode"
    private const val KEY_MAG = "magnification"
    private const val KEY_SHARP = "edge_sharpening"
    private const val KEY_CONTRAST = "contrast_boost"
    private const val KEY_COLOR_PRESET = "color_preset"
    private const val KEY_TINT = "tint_intensity"
    private const val KEY_GLARE = "glare_dimming"
    private const val KEY_APERTURE_H = "aperture_height"
    private const val KEY_APERTURE_OPACITY = "aperture_opacity"
    private const val KEY_APERTURE_CENTER = "aperture_center"
    private const val KEY_WIDGET_OPACITY = "widget_opacity"
    private const val KEY_LENS_ENABLED = "lens_enabled"
    private const val KEY_ACTIVE_PRESET = "active_preset"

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
                lensMode = preset.lensMode,
                colorPreset = preset.colorPreset,
                tintIntensity = preset.tintIntensity,
                glareDimming = preset.glareDimming,
                activePresetId = preset.id,
                isLensEnabled = true
            )
            PrescriptionCalculator.applyCalibration(base).copy(
                glareDimming = preset.glareDimming,
                tintIntensity = preset.tintIntensity
            )
        }
    }

    fun resetDefaults() {
        val defaults = PrescriptionCalculator.applyCalibration(LensSettings())
        _settings.value = defaults
        persist(defaults)
    }

    fun updateRuntimeState(transform: (OverlayRuntimeState) -> OverlayRuntimeState) {
        _runtimeState.update(transform)
    }

    private fun loadFromPrefs(sp: SharedPreferences): LensSettings {
        val rx = EyeglassPrescription(
            sphereDiopters = sp.getFloat(KEY_SPHERE, 1.75f),
            readingAddDiopters = sp.getFloat(KEY_ADD, 0.00f),
            cylinderDiopters = sp.getFloat(KEY_CYL, 0.00f),
            axisDegrees = sp.getInt(KEY_AXIS, 90),
            readingDistanceCm = sp.getInt(KEY_DISTANCE, 33)
        )
        val mode = sp.getString(KEY_MODE, LensMode.READING_APERTURE.name)
            ?.let { runCatching { LensMode.valueOf(it) }.getOrNull() }
            ?: LensMode.READING_APERTURE

        val colorPreset = sp.getString(KEY_COLOR_PRESET, ColorFilterPreset.WARM_PAPER.name)
            ?.let { runCatching { ColorFilterPreset.valueOf(it) }.getOrNull() }
            ?: ColorFilterPreset.WARM_PAPER

        return LensSettings(
            prescription = rx,
            autoCalibrateFromRx = sp.getBoolean(KEY_AUTO_CAL, true),
            lensMode = mode,
            magnification = sp.getFloat(KEY_MAG, 1.65f),
            edgeSharpening = sp.getFloat(KEY_SHARP, 0.48f),
            contrastBoost = sp.getFloat(KEY_CONTRAST, 0.30f),
            colorPreset = colorPreset,
            tintIntensity = sp.getFloat(KEY_TINT, 0.22f),
            glareDimming = sp.getFloat(KEY_GLARE, 0.14f),
            apertureHeightFraction = sp.getFloat(KEY_APERTURE_H, 0.26f),
            apertureSurroundOpacity = sp.getFloat(KEY_APERTURE_OPACITY, 0.58f),
            apertureVerticalCenter = sp.getFloat(KEY_APERTURE_CENTER, 0.45f),
            widgetOpacity = sp.getFloat(KEY_WIDGET_OPACITY, 0.42f),
            isLensEnabled = sp.getBoolean(KEY_LENS_ENABLED, true),
            activePresetId = sp.getString(KEY_ACTIVE_PRESET, "reader_standard")
        )
    }

    private fun persist(s: LensSettings) {
        prefs?.edit()?.apply {
            putFloat(KEY_SPHERE, s.prescription.sphereDiopters)
            putFloat(KEY_ADD, s.prescription.readingAddDiopters)
            putFloat(KEY_CYL, s.prescription.cylinderDiopters)
            putInt(KEY_AXIS, s.prescription.axisDegrees)
            putInt(KEY_DISTANCE, s.prescription.readingDistanceCm)
            putBoolean(KEY_AUTO_CAL, s.autoCalibrateFromRx)
            putString(KEY_MODE, s.lensMode.name)
            putFloat(KEY_MAG, s.magnification)
            putFloat(KEY_SHARP, s.edgeSharpening)
            putFloat(KEY_CONTRAST, s.contrastBoost)
            putString(KEY_COLOR_PRESET, s.colorPreset.name)
            putFloat(KEY_TINT, s.tintIntensity)
            putFloat(KEY_GLARE, s.glareDimming)
            putFloat(KEY_APERTURE_H, s.apertureHeightFraction)
            putFloat(KEY_APERTURE_OPACITY, s.apertureSurroundOpacity)
            putFloat(KEY_APERTURE_CENTER, s.apertureVerticalCenter)
            putFloat(KEY_WIDGET_OPACITY, s.widgetOpacity)
            putBoolean(KEY_LENS_ENABLED, s.isLensEnabled)
            putString(KEY_ACTIVE_PRESET, s.activePresetId)
            apply()
        }
    }
}
