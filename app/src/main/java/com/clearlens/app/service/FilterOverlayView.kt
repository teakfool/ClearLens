package com.clearlens.app.service

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.view.View
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.LensSettings
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

/**
 * Full-screen, edge-to-edge, 100% touch-through optical prescription filter overlay.
 *
 * Covers the entire display without intercepting touches so users can freely scroll and interact
 * with any app while ClearLens continuously modulates:
 * 1. Prescription-coupled spectral warmth / blue-light tint across the entire screen.
 * 2. Full-screen anti-glare luminance attenuation.
 * 3. Radial peripheral focus vignette (softly reduces peripheral glare to aid center clarity).
 * 4. Subtle directional astigmatism gradient aligned to the user's Cylinder Axis.
 */
class FilterOverlayView(context: Context) : View(context) {

    private var currentSettings: LensSettings = LensSettings()
    private var dynamicScrollBoost: Float = 0f

    private val tintPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val glarePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val astigPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val guidePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * resources.displayMetrics.density
        color = Color.argb(95, 15, 110, 92)
    }

    fun updateState(settings: LensSettings, scrollBoost: Float) {
        currentSettings = settings
        dynamicScrollBoost = scrollBoost
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = currentSettings
        if (!s.isFilterEnabled) return

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val state = PrescriptionCalculator.computeRenderState(s, dynamicScrollBoost)

        // 1. Full-screen diopter-coupled optical tint layer
        val tintAlphaInt = (state.tintAlpha * 255f).toInt().coerceIn(0, 160)
        if (tintAlphaInt > 0) {
            tintPaint.color = Color.argb(tintAlphaInt, state.tintRed, state.tintGreen, state.tintBlue)
            canvas.drawRect(0f, 0f, w, h, tintPaint)
        }

        // 2. Full-screen anti-glare luminance attenuation
        val glareAlphaInt = (state.glareAlpha * 255f).toInt().coerceIn(0, 155)
        if (glareAlphaInt > 0) {
            glarePaint.color = Color.argb(glareAlphaInt, 10, 16, 15)
            canvas.drawRect(0f, 0f, w, h, glarePaint)
        }

        // 3. Radial optical focus vignette across the full screen (reduces peripheral glare)
        val vignetteAlphaInt = (state.vignetteAlpha * 255f).toInt().coerceIn(0, 185)
        if (vignetteAlphaInt > 4) {
            val cx = w * 0.5f
            val cy = h * 0.48f
            val outerRadius = hypot(w * 0.58f, h * 0.58f)
            val innerStop = state.vignetteInnerRadiusFraction.coerceIn(0.35f, 0.85f)
            vignettePaint.shader = RadialGradient(
                cx,
                cy,
                outerRadius,
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.argb((vignetteAlphaInt * 0.25f).toInt(), 12, 22, 20),
                    Color.argb(vignetteAlphaInt, 8, 16, 14)
                ),
                floatArrayOf(0f, innerStop, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, vignettePaint)
        }

        // 4. Subtle astigmatism meridian sweep aligned to Cylinder Axis
        val astigAlphaInt = (state.astigmatismSweepAlpha * 255f).toInt().coerceIn(0, 70)
        if (astigAlphaInt > 2) {
            val rad = Math.toRadians(state.axisDegrees.toDouble())
            val dx = (cos(rad) * w * 0.5f).toFloat()
            val dy = (sin(rad) * h * 0.5f).toFloat()
            val cx = w * 0.5f
            val cy = h * 0.5f
            astigPaint.shader = LinearGradient(
                cx - dx,
                cy - dy,
                cx + dx,
                cy + dy,
                intArrayOf(
                    Color.argb(astigAlphaInt, 15, 110, 92),
                    Color.TRANSPARENT,
                    Color.argb(astigAlphaInt, 15, 110, 92)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, astigPaint)
        }

        // Optional subtle optical meridian tick indicators along screen border
        if (s.astigmatismAxisGuide) {
            val tick = 14f * resources.displayMetrics.density
            val cx = w * 0.5f
            val cy = h * 0.5f
            val rad = Math.toRadians(state.axisDegrees.toDouble())
            val ux = cos(rad).toFloat()
            val uy = sin(rad).toFloat()
            val edgeDist = minOf(w, h) * 0.44f
            canvas.drawLine(
                cx + ux * (edgeDist - tick),
                cy + uy * (edgeDist - tick),
                cx + ux * edgeDist,
                cy + uy * edgeDist,
                guidePaint
            )
            canvas.drawLine(
                cx - ux * (edgeDist - tick),
                cy - uy * (edgeDist - tick),
                cx - ux * edgeDist,
                cy - uy * edgeDist,
                guidePaint
            )
        }
    }
}
