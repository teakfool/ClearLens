package com.clearlens.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.view.MotionEvent
import android.view.View
import com.clearlens.app.model.LensSettings

/**
 * Draggable Optical Reading Lens window displaying real-time magnified, edge-sharpened,
 * and astigmatism-compensated text from the reading zone directly underneath it.
 */
@SuppressLint("ViewConstructor")
class MagnifierLoupeView(
    context: Context,
    private val onDragDelta: (dx: Int, dy: Int) -> Unit
) : View(context) {

    private val density = resources.displayMetrics.density
    private var currentBitmap: Bitmap? = null
    private var settings: LensSettings = LensSettings()

    private val clipPath = Path()
    private val outerRect = RectF()
    private val lensRect = RectF()

    private val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(242, 10, 20, 34)
        style = Paint.Style.FILL
    }
    private val rimPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(230, 56, 189, 248)
        style = Paint.Style.STROKE
        strokeWidth = 2.4f * density
    }
    private val gripPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(140, 226, 232, 240)
        style = Paint.Style.FILL
    }
    private val badgeBgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(195, 7, 14, 24)
        style = Paint.Style.FILL
    }
    private val badgeTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(56, 189, 248)
        textSize = 11.5f * density
        isFakeBoldText = true
    }
    private val hintTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.rgb(148, 163, 184)
        textSize = 13f * density
        textAlign = Paint.Align.CENTER
    }
    private val bitmapPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

    private var lastRawX = 0f
    private var lastRawY = 0f

    fun updateFrame(bitmap: Bitmap) {
        val old = currentBitmap
        currentBitmap = bitmap
        old?.recycle()
        invalidate()
    }

    fun updateSettings(newSettings: LensSettings) {
        settings = newSettings
        invalidate()
    }

    fun releaseBitmap() {
        currentBitmap?.recycle()
        currentBitmap = null
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastRawX = event.rawX
                lastRawY = event.rawY
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dx = (event.rawX - lastRawX).toInt()
                val dy = (event.rawY - lastRawY).toInt()
                lastRawX = event.rawX
                lastRawY = event.rawY
                onDragDelta(dx, dy)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val cornerRadius = 22f * density
        val headerHeight = 26f * density
        val pad = 3f * density

        outerRect.set(pad, pad, w - pad, h - pad)
        canvas.drawRoundRect(outerRect, cornerRadius, cornerRadius, bgPaint)

        // Draw top drag handle grip
        val gripW = 44f * density
        val gripH = 4f * density
        canvas.drawRoundRect(
            (w - gripW) / 2f,
            10f * density,
            (w + gripW) / 2f,
            10f * density + gripH,
            gripH,
            gripH,
            gripPaint
        )

        // Draw magnified optical viewport
        lensRect.set(pad + 4f * density, headerHeight, w - pad - 4f * density, h - pad - 4f * density)
        clipPath.reset()
        clipPath.addRoundRect(lensRect, cornerRadius - 4f * density, cornerRadius - 4f * density, Path.Direction.CW)

        canvas.save()
        canvas.clipPath(clipPath)

        val bmp = currentBitmap
        if (bmp != null && !bmp.isRecycled) {
            canvas.drawBitmap(bmp, null, lensRect, bitmapPaint)
        } else {
            canvas.drawColor(Color.rgb(15, 27, 45))
            canvas.drawText(
                "Align cyan reading box below over text",
                w / 2f,
                lensRect.centerY() + 4f * density,
                hintTextPaint
            )
        }
        canvas.restore()

        // Optical glass border
        canvas.drawRoundRect(outerRect, cornerRadius, cornerRadius, rimPaint)

        // Subtle live badge (top-right inside header)
        val label = "${settings.prescription.formattedShortBadge()} • ${"%.1f".format(settings.magnification)}x"
        val labelW = badgeTextPaint.measureText(label)
        val pillRight = w - 12f * density
        val pillLeft = pillRight - labelW - 14f * density
        canvas.drawRoundRect(
            pillLeft,
            5f * density,
            pillRight,
            22f * density,
            8f * density,
            8f * density,
            badgeBgPaint
        )
        canvas.drawText(label, pillLeft + 7f * density, 17.5f * density, badgeTextPaint)
    }
}

/**
 * Lightweight, 100% touch-through corner-bracket indicator showing the exact screen region
 * currently being magnified into [MagnifierLoupeView] above it.
 */
class TargetReticleView(context: Context) : View(context) {

    private val density = resources.displayMetrics.density
    private val bracketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(195, 45, 212, 191) // Optical Teal
        style = Paint.Style.STROKE
        strokeWidth = 2.5f * density
        strokeCap = Paint.Cap.ROUND
    }
    private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(18, 56, 189, 248)
        style = Paint.Style.FILL
    }
    private val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.argb(210, 45, 212, 191)
        textSize = 10f * density
        isFakeBoldText = true
    }

    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w = width.toFloat()
        val h = height.toFloat()
        if (w <= 0f || h <= 0f) return

        val inset = 2f * density
        val corner = 16f * density
        canvas.drawRect(inset, inset, w - inset, h - inset, fillPaint)

        // Four optical viewfinder corner brackets
        // Top-left
        canvas.drawLine(inset, inset, inset + corner, inset, bracketPaint)
        canvas.drawLine(inset, inset, inset, inset + corner, bracketPaint)
        // Top-right
        canvas.drawLine(w - inset, inset, w - inset - corner, inset, bracketPaint)
        canvas.drawLine(w - inset, inset, w - inset, inset + corner, bracketPaint)
        // Bottom-left
        canvas.drawLine(inset, h - inset, inset + corner, h - inset, bracketPaint)
        canvas.drawLine(inset, h - inset, inset, h - inset - corner, bracketPaint)
        // Bottom-right
        canvas.drawLine(w - inset, h - inset, w - inset - corner, h - inset, bracketPaint)
        canvas.drawLine(w - inset, h - inset, w - inset, h - inset - corner, bracketPaint)

        canvas.drawText("READING ZONE (SCROLL THROUGH)", 10f * density, 14f * density, labelPaint)
    }

    fun getScreenRect(locationX: Int, locationY: Int): Rect {
        return Rect(locationX, locationY, locationX + width, locationY + height)
    }
}
