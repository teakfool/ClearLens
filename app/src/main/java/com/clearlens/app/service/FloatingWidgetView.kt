package com.clearlens.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.os.Handler
import android.os.Looper
import android.view.HapticFeedbackConstants
import android.view.MotionEvent
import android.view.View
import com.clearlens.app.model.LensSettings
import kotlin.math.abs

/**
 * Redesigned ClearLens v2.0 translucent vertical Edge Optical Capsule (`42dp x 118dp`).
 *
 * Visual style: Frosted Warm Ivory & Deep Optical Emerald pill with Amber Gold scroll chevrons.
 *
 * Interactions:
 * - **Tap**: Opens/closes the bottom-anchored [FloatingMenuView] control drawer.
 * - **Vertical Slide / Scroll on the capsule**: Directly dials the full-screen filter prescription
 *   up (+0.25D) or down (−0.25D) in real time with subtle tactile feedback.
 * - **Long-Press + Drag**: Repositions the capsule anywhere along the left or right screen edge.
 */
@SuppressLint("ViewConstructor")
class FloatingWidgetView(
    context: Context,
    private val onTap: () -> Unit,
    private val onScrollDialDelta: (deltaY: Float) -> Unit,
    private val onScrollDialEnd: () -> Unit,
    private val onRepositionMove: (dx: Int, dy: Int) -> Unit,
    private val onRepositionEnd: () -> Unit
) : View(context) {

    private val density = resources.displayMetrics.density
    private val tapThresholdPx = 10f * density
    private val mainHandler = Handler(Looper.getMainLooper())

    private var settings: LensSettings = LensSettings()
    private var isDrawerOpen: Boolean = false
    private var isDialing: Boolean = false
    private var isRepositioning: Boolean = false

    private val capsuleRect = RectF()
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 1.8f * density
    }
    private val dotPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { style = Paint.Style.FILL }
    private val chevronPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 10f * density
        isFakeBoldText = true
    }
    private val powerTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 12.5f * density
        isFakeBoldText = true
    }
    private val unitTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 9f * density
        isFakeBoldText = true
    }
    private val railPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }

    private var downRawX = 0f
    private var downRawY = 0f
    private var lastRawX = 0f
    private var lastRawY = 0f
    private var movedBeyondTap = false

    private val longPressRunnable = Runnable {
        if (!movedBeyondTap) {
            isRepositioning = true
            performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            invalidate()
        }
    }

    fun updateState(newSettings: LensSettings, drawerOpen: Boolean) {
        settings = newSettings
        isDrawerOpen = drawerOpen
        alpha = when {
            drawerOpen || isDialing || isRepositioning -> 0.96f
            else -> newSettings.widgetOpacity.coerceIn(0.22f, 0.95f)
        }
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        setMeasuredDimension((42f * density).toInt(), (118f * density).toInt())
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downRawX = event.rawX
                downRawY = event.rawY
                lastRawX = event.rawX
                lastRawY = event.rawY
                movedBeyondTap = false
                isDialing = false
                isRepositioning = false
                mainHandler.postDelayed(longPressRunnable, 380L)
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val totalDx = abs(event.rawX - downRawX)
                val totalDy = abs(event.rawY - downRawY)
                if (totalDx > tapThresholdPx || totalDy > tapThresholdPx) {
                    movedBeyondTap = true
                    mainHandler.removeCallbacks(longPressRunnable)
                }

                val dx = event.rawX - lastRawX
                val dy = event.rawY - lastRawY
                lastRawX = event.rawX
                lastRawY = event.rawY

                if (isRepositioning) {
                    onRepositionMove(dx.toInt(), dy.toInt())
                } else if (movedBeyondTap) {
                    // Vertical scroll right on the capsule smoothly changes the prescription!
                    if (!isDialing) {
                        isDialing = true
                        alpha = 0.96f
                        invalidate()
                    }
                    onScrollDialDelta(dy)
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                mainHandler.removeCallbacks(longPressRunnable)
                when {
                    isRepositioning -> {
                        isRepositioning = false
                        onRepositionEnd()
                    }
                    isDialing -> {
                        isDialing = false
                        onScrollDialEnd()
                    }
                    !movedBeyondTap && event.actionMasked == MotionEvent.ACTION_UP -> {
                        onTap()
                    }
                }
                alpha = if (isDrawerOpen) 0.96f else settings.widgetOpacity.coerceIn(0.22f, 0.95f)
                invalidate()
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val pad = 2.2f * density
        val radius = 20f * density

        capsuleRect.set(pad, pad, w - pad, h - pad)

        val active = settings.isFilterEnabled
        bgPaint.color = when {
            isRepositioning -> Color.argb(245, 217, 119, 6) // Warm Gold when moving
            active -> Color.argb(238, 246, 243, 236) // Warm Linen Ivory
            else -> Color.argb(215, 224, 220, 212) // Muted Stone when paused
        }
        borderPaint.color = when {
            isDrawerOpen || isDialing -> Color.rgb(217, 119, 6) // Amber Gold active ring
            active -> Color.rgb(15, 110, 92) // Deep Optical Emerald
            else -> Color.rgb(120, 128, 124)
        }

        canvas.drawRoundRect(capsuleRect, radius, radius, bgPaint)
        canvas.drawRoundRect(capsuleRect, radius, radius, borderPaint)

        val cx = w / 2f

        // Top +D scroll chevron
        chevronPaint.color = if (active) Color.rgb(217, 119, 6) else Color.rgb(120, 128, 124)
        canvas.drawText("▲", cx, 19f * density, chevronPaint)

        // Emerald optical dot + micro dial ticks
        dotPaint.color = if (active) Color.rgb(15, 110, 92) else Color.rgb(130, 138, 134)
        canvas.drawCircle(cx, 31f * density, 3.6f * density, dotPaint)

        // Subtle miniature optical prescription level bar
        val barW = 16f * density
        val barH = 3f * density
        railPaint.color = Color.argb(55, 15, 110, 92)
        canvas.drawRoundRect(cx - barW / 2f, 41f * density, cx + barW / 2f, 41f * density + barH, barH, barH, railPaint)

        // Active diopter value
        powerTextPaint.color = if (isRepositioning) Color.WHITE else Color.rgb(23, 31, 30)
        val label = if (active) settings.prescription.formattedShortBadge() else "OFF"
        canvas.drawText(label, cx, 66f * density, powerTextPaint)

        unitTextPaint.color = if (isRepositioning) Color.rgb(255, 243, 214) else Color.rgb(15, 110, 92)
        canvas.drawText(if (active) "DIOPTER" else "PAUSED", cx, 78f * density, unitTextPaint)

        // Lower micro tick
        canvas.drawRoundRect(cx - barW / 2f, 88f * density, cx + barW / 2f, 88f * density + barH, barH, barH, railPaint)

        // Bottom −D scroll chevron
        canvas.drawText("▼", cx, h - 10f * density, chevronPaint)
    }
}
