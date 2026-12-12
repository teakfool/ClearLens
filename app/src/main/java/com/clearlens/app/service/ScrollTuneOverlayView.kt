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
 * Optional 1-tap full-screen "Scroll-to-Tune" gesture capture sheet.
 *
 * Lets the user scroll up/down anywhere on screen over their current reading app to sweep
 * the full-screen filter prescription from -6.00D to +4.50D in real time (even without enabling
 * Accessibility scroll sync), then tap "Lock Prescription" to return to normal touch-through scrolling.
 */
@SuppressLint("ViewConstructor")
class ScrollTuneOverlayView(
    context: Context,
    private val onVerticalScrollDelta: (deltaY: Float) -> Unit,
    private val onLockAndClose: () -> Unit
) : FrameLayout(context) {

    private val density = resources.displayMetrics.density
    private val diopterText: TextView
    private val subtitleText: TextView
    private var lastRawY = 0f

    init {
        setBackgroundColor(Color.argb(18, 15, 110, 92))

        val banner = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_HORIZONTAL
            setPadding(dp(20), dp(14), dp(20), dp(14))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 22f * density
                setColor(Color.argb(242, 26, 33, 32)) // Deep Charcoal Espresso
                setStroke((1.5f * density).roundToInt(), Color.rgb(245, 185, 66))
            }
        }

        banner.addView(TextView(context).apply {
            text = "SCROLL ANYWHERE TO TUNE RX"
            setTextColor(Color.rgb(245, 185, 66))
            textSize = 10.5f
            typeface = Typeface.DEFAULT_BOLD
            letterSpacing = 0.08f
        })

        diopterText = TextView(context).apply {
            text = "+2.00D"
            setTextColor(Color.rgb(246, 243, 236))
            textSize = 30f
            typeface = Typeface.DEFAULT_BOLD
            setPadding(0, dp(2), 0, dp(2))
        }
        banner.addView(diopterText)

        subtitleText = TextView(context).apply {
            text = "Swipe up for +D • Swipe down for −D"
            setTextColor(Color.rgb(184, 214, 206))
            textSize = 12f
        }
        banner.addView(subtitleText)

        val lockBtn = TextView(context).apply {
            text = "Lock & Resume App"
            setTextColor(Color.rgb(246, 243, 236))
            textSize = 13.5f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(18), dp(10), dp(18), dp(10))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 999f * density
                setColor(Color.rgb(15, 110, 92))
            }
            layoutParams = LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.WRAP_CONTENT,
                LinearLayout.LayoutParams.WRAP_CONTENT
            ).apply {
                topMargin = dp(10)
            }
            setOnClickListener { onLockAndClose() }
        }
        banner.addView(lockBtn)

        val lp = LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            bottomMargin = dp(52)
        }
        addView(banner, lp)
    }

    fun bind(settings: LensSettings) {
        diopterText.text = settings.prescription.formattedDiopterBadge()
        subtitleText.text = "${settings.filterProfile.displayName} • Swipe ↑ +D / ↓ −D"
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
