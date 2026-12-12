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
 * Full-screen, edge-to-edge, 100% touch-through optical clarity & glare filter overlay.
 *
 * Works alongside real system-wide font scaling (`SystemFontScaleManager`) and native GPU
 * full-screen display magnification (`ClearLensScrollService`) — and can be set to Crystal Clear
 * or toggled off completely if the user wants pure font/zoom enlargement with zero color tint.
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
        color = Color.argb(115, 14, 165, 233) // Optical Sky Blue
    }

    fun updateState(settings: LensSettings, scrollBoost: Float) {
        currentSettings = settings
        dynamicScrollBoost = scrollBoost
        invalidate()
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val s = currentSettings
        if (!s.isFilterEnabled || !s.colorFilterEnabled) return

        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val state = PrescriptionCalculator.computeRenderState(s, dynamicScrollBoost)

        val tintAlphaInt = (state.tintAlpha * 255f).toInt().coerceIn(0, 140)
        if (tintAlphaInt > 2) {
            tintPaint.color = Color.argb(tintAlphaInt, state.tintRed, state.tintGreen, state.tintBlue)
            canvas.drawRect(0f, 0f, w, h, tintPaint)
        }

        val glareAlphaInt = (state.glareAlpha * 255f).toInt().coerceIn(0, 130)
        if (glareAlphaInt > 2) {
            glarePaint.color = Color.argb(glareAlphaInt, 8, 18, 32)
            canvas.drawRect(0f, 0f, w, h, glarePaint)
        }

        val vignetteAlphaInt = (state.vignetteAlpha * 255f).toInt().coerceIn(0, 150)
        if (vignetteAlphaInt > 4) {
            val cx = w * 0.5f
            val cy = h * 0.48f
            val outerRadius = hypot(w * 0.58f, h * 0.58f)
            val innerStop = state.vignetteInnerRadiusFraction.coerceIn(0.45f, 0.85f)
            vignettePaint.shader = RadialGradient(
                cx,
                cy,
                outerRadius,
                intArrayOf(
                    Color.TRANSPARENT,
                    Color.argb((vignetteAlphaInt * 0.20f).toInt(), 8, 22, 38),
                    Color.argb(vignetteAlphaInt, 6, 16, 30)
                ),
                floatArrayOf(0f, innerStop, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, vignettePaint)
        }

        val astigAlphaInt = (state.astigmatismSweepAlpha * 255f).toInt().coerceIn(0, 55)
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
                    Color.argb(astigAlphaInt, 14, 165, 233),
                    Color.TRANSPARENT,
                    Color.argb(astigAlphaInt, 14, 165, 233)
                ),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
            canvas.drawRect(0f, 0f, w, h, astigPaint)
        }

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
