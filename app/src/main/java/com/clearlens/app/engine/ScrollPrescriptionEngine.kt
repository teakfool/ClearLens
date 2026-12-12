package com.clearlens.app.engine

import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.ScrollRxMode
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

/**
 * Pure-Kotlin stateful controller translating scroll gestures (from Android app scrolling,
 * vertical swipes on the floating edge capsule, or full-screen Scroll-to-Tune mode) into
 * smooth, quantized 0.25D full-screen prescription updates.
 */
class ScrollPrescriptionEngine {

    data class ScrollAdjustmentResult(
        val updatedSettings: LensSettings?,
        val dynamicBoost: Float,
        val hudLabel: String?
    )

    private var accumulatedScrollPx: Float = 0f

    fun resetAccumulator() {
        accumulatedScrollPx = 0f
    }

    /**
     * Processes a scroll delta (`deltaY > 0` when scrolling downward through content,
     * `deltaY < 0` when scrolling upward) from an external app via Accessibility scroll sync.
     */
    fun onAppScrolled(
        settings: LensSettings,
        deltaY: Float
    ): ScrollAdjustmentResult {
        if (!settings.isFilterEnabled || abs(deltaY) < 1f) {
            return ScrollAdjustmentResult(null, 0f, null)
        }

        return when (settings.scrollRxMode) {
            ScrollRxMode.WIDGET_RAIL_ONLY -> {
                ScrollAdjustmentResult(null, 0f, null)
            }

            ScrollRxMode.SCROLL_CLARITY_BOOST -> {
                val boost = (abs(deltaY) / 180f * (0.5f + settings.scrollSensitivity)).coerceIn(0.18f, 1.0f)
                ScrollAdjustmentResult(
                    updatedSettings = null,
                    dynamicBoost = boost,
                    hudLabel = "Scroll Focus Boost • ${settings.prescription.formattedDiopterBadge()}"
                )
            }

            ScrollRxMode.APP_SCROLL_LIVE -> {
                // Higher sensitivity requires fewer scroll pixels per 0.25D prescription step.
                val pxPerStep = (260f - settings.scrollSensitivity.coerceIn(0f, 1f) * 185f).coerceIn(65f, 260f)
                accumulatedScrollPx += deltaY

                if (abs(accumulatedScrollPx) < pxPerStep) {
                    return ScrollAdjustmentResult(null, 0.25f, null)
                }

                val steps = (accumulatedScrollPx / pxPerStep).toInt()
                accumulatedScrollPx -= steps * pxPerStep

                // Clamp live app-scroll prescription within ±scrollDiopterSpan around baseSphereDiopters
                val span = settings.scrollDiopterSpan.coerceIn(0.50f, 3.00f)
                val minSphere = (settings.baseSphereDiopters - span).coerceAtLeast(-6.00f)
                val maxSphere = (settings.baseSphereDiopters + span).coerceAtMost(4.50f)

                val candidate = quantize(
                    (settings.prescription.sphereDiopters + steps * 0.25f).coerceIn(minSphere, maxSphere),
                    0.25f
                )

                if (abs(candidate - settings.prescription.sphereDiopters) < 0.01f) {
                    return ScrollAdjustmentResult(null, 0.20f, null)
                }

                val updated = PrescriptionCalculator.setSphere(
                    settings = settings,
                    sphereDiopters = candidate,
                    updateBase = false
                )
                ScrollAdjustmentResult(
                    updatedSettings = updated,
                    dynamicBoost = 0.35f,
                    hudLabel = "${updated.prescription.formattedDiopterBadge()} • Font ${"%.2f".format(updated.systemFontScale)}x • Zoom ${"%.2f".format(updated.hardwareOpticalZoomScale)}x"
                )
            }
        }
    }

    /**
     * Processes direct vertical drag/scroll pixels on the Floating Edge Capsule or the
     * full-screen Scroll-to-Tune gesture layer. Dragging upward (`deltaY < 0`) increases +D;
     * dragging downward (`deltaY > 0`) decreases −D.
     */
    fun onDirectDialDrag(
        settings: LensSettings,
        deltaY: Float,
        pxPerQuarterDiopter: Float = 36f
    ): ScrollAdjustmentResult {
        if (abs(deltaY) < 0.5f) return ScrollAdjustmentResult(null, 0f, null)

        // Invert sign so swiping UP strengthens (+0.25D) and swiping DOWN softens (-0.25D)
        accumulatedScrollPx += -deltaY
        if (abs(accumulatedScrollPx) < pxPerQuarterDiopter) {
            return ScrollAdjustmentResult(null, 0f, null)
        }

        val steps = (accumulatedScrollPx / pxPerQuarterDiopter).toInt()
        accumulatedScrollPx -= steps * pxPerQuarterDiopter

        val stepDelta = steps * 0.25f
        val next = PrescriptionCalculator.stepSphere(settings, stepDelta, updateBase = true)
        val directionArrow = if (sign(stepDelta) > 0f) "▲" else "▼"

        return ScrollAdjustmentResult(
            updatedSettings = next,
            dynamicBoost = 0f,
            hudLabel = "$directionArrow ${next.prescription.formattedDiopterBadge()} • Font ${"%.2f".format(next.systemFontScale)}x • Zoom ${"%.2f".format(next.hardwareOpticalZoomScale)}x"
        )
    }

    private fun quantize(value: Float, step: Float): Float {
        return (value / step).roundToInt() * step
    }
}
