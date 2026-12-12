package com.clearlens.app.service

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Color
import android.graphics.Typeface
import android.graphics.drawable.GradientDrawable
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OpticalFilterProfile
import com.clearlens.app.model.ScrollRxMode
import kotlin.math.roundToInt

/**
 * Redesigned ClearLens v2.0 Bottom-Anchored Floating Drawer Sheet.
 *
 * Uses the Warm Ivory & Deep Optical Emerald palette and anchors near the bottom of the display
 * so the upper ~60% of the active app stays open while the user adjusts their full-screen
 * prescription filter in real time.
 */
@SuppressLint("ViewConstructor")
class FloatingMenuView(
    context: Context,
    private val callbacks: Callbacks
) : FrameLayout(context) {

    interface Callbacks {
        fun onToggleEnabled(enabled: Boolean)
        fun onStepSphere(delta: Float)
        fun onSetSphere(diopters: Float)
        fun onSelectScrollMode(mode: ScrollRxMode)
        fun onSelectProfile(profile: OpticalFilterProfile)
        fun onTintChanged(value: Float)
        fun onVignetteChanged(value: Float)
        fun onEnterScrollTuneMode()
        fun onOpenFullSettings()
        fun onStopOverlay()
        fun onDismissMenu()
    }

    private val density = resources.displayMetrics.density
    private var isBinding = false

    private val diopterBadge: TextView
    private val enabledSwitch: Switch
    private val diopterSeekBar: SeekBar
    private val scrollModeButtons = mutableMapOf<ScrollRxMode, TextView>()
    private val profileSwatches = mutableMapOf<OpticalFilterProfile, LinearLayout>()
    private val tintValueText: TextView
    private val tintSeekBar: SeekBar
    private val vignetteValueText: TextView
    private val vignetteSeekBar: SeekBar

    private val emerald = Color.rgb(15, 110, 92)
    private val emeraldSoft = Color.rgb(225, 242, 236)
    private val ivorySurface = Color.argb(248, 250, 247, 240)
    private val cardSand = Color.rgb(241, 236, 224)
    private val borderSand = Color.rgb(218, 209, 190)
    private val inkPrimary = Color.rgb(23, 31, 30)
    private val inkSecondary = Color.rgb(91, 102, 98)
    private val amberGold = Color.rgb(200, 100, 40)

    init {
        val sheet = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(
                fillColor = ivorySurface,
                strokeColor = emerald,
                radiusDp = 24f,
                strokeDp = 1.6f
            )
            setPadding(dp(16), dp(10), dp(16), dp(14))
        }

        // Top sheet drag handle
        val handle = View(context).apply {
            background = roundedBg(borderSand, borderSand, 99f, 0f)
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(4)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(10)
            }
        }
        sheet.addView(handle)

        // Header Row
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleWrap = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleWrap.addView(TextView(context).apply {
            text = "ClearLens Full-Screen Filter"
            setTextColor(inkPrimary)
            textSize = 15.5f
            typeface = Typeface.DEFAULT_BOLD
        })
        titleWrap.addView(TextView(context).apply {
            text = "Slide dial or scroll app to adjust Rx"
            setTextColor(inkSecondary)
            textSize = 11.5f
        })
        header.addView(titleWrap)

        diopterBadge = TextView(context).apply {
            text = "+2.00D"
            setTextColor(Color.WHITE)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBg(emerald, emerald, 99f, 0f)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply {
                marginEnd = dp(8)
            }
        }
        header.addView(diopterBadge)

        enabledSwitch = Switch(context).apply {
            setOnCheckedChangeListener { _, checked ->
                if (!isBinding) callbacks.onToggleEnabled(checked)
            }
        }
        header.addView(enabledSwitch)

        val closeBtn = TextView(context).apply {
            text = "✕"
            setTextColor(inkSecondary)
            textSize = 15f
            gravity = Gravity.CENTER
            background = roundedBg(cardSand, borderSand, 11f, 1f)
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply {
                marginStart = dp(6)
            }
            setOnClickListener { callbacks.onDismissMenu() }
        }
        header.addView(closeBtn)
        sheet.addView(header)

        sheet.addView(spacer(10))

        // Tactile Prescription Dial Bar (−0.25D | Slider | +0.25D)
        val dialBox = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(cardSand, borderSand, 14f, 1f)
            setPadding(dp(8), dp(7), dp(8), dp(7))
        }
        val minusBtn = stepPill("−0.25") { callbacks.onStepSphere(-0.25f) }
        diopterSeekBar = SeekBar(context).apply {
            // 42 steps of 0.25D spanning -6.00D (0) to +4.50D (42)
            max = 42
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
            }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser && !isBinding) {
                        val sphere = -6.00f + progress * 0.25f
                        callbacks.onSetSphere(sphere)
                    }
                }
                override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                override fun onStopTrackingTouch(sb: SeekBar?) = Unit
            })
        }
        val plusBtn = stepPill("+0.25") { callbacks.onStepSphere(+0.25f) }
        dialBox.addView(minusBtn)
        dialBox.addView(diopterSeekBar)
        dialBox.addView(plusBtn)
        sheet.addView(dialBox)

        sheet.addView(spacer(9))

        // Scroll-Rx Mode Segmented Selector
        val modeRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        ScrollRxMode.entries.forEachIndexed { idx, mode ->
            val btn = TextView(context).apply {
                text = mode.shortName
                textSize = 11.5f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(7), dp(4), dp(7))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) marginStart = dp(6)
                }
                setOnClickListener { callbacks.onSelectScrollMode(mode) }
            }
            scrollModeButtons[mode] = btn
            modeRow.addView(btn)
        }
        sheet.addView(modeRow)

        sheet.addView(spacer(9))

        // Optical Filter Swatch Row (6 circular optical lens chips)
        val swatchRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        OpticalFilterProfile.entries.forEachIndexed { idx, profile ->
            val chip = LinearLayout(context).apply {
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(6), dp(4), dp(6))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) marginStart = dp(4)
                }
                setOnClickListener { callbacks.onSelectProfile(profile) }
            }
            val dot = View(context).apply {
                background = roundedBg(
                    Color.rgb(profile.tintRed, profile.tintGreen, profile.tintBlue),
                    Color.argb(120, 23, 31, 30),
                    99f,
                    1f
                )
                layoutParams = LinearLayout.LayoutParams(dp(20), dp(20))
            }
            val label = TextView(context).apply {
                text = profile.shortName
                textSize = 9.5f
                typeface = Typeface.DEFAULT_BOLD
                setTextColor(inkPrimary)
                gravity = Gravity.CENTER
                setPadding(0, dp(3), 0, 0)
            }
            chip.addView(dot)
            chip.addView(label)
            profileSwatches[profile] = chip
            swatchRow.addView(chip)
        }
        sheet.addView(swatchRow)

        sheet.addView(spacer(8))

        // Compact 2-Slider Row (Tint Depth & Focus Vignette)
        val tintRow = createCompactSlider("Filter Depth", 80) { p -> callbacks.onTintChanged(p / 100f) }
        tintValueText = tintRow.valueLabel
        tintSeekBar = tintRow.seekBar
        sheet.addView(tintRow.container)

        val vigRow = createCompactSlider("Anti-Glare Vignette", 80) { p -> callbacks.onVignetteChanged(p / 100f) }
        vignetteValueText = vigRow.valueLabel
        vignetteSeekBar = vigRow.seekBar
        sheet.addView(vigRow.container)

        sheet.addView(spacer(10))

        // Footer Action Bar (Scroll-to-Tune | Full App | Stop)
        val footer = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val tuneBtn = footerButton("Scroll Tune", emerald, Color.WHITE, emerald) {
            callbacks.onEnterScrollTuneMode()
        }
        val appBtn = footerButton("Full App", emeraldSoft, emerald, emerald) {
            callbacks.onOpenFullSettings()
        }.apply {
            (layoutParams as LinearLayout.LayoutParams).marginStart = dp(6)
        }
        val stopBtn = footerButton("Stop", Color.rgb(253, 236, 232), Color.rgb(185, 56, 36), Color.rgb(218, 120, 102)) {
            callbacks.onStopOverlay()
        }.apply {
            (layoutParams as LinearLayout.LayoutParams).marginStart = dp(6)
        }
        footer.addView(tuneBtn)
        footer.addView(appBtn)
        footer.addView(stopBtn)
        sheet.addView(footer)

        addView(sheet, LayoutParams(dp(356), ViewGroup.LayoutParams.WRAP_CONTENT))
    }

    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_OUTSIDE) {
            callbacks.onDismissMenu()
            return true
        }
        return super.onTouchEvent(event)
    }

    fun bind(settings: LensSettings) {
        isBinding = true
        try {
            enabledSwitch.isChecked = settings.isFilterEnabled
            diopterBadge.text = settings.prescription.formattedDiopterBadge()

            val progress = ((settings.prescription.sphereDiopters + 6.00f) * 4f).roundToInt().coerceIn(0, 42)
            diopterSeekBar.progress = progress

            scrollModeButtons.forEach { (mode, btn) ->
                val selected = settings.scrollRxMode == mode
                btn.setTextColor(if (selected) Color.WHITE else inkPrimary)
                btn.background = if (selected) {
                    roundedBg(emerald, emerald, 10f, 1f)
                } else {
                    roundedBg(cardSand, borderSand, 10f, 1f)
                }
            }

            profileSwatches.forEach { (profile, chip) ->
                val selected = settings.filterProfile == profile
                chip.background = if (selected) {
                    roundedBg(emeraldSoft, emerald, 12f, 1.4f)
                } else {
                    roundedBg(cardSand, borderSand, 12f, 0.8f)
                }
            }

            tintValueText.text = "${(settings.tintIntensity * 100).roundToInt()}%"
            tintSeekBar.progress = (settings.tintIntensity * 100).roundToInt().coerceIn(0, 80)

            vignetteValueText.text = "${(settings.peripheralVignette * 100).roundToInt()}%"
            vignetteSeekBar.progress = (settings.peripheralVignette * 100).roundToInt().coerceIn(0, 80)
        } finally {
            isBinding = false
        }
    }

    private data class SliderHolder(
        val container: LinearLayout,
        val valueLabel: TextView,
        val seekBar: SeekBar
    )

    private fun createCompactSlider(title: String, max: Int, onChange: (Int) -> Unit): SliderHolder {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(2), 0, dp(2))
        }
        val row = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        row.addView(TextView(context).apply {
            text = title
            setTextColor(inkPrimary)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        })
        val valueLabel = TextView(context).apply {
            text = ""
            setTextColor(amberGold)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
        }
        row.addView(valueLabel)
        container.addView(row)

        val seekBar = SeekBar(context).apply {
            this.max = max
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser && !isBinding) onChange(progress)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                override fun onStopTrackingTouch(sb: SeekBar?) = Unit
            })
        }
        container.addView(seekBar)
        return SliderHolder(container, valueLabel, seekBar)
    }

    private fun stepPill(label: String, onClick: () -> Unit): TextView {
        return TextView(context).apply {
            text = label
            setTextColor(emerald)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg(Color.WHITE, emerald, 10f, 1.1f)
            setPadding(dp(10), dp(7), dp(10), dp(7))
            setOnClickListener { onClick() }
        }
    }

    private fun footerButton(
        label: String,
        fillColor: Int,
        textColor: Int,
        strokeColor: Int,
        onClick: () -> Unit
    ): TextView {
        return TextView(context).apply {
            text = label
            setTextColor(textColor)
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg(fillColor, strokeColor, 12f, 1.1f)
            setPadding(dp(8), dp(10), dp(8), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun roundedBg(fillColor: Int, strokeColor: Int, radiusDp: Float, strokeDp: Float): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusDp * density
            setColor(fillColor)
            if (strokeDp > 0f) {
                setStroke((strokeDp * density).roundToInt(), strokeColor)
            }
        }
    }

    private fun spacer(heightDp: Int): View {
        return View(context).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp))
        }
    }

    private fun dp(value: Int): Int = (value * density).roundToInt()
}
