package com.clearlens.app.ui

import androidx.lifecycle.ViewModel
import com.clearlens.app.data.LensSettingsRepository
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OpticalFilterProfile
import com.clearlens.app.model.OverlayRuntimeState
import com.clearlens.app.model.ScrollRxMode
import com.clearlens.app.model.VisionPreset
import com.clearlens.app.model.WidgetDockSide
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
            PrescriptionCalculator.stepSphere(current, delta, updateBase = true)
        }
    }

    fun setSphere(diopters: Float) {
        LensSettingsRepository.updateSettings { current ->
            PrescriptionCalculator.setSphere(current, diopters, updateBase = true)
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

    fun setFilterProfile(profile: OpticalFilterProfile) {
        LensSettingsRepository.updateSettings {
            it.copy(
                filterProfile = profile,
                tintIntensity = profile.defaultTintIntensity,
                isFilterEnabled = true,
                activePresetId = null
            )
        }
    }

    fun setTintIntensity(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(tintIntensity = value.coerceIn(0f, 0.80f), activePresetId = null)
        }
    }

    fun setClarityContrast(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(clarityContrast = value.coerceIn(0f, 1f), activePresetId = null)
        }
    }

    fun setGlareDimming(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(glareDimming = value.coerceIn(0f, 0.70f), activePresetId = null)
        }
    }

    fun setPeripheralVignette(value: Float) {
        LensSettingsRepository.updateSettings {
            it.copy(peripheralVignette = value.coerceIn(0f, 0.80f), activePresetId = null)
        }
    }

    fun setAstigmatismAxisGuide(enabled: Boolean) {
        LensSettingsRepository.updateSettings { it.copy(astigmatismAxisGuide = enabled) }
    }

    fun setScrollRxMode(mode: ScrollRxMode) {
        LensSettingsRepository.updateSettings { it.copy(scrollRxMode = mode) }
    }

    fun setScrollSensitivity(value: Float) {
        LensSettingsRepository.updateSettings { it.copy(scrollSensitivity = value.coerceIn(0.1f, 1f)) }
    }

    fun setScrollDiopterSpan(span: Float) {
        val snapped = ((span * 4f).roundToInt() / 4f).coerceIn(0.50f, 3.00f)
        LensSettingsRepository.updateSettings { it.copy(scrollDiopterSpan = snapped) }
    }

    fun setWidgetDockSide(side: WidgetDockSide) {
        LensSettingsRepository.updateSettings { it.copy(widgetDockSide = side) }
    }

    fun setWidgetOpacity(value: Float) {
        LensSettingsRepository.updateSettings { it.copy(widgetOpacity = value.coerceIn(0.22f, 0.95f)) }
    }

    fun setShowDiopterHud(show: Boolean) {
        LensSettingsRepository.updateSettings { it.copy(showDiopterHud = show) }
    }

    fun resetDefaults() {
        LensSettingsRepository.resetDefaults()
    }
}
