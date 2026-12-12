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
import com.clearlens.app.model.ScrollRxMode
import kotlin.math.roundToInt

/**
 * Bottom-Anchored Floating Control Drawer styled in Crisp Light Blue & White
 * (automatically adapting to Dark Mode when selected).
 *
 * Gives instant on-the-fly control over:
 * - Master prescription diopter dial (`-6.00D` to `+4.50D`)
 * - Real Cross-App toggles: **System Font Scale**, **GPU Full-Screen Zoom**, and **Clarity Filter**
 * - Scroll-Rx behavior (`App Scroll`, `Focus Boost`, `Capsule Dial`)
 * - Live sliders for **System Font Size (`1.0x–2.0x`)** and **Full-Screen GPU Zoom (`1.0x–3.0x`)**
 */
@SuppressLint("ViewConstructor")
class FloatingMenuView(
    context: Context,
    private val isDarkTheme: Boolean,
    private val callbacks: Callbacks
) : FrameLayout(context) {

    interface Callbacks {
        fun onToggleEnabled(enabled: Boolean)
        fun onStepSphere(delta: Float)
        fun onSetSphere(diopters: Float)
        fun onToggleSystemFont(enabled: Boolean)
        fun onToggleGpuZoom(enabled: Boolean)
        fun onToggleColorFilter(enabled: Boolean)
        fun onSelectScrollMode(mode: ScrollRxMode)
        fun onFontScaleChanged(scale: Float)
        fun onGpuZoomChanged(scale: Float)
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

    private val fontToggleChip: TextView
    private val zoomToggleChip: TextView
    private val tintToggleChip: TextView

    private val scrollModeButtons = mutableMapOf<ScrollRxMode, TextView>()

    private val fontValueText: TextView
    private val fontSeekBar: SeekBar
    private val zoomValueText: TextView
    private val zoomSeekBar: SeekBar

    // Light Blue & White (or Deep Sapphire Dark) semantic colors
    private val skyPrimary = if (isDarkTheme) Color.rgb(56, 189, 248) else Color.rgb(14, 165, 233)
    private val skyDeep = if (isDarkTheme) Color.rgb(125, 211, 252) else Color.rgb(2, 132, 199)
    private val skySoft = if (isDarkTheme) Color.rgb(16, 48, 82) else Color.rgb(224, 242, 254)
    private val sheetBg = if (isDarkTheme) Color.argb(248, 12, 28, 48) else Color.argb(250, 255, 255, 255)
    private val surfaceSoft = if (isDarkTheme) Color.rgb(21, 42, 69) else Color.rgb(239, 246, 255)
    private val borderColor = if (isDarkTheme) Color.rgb(36, 68, 108) else Color.rgb(203, 226, 248)
    private val inkPrimary = if (isDarkTheme) Color.rgb(248, 250, 252) else Color.rgb(15, 23, 42)
    private val inkSecondary = if (isDarkTheme) Color.rgb(148, 163, 184) else Color.rgb(71, 85, 105)
    private val onPrimary = if (isDarkTheme) Color.rgb(4, 21, 37) else Color.WHITE

    init {
        val sheet = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(sheetBg, skyPrimary, 24f, 1.6f)
            setPadding(dp(16), dp(10), dp(16), dp(14))
        }

        // Top handle
        sheet.addView(View(context).apply {
            background = roundedBg(borderColor, borderColor, 99f, 0f)
            layoutParams = LinearLayout.LayoutParams(dp(42), dp(4)).apply {
                gravity = Gravity.CENTER_HORIZONTAL
                bottomMargin = dp(10)
            }
        })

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
            text = "ClearLens Controls"
            setTextColor(inkPrimary)
            textSize = 15.5f
            typeface = Typeface.DEFAULT_BOLD
        })
        titleWrap.addView(TextView(context).apply {
            text = "Real font scale, GPU zoom & clarity"
            setTextColor(inkSecondary)
            textSize = 11f
        })
        header.addView(titleWrap)

        diopterBadge = TextView(context).apply {
            text = "+2.00D"
            setTextColor(onPrimary)
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
            background = roundedBg(skyPrimary, skyPrimary, 99f, 0f)
            setPadding(dp(10), dp(5), dp(10), dp(5))
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT
            ).apply { marginEnd = dp(8) }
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
            background = roundedBg(surfaceSoft, borderColor, 11f, 1f)
            layoutParams = LinearLayout.LayoutParams(dp(32), dp(32)).apply { marginStart = dp(6) }
            setOnClickListener { callbacks.onDismissMenu() }
        }
        header.addView(closeBtn)
        sheet.addView(header)

        sheet.addView(spacer(10))

        // Prescription Dial Bar
        val dialBox = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(surfaceSoft, borderColor, 14f, 1f)
            setPadding(dp(8), dp(7), dp(8), dp(7))
        }
        dialBox.addView(stepPill("−0.25") { callbacks.onStepSphere(-0.25f) })
        diopterSeekBar = SeekBar(context).apply {
            max = 42
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(4)
                marginEnd = dp(4)
            }
            setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
                override fun onProgressChanged(sb: SeekBar?, progress: Int, fromUser: Boolean) {
                    if (fromUser && !isBinding) callbacks.onSetSphere(-6.00f + progress * 0.25f)
                }
                override fun onStartTrackingTouch(sb: SeekBar?) = Unit
                override fun onStopTrackingTouch(sb: SeekBar?) = Unit
            })
        }
        dialBox.addView(diopterSeekBar)
        dialBox.addView(stepPill("+0.25") { callbacks.onStepSphere(+0.25f) })
        sheet.addView(dialBox)

        sheet.addView(spacer(9))

        // Real Cross-App Optical Engine Toggles (System Font | GPU Zoom | Clarity Filter)
        val engineRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        fontToggleChip = toggleChip("Font Scale") {
            callbacks.onToggleSystemFont(fontToggleChip.tag != true)
        }
        zoomToggleChip = toggleChip("GPU Zoom") {
            callbacks.onToggleGpuZoom(zoomToggleChip.tag != true)
        }.apply { (layoutParams as LinearLayout.LayoutParams).marginStart = dp(6) }
        tintToggleChip = toggleChip("Clarity Veil") {
            callbacks.onToggleColorFilter(tintToggleChip.tag != true)
        }.apply { (layoutParams as LinearLayout.LayoutParams).marginStart = dp(6) }
        engineRow.addView(fontToggleChip)
        engineRow.addView(zoomToggleChip)
        engineRow.addView(tintToggleChip)
        sheet.addView(engineRow)

        sheet.addView(spacer(8))

        // Scroll-Rx Mode Row
        val modeRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        ScrollRxMode.entries.forEachIndexed { idx, mode ->
            val btn = TextView(context).apply {
                text = mode.shortName
                textSize = 11f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(6), dp(4), dp(6))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) marginStart = dp(6)
                }
                setOnClickListener { callbacks.onSelectScrollMode(mode) }
            }
            scrollModeButtons[mode] = btn
            modeRow.addView(btn)
        }
        sheet.addView(modeRow)

        sheet.addView(spacer(8))

        // Live Sliders for Real System Font Scale & Native GPU Optical Zoom
        val fontSlider = createCompactSlider("System Font Size (All Apps)", 100) { p ->
            callbacks.onFontScaleChanged(1.00f + p / 100f)
        }
        fontValueText = fontSlider.valueLabel
        fontSeekBar = fontSlider.seekBar
        sheet.addView(fontSlider.container)

        val zoomSlider = createCompactSlider("Full-Screen GPU Optical Zoom", 200) { p ->
            callbacks.onGpuZoomChanged(1.00f + p / 100f)
        }
        zoomValueText = zoomSlider.valueLabel
        zoomSeekBar = zoomSlider.seekBar
        sheet.addView(zoomSlider.container)

        sheet.addView(spacer(10))

        // Footer Action Bar
        val footer = LinearLayout(context).apply { orientation = LinearLayout.HORIZONTAL }
        val tuneBtn = footerButton("Scroll Tune", skyPrimary, onPrimary, skyPrimary) {
            callbacks.onEnterScrollTuneMode()
        }
        val appBtn = footerButton("Full App", skySoft, skyDeep, skyPrimary) {
            callbacks.onOpenFullSettings()
        }.apply { (layoutParams as LinearLayout.LayoutParams).marginStart = dp(6) }
        val stopBg = if (isDarkTheme) Color.rgb(66, 24, 34) else Color.rgb(254, 242, 242)
        val stopText = if (isDarkTheme) Color.rgb(251, 113, 133) else Color.rgb(220, 38, 38)
        val stopStroke = if (isDarkTheme) Color.rgb(190, 56, 78) else Color.rgb(252, 165, 165)
        val stopBtn = footerButton("Stop", stopBg, stopText, stopStroke) {
            callbacks.onStopOverlay()
        }.apply { (layoutParams as LinearLayout.LayoutParams).marginStart = dp(6) }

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
            diopterSeekBar.progress = ((settings.prescription.sphereDiopters + 6.00f) * 4f).roundToInt().coerceIn(0, 42)

            bindToggleChip(fontToggleChip, "Font ${"%.2f".format(settings.systemFontScale)}x", settings.systemFontScaleEnabled)
            bindToggleChip(zoomToggleChip, "Zoom ${"%.1f".format(settings.hardwareOpticalZoomScale)}x", settings.hardwareOpticalZoomEnabled)
            bindToggleChip(tintToggleChip, "Tint ${if (settings.colorFilterEnabled) "ON" else "OFF"}", settings.colorFilterEnabled)

            scrollModeButtons.forEach { (mode, btn) ->
                val selected = settings.scrollRxMode == mode
                btn.setTextColor(if (selected) onPrimary else inkPrimary)
                btn.background = if (selected) {
                    roundedBg(skyPrimary, skyPrimary, 10f, 1f)
                } else {
                    roundedBg(surfaceSoft, borderColor, 10f, 1f)
                }
            }

            fontValueText.text = "${"%.2f".format(settings.systemFontScale)}x"
            fontSeekBar.progress = ((settings.systemFontScale - 1.00f) * 100f).roundToInt().coerceIn(0, 100)

            zoomValueText.text = "${"%.2f".format(settings.hardwareOpticalZoomScale)}x"
            zoomSeekBar.progress = ((settings.hardwareOpticalZoomScale - 1.00f) * 100f).roundToInt().coerceIn(0, 200)
        } finally {
            isBinding = false
        }
    }

    private fun toggleChip(label: String, onClick: () -> Unit): TextView {
        return TextView(context).apply {
            text = label
            textSize = 11f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            setPadding(dp(4), dp(7), dp(4), dp(7))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { onClick() }
        }
    }

    private fun bindToggleChip(chip: TextView, label: String, active: Boolean) {
        chip.text = label
        chip.tag = active
        chip.setTextColor(if (active) skyDeep else inkSecondary)
        chip.background = if (active) {
            roundedBg(skySoft, skyPrimary, 10f, 1.3f)
        } else {
            roundedBg(surfaceSoft, borderColor, 10f, 0.9f)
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
            setTextColor(skyDeep)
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
            setTextColor(skyDeep)
            textSize = 12f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg(sheetBg, skyPrimary, 10f, 1.1f)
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
            if (strokeDp > 0f) setStroke((strokeDp * density).roundToInt(), strokeColor)
        }
    }

    private fun spacer(heightDp: Int): View {
        return View(context).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp))
        }
    }

    private fun dp(value: Int): Int = (value * density).roundToInt()
}
