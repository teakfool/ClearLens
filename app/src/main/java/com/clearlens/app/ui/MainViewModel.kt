package com.clearlens.app.ui

import androidx.lifecycle.ViewModel
import com.clearlens.app.data.LensSettingsRepository
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.ColorFilterPreset
import com.clearlens.app.model.LensMode
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OverlayRuntimeState
import com.clearlens.app.model.VisionPreset
import kotlinx.coroutines.flow.StateFlow
import kotlin.math.roundToInt

class MainViewModel : ViewModel() {

    val settings: StateFlow<LensSettings> = LensSettingsRepository.settings
    val runtimeState: StateFlow<OverlayRuntimeState> = LensSettingsRepository.runtimeState

    fun applyPreset(preset: VisionPreset) {
        LensSettingsRepository.applyPreset(preset)
    }

    fun stepSphere(delta: Float) {
        LensSettingsRepository.updateSettings { current ->
            PrescriptionCalculator.stepSphere(current, delta)
        }
    }

    fun stepReadingAdd(delta: Float) {
        LensSettingsRepository.updateSettings { current ->
            val nextAdd = (((current.prescription.readingAddDiopters + delta) * 4f).roundToInt() / 4f)
                .coerceIn(0.0f, 3.50f)
            val updated = current.copy(
                prescription = current.prescription.copy(readingAddDiopters = nextAdd),
                activePresetId = null
            )
            if (updated.autoCalibrateFromRx) PrescriptionCalculator.applyCalibration(updated) else updated
        }
    }

    fun stepCylinder(delta: Float) {
        LensSettingsRepository.updateSettings { current ->
            val nextCyl = (((current.prescription.cylinderDiopters + delta) * 4f).roundToInt() / 4f)
                .coerceIn(-4.0f, 0.0f)
            val updated = current.copy(
                prescription = current.prescription.copy(cylinderDiopters = nextCyl),
                activePresetId = null
            )
            if (updated.autoCalibrateFromRx) PrescriptionCalculator.applyCalibration(updated) else updated
        }
    }

    fun setAxisDegrees(degrees: Int) {
        LensSettingsRepository.updateSettings { current ->
            val snapped = ((degrees / 5f).roundToInt() * 5).coerceIn(0, 180)
            current.copy(
                prescription = current.prescription.copy(axisDegrees = snapped),
                activePresetId = null
            )
        }
    }

    fun setReadingDistance(distanceCm: Int) {
        LensSettingsRepository.updateSettings { current ->
            val updated = current.copy(
                prescription = current.prescription.copy(readingDistanceCm = distanceCm.coerceIn(20, 50)),
                activePresetId = null
            )
            if (updated.autoCalibrateFromRx) PrescriptionCalculator.applyCalibration(updated) else updated
        }
    }

    fun setAutoCalibrate(enabled: Boolean) {
        LensSettingsRepository.updateSettings { current ->
            val next = current.copy(autoCalibrateFromRx = enabled)
            if (enabled) PrescriptionCalculator.applyCalibration(next) else next
        }
    }

    fun setLensMode(mode: LensMode) {
        LensSettingsRepository.updateSettings { it.copy(lensMode = mode, isLensEnabled = true) }
    }

    fun setMagnification(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(magnification = value.coerceIn(1.0f, 4.0f), activePresetId = null)
        }
    }

    fun setEdgeSharpening(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(edgeSharpening = value.coerceIn(0f, 1f), activePresetId = null)
        }
    }

    fun setContrastBoost(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(contrastBoost = value.coerceIn(0f, 1f), activePresetId = null)
        }
    }

    fun setColorPreset(preset: ColorFilterPreset) {
        LensSettingsRepository.updateSettings {
            it.copy(
                colorPreset = preset,
                tintIntensity = preset.defaultIntensity,
                activePresetId = null
            )
        }
    }

    fun setTintIntensity(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(tintIntensity = value.coerceIn(0f, 0.85f), activePresetId = null)
        }
    }

    fun setGlareDimming(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(glareDimming = value.coerceIn(0f, 0.70f), activePresetId = null)
        }
    }

    fun setApertureHeight(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(apertureHeightFraction = value.coerceIn(0.14f, 0.48f))
        }
    }

    fun setApertureVerticalCenter(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(apertureVerticalCenter = value.coerceIn(0.20f, 0.80f))
        }
    }

    fun setApertureSurroundOpacity(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(apertureSurroundOpacity = value.coerceIn(0.25f, 0.88f))
        }
    }

    fun setWidgetOpacity(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(widgetOpacity = value.coerceIn(0.20f, 0.95f))
        }
    }

    fun toggleLensEnabled() {
        LensSettingsRepository.updateSettings { it.copy(isLensEnabled = !it.isLensEnabled) }
    }

    fun resetDefaults() {
        LensSettingsRepository.resetDefaults()
    }
}
