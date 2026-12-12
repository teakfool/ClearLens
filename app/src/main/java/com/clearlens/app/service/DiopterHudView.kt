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
 * Compact, touch-through top HUD pill that fades in briefly whenever scrolling or the
 * edge capsule shifts the active full-screen optical prescription.
 */
class DiopterHudView(context: Context) : FrameLayout(context) {

    private val density = resources.displayMetrics.density
    private val labelView: TextView

    init {
        visibility = View.GONE
        alpha = 0f

        labelView = TextView(context).apply {
            setTextColor(Color.rgb(246, 243, 236)) // Warm Ivory ink
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(16), dp(8), dp(16), dp(8))
            background = GradientDrawable().apply {
                shape = GradientDrawable.RECTANGLE
                cornerRadius = 999f * density
                setColor(Color.argb(232, 15, 110, 92)) // Deep Optical Emerald
                setStroke((1.5f * density).roundToInt(), Color.rgb(245, 185, 66)) // Amber Gold rim
            }
        }
        addView(labelView, LayoutParams(LayoutParams.WRAP_CONTENT, LayoutParams.WRAP_CONTENT))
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
