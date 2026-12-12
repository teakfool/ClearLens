package com.clearlens.app.service

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.MagnificationConfig
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import com.clearlens.app.data.LensSettingsRepository
import com.clearlens.app.engine.ScrollPrescriptionEngine
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OverlayRuntimeState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.abs

/**
 * Privacy-first Android AccessibilityService powering TWO real cross-app reading capabilities:
 *
 * 1. **Native Hardware-Accelerated Full-Screen Optical Zoom** (`AccessibilityService.MagnificationController`):
 *    Smoothly zooms the entire real display (Chrome, browsers, PDFs, Messages, every app) at
 *    60–120 fps using Android's GPU SurfaceFlinger compositor — driven directly by ClearLens's
 *    prescription diopter setting (`1.0x` to `3.0x`), resetting cleanly to `1.0x` when paused/stopped.
 * 2. **Live App-Scroll Prescription Sync** (`TYPE_VIEW_SCROLLED` only, `canRetrieveWindowContent="false"`):
 *    Detects scrolling inside foreground apps and adapts the active prescription in real time.
 */
class ClearLensScrollService : AccessibilityService() {

    private val engine = ScrollPrescriptionEngine()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var lastScrollY: Int = Int.MIN_VALUE
    private var lastSourceHash: Int = 0
    private var lastAppliedZoomScale: Float = 1.0f

    private val clearBoostRunnable = Runnable {
        LensSettingsRepository.updateRuntimeState { it.copy(dynamicScrollBoost = 0f) }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        LensSettingsRepository.initialize(this)
        LensSettingsRepository.updateRuntimeState { it.copy(isAccessibilityScrollConnected = true) }

        serviceScope.launch {
            combine(
                LensSettingsRepository.settings,
                LensSettingsRepository.runtimeState
            ) { settings, runtime -> settings to runtime }
                .collect { (settings, runtime) ->
                    syncHardwareMagnification(settings, runtime)
                }
        }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        // Avoid shifting prescription while scrolling inside ClearLens settings itself
        if (event.packageName?.toString() == packageName) return

        val runtime = LensSettingsRepository.runtimeState.value
        if (!runtime.isServiceRunning) return

        val deltaY = extractScrollDeltaY(event)
        if (deltaY == 0f) return

        val settings = LensSettingsRepository.settings.value
        val result = engine.onAppScrolled(settings, deltaY)

        result.updatedSettings?.let { next ->
            LensSettingsRepository.updateSettings { next }
        }

        if (result.dynamicBoost > 0f) {
            LensSettingsRepository.updateRuntimeState {
                it.copy(dynamicScrollBoost = result.dynamicBoost)
            }
            mainHandler.removeCallbacks(clearBoostRunnable)
            mainHandler.postDelayed(clearBoostRunnable, 750L)
        }

        if (settings.showDiopterHud && !result.hudLabel.isNullOrBlank()) {
            LensSettingsRepository.postHudBanner(result.hudLabel)
        }
    }

    override fun onInterrupt() {
        engine.resetAccumulator()
    }

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacks(clearBoostRunnable)
        resetHardwareMagnification()
        serviceScope.cancel()
        LensSettingsRepository.updateRuntimeState {
            it.copy(
                isAccessibilityScrollConnected = false,
                isHardwareZoomActive = false,
                dynamicScrollBoost = 0f
            )
        }
    }

    private fun syncHardwareMagnification(settings: LensSettings, runtime: OverlayRuntimeState) {
        val shouldZoom = runtime.isServiceRunning &&
            settings.isFilterEnabled &&
            settings.hardwareOpticalZoomEnabled &&
            settings.hardwareOpticalZoomScale > 1.03f

        if (!shouldZoom) {
            if (lastAppliedZoomScale > 1.01f) {
                resetHardwareMagnification()
            }
            return
        }

        val targetScale = settings.hardwareOpticalZoomScale.coerceIn(1.05f, 3.0f)
        if (abs(targetScale - lastAppliedZoomScale) < 0.03f) return

        val applied = runCatching {
            val controller = magnificationController
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val config = MagnificationConfig.Builder()
                    .setMode(MagnificationConfig.MAGNIFICATION_MODE_FULLSCREEN)
                    .setActivated(true)
                    .setScale(targetScale)
                    .build()
                controller.setMagnificationConfig(config, true)
            } else {
                @Suppress("DEPRECATION")
                controller.setScale(targetScale, true)
            }
        }.getOrDefault(false)

        if (applied) {
            lastAppliedZoomScale = targetScale
            if (!runtime.isHardwareZoomActive) {
                LensSettingsRepository.updateRuntimeState { it.copy(isHardwareZoomActive = true) }
            }
        }
    }

    private fun resetHardwareMagnification() {
        runCatching {
            magnificationController.reset(true)
        }
        lastAppliedZoomScale = 1.0f
        if (LensSettingsRepository.runtimeState.value.isHardwareZoomActive) {
            LensSettingsRepository.updateRuntimeState { it.copy(isHardwareZoomActive = false) }
        }
    }

    private fun extractScrollDeltaY(event: AccessibilityEvent): Float {
        val directDelta = event.scrollDeltaY
        if (directDelta != 0) return directDelta.toFloat()

        val sourceKey = (event.packageName?.hashCode() ?: 0) * 31 + (event.className?.hashCode() ?: 0)
        val currentY = if (event.scrollY >= 0) event.scrollY else event.fromIndex * 48
        val delta = if (sourceKey == lastSourceHash && lastScrollY != Int.MIN_VALUE) {
            (currentY - lastScrollY).toFloat()
        } else {
            0f
        }
        lastSourceHash = sourceKey
        lastScrollY = currentY
        return delta
    }
}
