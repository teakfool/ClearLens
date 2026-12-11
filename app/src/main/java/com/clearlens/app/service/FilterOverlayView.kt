package com.clearlens.app.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.view.View
import com.clearlens.app.model.LensMode
import com.clearlens.app.model.LensSettings

/**
 * Full-screen, 100% touch-passthrough optical overlay view.
 *
 * Renders:
 * - In [LensMode.FULL_FILTER]: Optical color temperature / blue-light tint + anti-glare veil.
 * - In [LensMode.READING_APERTURE]: Pinhole-style reading focus strip with dimmed peripheral
 *   surround masks (reduces peripheral screen glare and crowding while keeping the active reading
 *   band crystal clear and touch-through).
 * - In [LensMode.MAGNIFIER_LOUPE]: Subtle ambient anti-glare veil beneath the live magnifying lens.
 */
class FilterOverlayView(context: Context) : View(context) {

    private var currentSettings: LensSettings = LensSettings()

    private val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val dimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val maskPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val guideLinePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 3f
        color = Color.argb(175, 56, 189, 248) // Optical Cyan hairline
    }

    fun updateSettings(settings: LensSettings) {
        currentSettings = settings
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = currentSettings
        if (!s.isLensEnabled) return

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        when (s.lensMode) {
            LensMode.FULL_FILTER -> {
                drawColorAndGlareFilter(canvas, w, h, s, intensityScale = 1f)
            }

            LensMode.READING_APERTURE -> {
                val bandHeight = (h * s.apertureHeightFraction.coerceIn(0.12f, 0.55f))
                val centerY = (h * s.apertureVerticalCenter.coerceIn(0.18f, 0.82f))
                val topEdge = (centerY - bandHeight / 2f).coerceIn(0f, h)
                val bottomEdge = (centerY + bandHeight / 2f).coerceIn(topEdge, h)

                // Dim peripheral zones to create the pinhole glare-reduction reading strip
                val maskAlpha = (s.apertureSurroundOpacity.coerceIn(0.15f, 0.90f) * 235f).toInt()
                maskPaint.color = Color.argb(maskAlpha, 4, 9, 16)
                canvas.drawRect(0f, 0f, w, topEdge, maskPaint)
                canvas.drawRect(0f, bottomEdge, w, h, maskPaint)

                // Apply soft optical tint inside the active reading aperture
                val tintAlpha = (s.tintIntensity.coerceIn(0f, 0.85f) * 125f).toInt()
                if (tintAlpha > 0) {
                    tintPaint.color = Color.argb(
                        tintAlpha,
                        s.colorPreset.tintRed,
                        s.colorPreset.tintGreen,
                        s.colorPreset.tintBlue
                    )
                    canvas.drawRect(0f, topEdge, w, bottomEdge, tintPaint)
                }

                // Crisp optical guide rails framing the reading zone
                canvas.drawLine(0f, topEdge, w, topEdge, guideLinePaint)
                canvas.drawLine(0f, bottomEdge, w, bottomEdge, guideLinePaint)
            }

            LensMode.MAGNIFIER_LOUPE -> {
                // Keep ambient screen light & comfortable without darkening the sampled content heavily
                drawColorAndGlareFilter(canvas, w, h, s, intensityScale = 0.35f)
            }
        }
    }

    private fun drawColorAndGlareFilter(
        canvas: Canvas,
        w: Float,
        h: Float,
        s: LensSettings,
        intensityScale: Float
    ) {
        val tintAlpha = (s.tintIntensity.coerceIn(0f, 0.85f) * 140f * intensityScale).toInt()
        if (tintAlpha > 0) {
            tintPaint.color = Color.argb(
                tintAlpha,
                s.colorPreset.tintRed,
                s.colorPreset.tintGreen,
                s.colorPreset.tintBlue
            )
            canvas.drawRect(0f, 0f, w, h, tintPaint)
        }

        val glareAlpha = (s.glareDimming.coerceIn(0f, 0.70f) * 175f * intensityScale).toInt()
        if (glareAlpha > 0) {
            dimPaint.color = Color.argb(glareAlpha, 0, 0, 0)
            canvas.drawRect(0f, 0f, w, h, dimPaint)
        }
    }
}
