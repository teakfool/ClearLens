package com.clearlens.app.service

import android.accessibilityservice.AccessibilityService
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import com.clearlens.app.data.LensSettingsRepository
import com.clearlens.app.engine.ScrollPrescriptionEngine

/**
 * Privacy-first Android AccessibilityService listening strictly to [AccessibilityEvent.TYPE_VIEW_SCROLLED].
 *
 * Cannot inspect screen text or UI hierarchy (`canRetrieveWindowContent="false"`).
 * Feeds live scroll motion from any foreground app into [ScrollPrescriptionEngine] so scrolling
 * on the phone smoothly modulates the full-screen optical filter prescription in real time.
 */
class ClearLensScrollService : AccessibilityService() {

    private val engine = ScrollPrescriptionEngine()
    private val mainHandler = Handler(Looper.getMainLooper())
    private var lastScrollY: Int = Int.MIN_VALUE
    private var lastSourceHash: Int = 0

    private val clearBoostRunnable = Runnable {
        LensSettingsRepository.updateRuntimeState { it.copy(dynamicScrollBoost = 0f) }
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        LensSettingsRepository.initialize(this)
        LensSettingsRepository.updateRuntimeState { it.copy(isAccessibilityScrollConnected = true) }
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent?) {
        if (event == null || event.eventType != AccessibilityEvent.TYPE_VIEW_SCROLLED) return

        // Ignore scroll events originating inside ClearLens itself so settings scrolling stays calm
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
        LensSettingsRepository.updateRuntimeState {
            it.copy(isAccessibilityScrollConnected = false, dynamicScrollBoost = 0f)
        }
    }

    private fun extractScrollDeltaY(event: AccessibilityEvent): Float {
        // API 28+ exposes direct scrollDeltaY on scroll events
        val directDelta = event.scrollDeltaY
        if (directDelta != 0) {
            return directDelta.toFloat()
        }

        // Fallback for RecyclerView / ListView sources that only populate scrollY or fromIndex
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
