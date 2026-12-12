package com.clearlens.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import com.clearlens.app.model.LensSettings
import kotlin.math.roundToInt

/**
 * Optional 1-tap full-screen "Scroll-to-Tune" gesture capture sheet styled in Sky Blue & White
 * (or Deep Sapphire Dark Mode). Swiping up/down anywhere sweeps prescription, GPU zoom, and font scale live.
 */
@SuppressLint("ViewConstructor")
class ScrollTuneOverlayView(
    context: Context,
    private val onVerticalScrollDelta: (deltaY: Float) -> Unit,
    private val onLockAndClose: () -> Unit
) : FrameLayout(context) {

    private val density = resources.displayMetrics.density
    private val banner: LinearLayout
    private val kickerText: TextView
    private val diopterText: TextView
    private val subtitleText: TextView
    private val lockBtn: TextView
    private var lastRawY = 0f

    init {
        setBackgroundColor(Color.argb(16, 14, 165, 233))

        banner = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(22), dp(15), dp(22), dp(15))
        }

        kickerText = TextView(context).apply {
            text = "SCROLL ANYWHERE TO TUNE RX"
            textSize = 10.5f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.08f
        }
        banner.addView(kickerText)

        diopterText = TextView(context).apply {
            text = "+2.00D"
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(2), 0, dp(2))
        }
        banner.addView(diopterText)

        subtitleText = TextView(context).apply {
            text = "Font 1.45x • Zoom 1.40x • Swipe ↑ +D / ↓ −D"
            textSize = 12f
        }
        banner.addView(subtitleText)

        lockBtn = TextView(context).apply {
            text = "Lock & Resume Browsing"
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(20), dp(10), dp(20), dp(10))
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(11)
            }
            setOnClickListener { onLockAndClose() }
        }
        banner.addView(lockBtn)

        applyTheme(isDark = false)

        val lp = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(52)
        }
        addView(banner, lp)
    }

    fun applyTheme(isDark: Boolean) {
        if (isDark) {
            banner.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f * density
                setColor(Color.argb(245, 11, 27, 48))
                setStroke((1.6f * density).roundToInt(), Color.rgb(56, 189, 248))
            }
            kickerText.setTextColor(Color.rgb(56, 189, 248))
            diopterText.setTextColor(Color.rgb(248, 250, 252))
            subtitleText.setTextColor(Color.rgb(186, 230, 253))
            lockBtn.setTextColor(Color.rgb(4, 21, 37))
            lockBtn.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 999f * density
                setColor(Color.rgb(56, 189, 248))
            }
        } else {
            banner.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 24f * density
                setColor(Color.argb(248, 255, 255, 255))
                setStroke((1.8f * density).roundToInt(), Color.rgb(14, 165, 233))
            }
            kickerText.setTextColor(Color.rgb(2, 132, 199))
            diopterText.setTextColor(Color.rgb(15, 23, 42))
            subtitleText.setTextColor(Color.rgb(71, 85, 105))
            lockBtn.setTextColor(Color.WHITE)
            lockBtn.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 999f * density
                setColor(Color.rgb(14, 165, 233))
            }
        }
    }

    fun bind(settings: LensSettings) {
        diopterText.text = settings.prescription.formattedDiopterBadge()
        subtitleText.text = "Font ${"%.2f".format(settings.systemFontScale)}x • Zoom ${"%.2f".format(settings.hardwareOpticalZoomScale)}x • Swipe ↑ +D / ↓ −D"
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        when (event.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                lastRawY = event.rawY
                return true
            }
            MotionEvent.ACTION_MOVE -> {
                val dy = event.rawY - lastRawY
                lastRawY = event.rawY
                onVerticalScrollDelta(dy)
                return true
            }
        }
        return super.onTouchEvent(event)
    }

    private fun dp(value: Int): Int = (value * density).roundToInt()
}
