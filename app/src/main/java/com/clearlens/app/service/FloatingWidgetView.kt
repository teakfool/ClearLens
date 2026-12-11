package com.clearlens.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import com.clearlens.app.model.LensSettings
import kotlin.math.abs

/**
 * Translucent, draggable floating widget that remains subtly visible over all Android apps.
 *
 * - Tap to open/close the [FloatingMenuView] for instant on-the-fly prescription & filter adjustments.
 * - Drag to move anywhere along the screen edges; snaps cleanly to the nearest edge on release.
 */
@SuppressLint("ViewConstructor")
class FloatingWidgetView(
    context: Context,
    private val onTap: () -> Unit,
    private val onDragMove: (dx: Int, dy: Int) -> Unit,
    private val onDragEnd: () -> Unit
) : View(context) {

    private val density = resources.displayMetrics.density
    private val tapThresholdPx = 10f * density

    private var settings: LensSettings = LensSettings()
    private var isMenuOpen: Boolean = false

    private val pillRect = RectF()
    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.FILL
    }
    private val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2f * density
    }
    private val glassesPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        style = Paint.Style.STROKE
        strokeWidth = 2.1f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        textAlign = Paint.Align.CENTER
        textSize = 11f * density
        isFakeBoldText = true
    }

    private var downRawX = 0f
    private var downRawY = 0f
    private var lastRawX = 0f
    private var lastRawY = 0f
    private var isDragging = false

    fun updateState(newSettings: LensSettings, menuOpen: Boolean) {
        settings = newSettings
        isMenuOpen = menuOpen
        // Keep slightly higher visibility while menu is open; translucent while reading
        alpha = if (menuOpen) 0.94f else newSettings.widgetOpacity.coerceIn(0.20f, 0.95f)
        invalidate()
    }

    override fun onMeasure(widthMeasureSpec: Int, heightMeasureSpec: Int) {
        val w = (64f * density).toInt()
        val h = (64f * density).toInt()
        setMeasuredDimension(w, h)
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downRawX = event.rawX
                downRawY = event.rawY
                lastRawX = event.rawX
                lastRawY = event.rawY
                isDragging = false
                return true
            }

            MotionEvent.ACTION_MOVE -> {
                val totalDx = abs(event.rawX - downRawX)
                val totalDy = abs(event.rawY - downRawY)
                if (totalDx > tapThresholdPx || totalDy > tapThresholdPx) {
                    isDragging = true
                }
                if (isDragging) {
                    val dx = (event.rawX - lastRawX).toInt()
                    val dy = (event.rawY - lastRawY).toInt()
                    lastRawX = event.rawX
                    lastRawY = event.rawY
                    onDragMove(dx, dy)
                }
                return true
            }

            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> {
                if (!isDragging && event.actionMasked == MotionEvent.ACTION_UP) {
                    onTap()
                } else if (isDragging) {
                    onDragEnd()
                }
                isDragging = false
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        val pad = 3f * density

        pillRect.set(pad, pad, w - pad, h - pad)
        val radius = w / 2f

        val active = settings.isLensEnabled
        bgPaint.color = if (active) Color.argb(232, 11, 24, 40) else Color.argb(215, 22, 28, 38)
        borderPaint.color = when {
            isMenuOpen -> Color.rgb(45, 212, 191) // Teal glow when menu open
            active -> Color.rgb(56, 189, 248) // Cyan ring when lens active
            else -> Color.rgb(100, 116, 139) // Slate when paused
        }

        canvas.drawRoundRect(pillRect, radius, radius, bgPaint)
        canvas.drawRoundRect(pillRect, radius, radius, borderPaint)

        // Draw minimal optical eyeglasses icon
        val iconColor = if (active) Color.rgb(56, 189, 248) else Color.rgb(148, 163, 184)
        glassesPaint.color = iconColor
        val cy = h * 0.39f
        val lensR = 7.2f * density
        val leftCx = w * 0.34f
        val rightCx = w * 0.66f

        canvas.drawCircle(leftCx, cy, lensR, glassesPaint)
        canvas.drawCircle(rightCx, cy, lensR, glassesPaint)
        canvas.drawLine(leftCx + lensR, cy - 1f * density, rightCx - lensR, cy - 1f * density, glassesPaint)

        // Draw active diopter readout or OFF badge
        badgePaint.color = if (active) Color.rgb(248, 250, 252) else Color.rgb(148, 163, 184)
        val label = if (active) settings.prescription.formattedShortBadge() else "OFF"
        canvas.drawText(label, w / 2f, h * 0.77f, badgePaint)
    }
}
