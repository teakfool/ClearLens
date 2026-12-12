package com.clearlens.app.service

import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.View
import android.widget.FrameLayout
import android.widget.TextView
import kotlin.math.roundToInt

/**
 * Compact, touch-through top HUD pill styled in Optical Sky Blue & White (with Dark Mode sync)
 * that fades in briefly whenever scrolling or the edge capsule updates your prescription.
 */
class DiopterHudView(context: Context) : FrameLayout(context) {

    private val density = resources.displayMetrics.density
    private val labelView: TextView

    init {
        visibility = View.GONE
        alpha = 0f

        labelView = TextView(context).apply {
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(8), dp(16), dp(8))
        }
        applyTheme(isDark = false)
        addView(labelView, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
    }

    fun applyTheme(isDark: Boolean) {
        if (isDark) {
            labelView.setTextColor(Color.rgb(248, 250, 252))
            labelView.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 999f * density
                setColor(Color.argb(238, 15, 32, 54))
                setStroke((1.5f * density).roundToInt(), Color.rgb(56, 189, 248))
            }
        } else {
            labelView.setTextColor(Color.WHITE)
            labelView.background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 999f * density
                setColor(Color.argb(242, 2, 132, 199)) // Deep Cerulean Sky
                setStroke((1.5f * density).roundToInt(), Color.rgb(186, 230, 253))
            }
        }
    }

    fun showMessage(message: String) {
        if (message.isBlank()) return
        labelView.text = message
        animate().cancel()
        visibility = View.VISIBLE
        animate()
            .alpha(1f)
            .setDuration(140L)
            .start()
    }

    fun hideSmoothly() {
        animate().cancel()
        animate()
            .alpha(0f)
            .setDuration(260L)
            .withEndAction { visibility = View.GONE }
            .start()
    }

    private fun dp(value: Int): Int = (value * density).roundToInt()
}
