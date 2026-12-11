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
import android.widget.ScrollView
import android.widget.SeekBar
import android.widget.Switch
import android.widget.TextView
import com.clearlens.app.model.BuiltInPresets
import com.clearlens.app.model.LensMode
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.VisionPreset
import kotlin.math.roundToInt

/**
 * Floating on-the-fly adjustment menu anchored over any active Android app when the user
 * taps the transparent [FloatingWidgetView].
 *
 * Built programmatically with crisp rounded Material-dark cards so it renders reliably inside
 * [android.view.WindowManager] without Activity theme dependencies.
 */
@SuppressLint("ViewConstructor")
class FloatingMenuView(
    context: Context,
    private val callbacks: Callbacks
) : FrameLayout(context) {

    interface Callbacks {
        fun onToggleEnabled(enabled: Boolean)
        fun onStepSphere(delta: Float)
        fun onSelectMode(mode: LensMode)
        fun onSelectPreset(preset: VisionPreset)
        fun onMagnificationChanged(value: Float)
        fun onSharpeningChanged(value: Float)
        fun onContrastChanged(value: Float)
        fun onTintChanged(value: Float)
        fun onGlareChanged(value: Float)
        fun onAperturePositionChanged(value: Float)
        fun onOpenFullSettings()
        fun onStopOverlay()
        fun onDismissMenu()
    }

    private val density = resources.displayMetrics.density
    private var isBinding = false

    private val diopterValueText: TextView
    private val enabledSwitch: Switch
    private val modeButtons = mutableMapOf<LensMode, TextView>()
    private val presetButtons = mutableMapOf<String, TextView>()

    private val magValueText: TextView
    private val magSeekBar: SeekBar
    private val sharpValueText: TextView
    private val sharpSeekBar: SeekBar
    private val contrastValueText: TextView
    private val contrastSeekBar: SeekBar
    private val tintValueText: TextView
    private val tintSeekBar: SeekBar
    private val glareValueText: TextView
    private val glareSeekBar: SeekBar
    private val aperturePosContainer: LinearLayout
    private val aperturePosValueText: TextView
    private val aperturePosSeekBar: SeekBar

    init {
        val card = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            background = roundedBg(
                fillColor = Color.argb(244, 11, 22, 36),
                strokeColor = Color.argb(180, 56, 189, 248),
                radiusDp = 22f,
                strokeDp = 1.4f
            )
            setPadding(dp(16), dp(14), dp(16), dp(14))
        }

        // --- Header Row ---
        val header = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleCol = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        titleCol.addView(TextView(context).apply {
            text = "ClearLens Quick Adjust"
            setTextColor(Color.rgb(248, 250, 252))
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
        })
        titleCol.addView(TextView(context).apply {
            text = "Live prescription & filter controls"
            setTextColor(Color.rgb(148, 163, 184))
            textSize = 11.5f
        })
        header.addView(titleCol)

        enabledSwitch = Switch(context).apply {
            setOnCheckedChangeListener { _, checked ->
                if (!isBinding) callbacks.onToggleEnabled(checked)
            }
        }
        header.addView(enabledSwitch)

        val closeBtn = TextView(context).apply {
            text = "✕"
            setTextColor(Color.rgb(148, 163, 184))
            textSize = 16f
            gravity = Gravity.CENTER
            background = roundedBg(Color.rgb(22, 38, 62), Color.rgb(36, 59, 90), 12f, 1f)
            layoutParams = LinearLayout.LayoutParams(dp(34), dp(34)).apply {
                marginStart = dp(8)
            }
            setOnClickListener { callbacks.onDismissMenu() }
        }
        header.addView(closeBtn)
        card.addView(header)

        card.addView(spacer(10))

        // --- Diopter Prescription Quick Stepper ---
        val rxRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
            background = roundedBg(Color.rgb(18, 34, 56), Color.rgb(36, 59, 90), 14f, 1f)
            setPadding(dp(10), dp(8), dp(10), dp(8))
        }
        val minusBtn = pillButton("− 0.25D", Color.rgb(15, 27, 45), Color.rgb(248, 250, 252)) {
            callbacks.onStepSphere(-0.25f)
        }
        diopterValueText = TextView(context).apply {
            text = "+1.75D"
            setTextColor(Color.rgb(56, 189, 248))
            textSize = 20f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val plusBtn = pillButton("+ 0.25D", Color.rgb(15, 27, 45), Color.rgb(248, 250, 252)) {
            callbacks.onStepSphere(+0.25f)
        }
        rxRow.addView(minusBtn)
        rxRow.addView(diopterValueText)
        rxRow.addView(plusBtn)
        card.addView(rxRow)

        card.addView(spacer(10))

        // --- Mode Selector Row ---
        val modeRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
        }
        LensMode.entries.forEachIndexed { idx, mode ->
            val btn = TextView(context).apply {
                text = mode.shortName
                textSize = 12.5f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(6), dp(8), dp(6), dp(8))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) marginStart = dp(6)
                }
                setOnClickListener { callbacks.onSelectMode(mode) }
            }
            modeButtons[mode] = btn
            modeRow.addView(btn)
        }
        card.addView(modeRow)

        card.addView(spacer(8))

        // --- Quick Presets Row ---
        val quickPresets = listOf("reader_light", "reader_standard", "reader_strong", "night_read")
        val presetRow = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        quickPresets.forEachIndexed { idx, id ->
            val preset = BuiltInPresets.all.first { it.id == id }
            val shortLabel = when (id) {
                "reader_light" -> "+1.25"
                "reader_standard" -> "+2.00"
                "reader_strong" -> "+3.00"
                else -> "Night"
            }
            val btn = TextView(context).apply {
                text = shortLabel
                textSize = 11.5f
                typeface = Typeface.DEFAULT_BOLD
                gravity = Gravity.CENTER
                setPadding(dp(4), dp(6), dp(4), dp(6))
                layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                    if (idx > 0) marginStart = dp(6)
                }
                setOnClickListener { callbacks.onSelectPreset(preset) }
            }
            presetButtons[id] = btn
            presetRow.addView(btn)
        }
        card.addView(presetRow)

        card.addView(spacer(10))

        // --- Scrollable Live Sliders ---
        val slidersHost = LinearLayout(context).apply { orientation = LinearLayout.VERTICAL }

        val magSlider = createSliderRow("Magnification", 300) { progress ->
            val value = 1.0f + (progress / 100f)
            callbacks.onMagnificationChanged(value)
        }
        magValueText = magSlider.valueLabel
        magSeekBar = magSlider.seekBar
        slidersHost.addView(magSlider.container)

        val sharpSlider = createSliderRow("Edge Sharpening", 100) { progress ->
            callbacks.onSharpeningChanged(progress / 100f)
        }
        sharpValueText = sharpSlider.valueLabel
        sharpSeekBar = sharpSlider.seekBar
        slidersHost.addView(sharpSlider.container)

        val contrastSlider = createSliderRow("Contrast Boost", 100) { progress ->
            callbacks.onContrastChanged(progress / 100f)
        }
        contrastValueText = contrastSlider.valueLabel
        contrastSeekBar = contrastSlider.seekBar
        slidersHost.addView(contrastSlider.container)

        val tintSlider = createSliderRow("Warm / Blue-Light Filter", 85) { progress ->
            callbacks.onTintChanged(progress / 100f)
        }
        tintValueText = tintSlider.valueLabel
        tintSeekBar = tintSlider.seekBar
        slidersHost.addView(tintSlider.container)

        val glareSlider = createSliderRow("Anti-Glare Dimming", 70) { progress ->
            callbacks.onGlareChanged(progress / 100f)
        }
        glareValueText = glareSlider.valueLabel
        glareSeekBar = glareSlider.seekBar
        slidersHost.addView(glareSlider.container)

        val apertureSlider = createSliderRow("Reading Band Position", 60) { progress ->
            callbacks.onAperturePositionChanged(0.20f + progress / 100f)
        }
        aperturePosContainer = apertureSlider.container
        aperturePosValueText = apertureSlider.valueLabel
        aperturePosSeekBar = apertureSlider.seekBar
        slidersHost.addView(apertureSlider.container)

        val scrollView = ScrollView(context).apply {
            isVerticalScrollBarEnabled = true
            layoutParams = LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                dp(230)
            )
            addView(slidersHost)
        }
        card.addView(scrollView)

        card.addView(spacer(10))

        // --- Footer Action Buttons ---
        val footer = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
        }
        val settingsBtn = TextView(context).apply {
            text = "Full Settings"
            setTextColor(Color.rgb(56, 189, 248))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg(Color.argb(40, 56, 189, 248), Color.rgb(56, 189, 248), 12f, 1f)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
            setOnClickListener { callbacks.onOpenFullSettings() }
        }
        val stopBtn = TextView(context).apply {
            text = "Stop Overlay"
            setTextColor(Color.rgb(251, 113, 133))
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg(Color.argb(35, 251, 113, 133), Color.rgb(251, 113, 133), 12f, 1f)
            setPadding(dp(10), dp(10), dp(10), dp(10))
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f).apply {
                marginStart = dp(8)
            }
            setOnClickListener { callbacks.onStopOverlay() }
        }
        footer.addView(settingsBtn)
        footer.addView(stopBtn)
        card.addView(footer)

        addView(card, LayoutParams(dp(336), ViewGroup.LayoutParams.WRAP_CONTENT))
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
            enabledSwitch.isChecked = settings.isLensEnabled
            diopterValueText.text = settings.prescription.formattedDiopterBadge()

            modeButtons.forEach { (mode, btn) ->
                val selected = settings.lensMode == mode
                btn.setTextColor(if (selected) Color.rgb(4, 19, 30) else Color.rgb(203, 213, 225))
                btn.background = if (selected) {
                    roundedBg(Color.rgb(56, 189, 248), Color.rgb(56, 189, 248), 10f, 1f)
                } else {
                    roundedBg(Color.rgb(20, 35, 56), Color.rgb(36, 59, 90), 10f, 1f)
                }
            }

            presetButtons.forEach { (id, btn) ->
                val selected = settings.activePresetId == id
                btn.setTextColor(if (selected) Color.rgb(45, 212, 191) else Color.rgb(148, 163, 184))
                btn.background = if (selected) {
                    roundedBg(Color.argb(40, 45, 212, 191), Color.rgb(45, 212, 191), 9f, 1f)
                } else {
                    roundedBg(Color.rgb(15, 27, 45), Color.rgb(36, 59, 90), 9f, 1f)
                }
            }

            magValueText.text = "${"%.2f".format(settings.magnification)}x"
            magSeekBar.progress = ((settings.magnification - 1.0f) * 100f).roundToInt().coerceIn(0, 300)

            sharpValueText.text = "${(settings.edgeSharpening * 100).roundToInt()}%"
            sharpSeekBar.progress = (settings.edgeSharpening * 100f).roundToInt().coerceIn(0, 100)

            contrastValueText.text = "${(settings.contrastBoost * 100).roundToInt()}%"
            contrastSeekBar.progress = (settings.contrastBoost * 100f).roundToInt().coerceIn(0, 100)

            tintValueText.text = "${(settings.tintIntensity * 100).roundToInt()}%"
            tintSeekBar.progress = (settings.tintIntensity * 100f).roundToInt().coerceIn(0, 85)

            glareValueText.text = "${(settings.glareDimming * 100).roundToInt()}%"
            glareSeekBar.progress = (settings.glareDimming * 100f).roundToInt().coerceIn(0, 70)

            aperturePosContainer.visibility =
                if (settings.lensMode == LensMode.READING_APERTURE) View.VISIBLE else View.GONE
            aperturePosValueText.text = "${(settings.apertureVerticalCenter * 100).roundToInt()}%"
            aperturePosSeekBar.progress =
                ((settings.apertureVerticalCenter - 0.20f) * 100f).roundToInt().coerceIn(0, 60)
        } finally {
            isBinding = false
        }
    }

    private data class SliderRowHolder(
        val container: LinearLayout,
        val valueLabel: TextView,
        val seekBar: SeekBar
    )

    private fun createSliderRow(
        title: String,
        max: Int,
        onChange: (Int) -> Unit
    ): SliderRowHolder {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(0, dp(3), 0, dp(4))
        }
        val top = LinearLayout(context).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER_VERTICAL
        }
        val titleView = TextView(context).apply {
            text = title
            setTextColor(Color.rgb(226, 232, 240))
            textSize = 12.5f
            layoutParams = LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f)
        }
        val valueView = TextView(context).apply {
            text = ""
            setTextColor(Color.rgb(56, 189, 248))
            textSize = 12.5f
            typeface = Typeface.DEFAULT_BOLD
        }
        top.addView(titleView)
        top.addView(valueView)
        container.addView(top)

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
        return SliderRowHolder(container, valueView, seekBar)
    }

    private fun pillButton(
        label: String,
        fillColor: Int,
        textColor: Int,
        onClick: () -> Unit
    ): TextView {
        return TextView(context).apply {
            text = label
            setTextColor(textColor)
            textSize = 13f
            typeface = Typeface.DEFAULT_BOLD
            gravity = Gravity.CENTER
            background = roundedBg(fillColor, Color.rgb(56, 189, 248), 10f, 1f)
            setPadding(dp(12), dp(8), dp(12), dp(8))
            setOnClickListener { onClick() }
        }
    }

    private fun roundedBg(
        fillColor: Int,
        strokeColor: Int,
        radiusDp: Float,
        strokeDp: Float
    ): GradientDrawable {
        return GradientDrawable().apply {
            shape = GradientDrawable.RECTANGLE
            cornerRadius = radiusDp * density
            setColor(fillColor)
            setStroke((strokeDp * density).roundToInt(), strokeColor)
        }
    }

    private fun spacer(heightDp: Int): View {
        return View(context).apply {
            layoutParams = LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(heightDp))
        }
    }

    private fun dp(value: Int): Int = (value * density).roundToInt()
}
