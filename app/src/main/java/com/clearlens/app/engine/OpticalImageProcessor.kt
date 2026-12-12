package com.clearlens.app.engine

import com.clearlens.app.model.OpticalFilterProfile
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

/**
 * Pure-Kotlin optical pixel processor supporting radial unsharp-mask edge enhancement,
 * directional astigmatism axis sharpening, contrast expansion, and spectral tint blending.
 */
object OpticalImageProcessor {

    data class ProcessingConfig(
        val edgeSharpening: Float = 0.45f,
        val contrastBoost: Float = 0.25f,
        val cylinderDiopters: Float = 0.0f,
        val axisDegrees: Int = 90,
        val filterProfile: OpticalFilterProfile = OpticalFilterProfile.CRYSTAL_CLEAR,
        val tintIntensity: Float = 0.0f,
        val glareDimming: Float = 0.0f
    )

    fun processPixels(
        src: IntArray,
        dst: IntArray,
        width: Int,
        height: Int,
        config: ProcessingConfig
    ) {
        if (width <= 0 || height <= 0 || src.size < width * height || dst.size < width * height) {
            return
        }

        val sharpenGain = config.edgeSharpening.coerceIn(0f, 1f) * 1.85f
        val contrastGain = 1f + config.contrastBoost.coerceIn(0f, 1f) * 0.72f
        val dirWeight = (abs(config.cylinderDiopters) / 2.5f).coerceIn(0f, 1f)
        val tintAlpha = config.tintIntensity.coerceIn(0f, 0.85f) * 0.65f
        val dimScale = 1f - config.glareDimming.coerceIn(0f, 0.70f) * 0.55f

        val tintR = config.filterProfile.tintRed
        val tintG = config.filterProfile.tintGreen
        val tintB = config.filterProfile.tintBlue

        val rad = Math.toRadians((config.axisDegrees % 180).toDouble())
        val cosA = abs(cos(rad)).toFloat()
        val sinA = abs(sin(rad)).toFloat()
        val horizWeight = 1f + dirWeight * (cosA * 1.2f - 0.3f)
        val vertWeight = 1f + dirWeight * (sinA * 1.2f - 0.3f)
        val totalAxisNorm = 2f * (horizWeight + vertWeight)

        for (y in 0 until height) {
            val rowOffset = y * width
            val yUp = if (y > 0) (y - 1) * width else rowOffset
            val yDown = if (y < height - 1) (y + 1) * width else rowOffset

            for (x in 0 until width) {
                val idx = rowOffset + x
                val center = src[idx]
                val a = (center ushr 24) and 0xFF
                val cR = (center ushr 16) and 0xFF
                val cG = (center ushr 8) and 0xFF
                val cB = center and 0xFF

                var outR: Float
                var outG: Float
                var outB: Float

                if (sharpenGain > 0.01f && width > 2 && height > 2) {
                    val xLeft = if (x > 0) x - 1 else x
                    val xRight = if (x < width - 1) x + 1 else x

                    val pLeft = src[rowOffset + xLeft]
                    val pRight = src[rowOffset + xRight]
                    val pUp = src[yUp + x]
                    val pDown = src[yDown + x]

                    val blurR = (
                        (((pLeft ushr 16) and 0xFF) + ((pRight ushr 16) and 0xFF)) * horizWeight +
                            (((pUp ushr 16) and 0xFF) + ((pDown ushr 16) and 0xFF)) * vertWeight
                        ) / totalAxisNorm

                    val blurG = (
                        (((pLeft ushr 8) and 0xFF) + ((pRight ushr 8) and 0xFF)) * horizWeight +
                            (((pUp ushr 8) and 0xFF) + ((pDown ushr 8) and 0xFF)) * vertWeight
                        ) / totalAxisNorm

                    val blurB = (
                        ((pLeft and 0xFF) + (pRight and 0xFF)) * horizWeight +
                            ((pUp and 0xFF) + (pDown and 0xFF)) * vertWeight
                        ) / totalAxisNorm

                    outR = cR + (cR - blurR) * sharpenGain
                    outG = cG + (cG - blurG) * sharpenGain
                    outB = cB + (cB - blurB) * sharpenGain
                } else {
                    outR = cR.toFloat()
                    outG = cG.toFloat()
                    outB = cB.toFloat()
                }

                if (contrastGain > 1.005f) {
                    outR = (outR - 128f) * contrastGain + 128f
                    outG = (outG - 128f) * contrastGain + 128f
                    outB = (outB - 128f) * contrastGain + 128f
                }

                if (tintAlpha > 0.005f) {
                    val inv = 1f - tintAlpha
                    outR = outR * inv + tintR * tintAlpha
                    outG = outG * inv + tintG * tintAlpha
                    outB = outB * inv + tintB * tintAlpha
                }

                if (dimScale < 0.995f) {
                    outR *= dimScale
                    outG *= dimScale
                    outB *= dimScale
                }

                val rClamped = outR.roundToInt().coerceIn(0, 255)
                val gClamped = outG.roundToInt().coerceIn(0, 255)
                val bClamped = outB.roundToInt().coerceIn(0, 255)

                dst[idx] = (a shl 24) or (rClamped shl 16) or (gClamped shl 8) or bClamped
            }
        }
    }
}
