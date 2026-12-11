package com.clearlens.app.service

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.PixelFormat
import android.graphics.Rect
import android.hardware.display.DisplayManager
import android.hardware.display.VirtualDisplay
import android.media.ImageReader
import android.media.projection.MediaProjection
import android.media.projection.MediaProjectionManager
import android.os.Handler
import android.os.HandlerThread
import android.os.Looper
import android.os.SystemClock
import com.clearlens.app.engine.OpticalImageProcessor
import com.clearlens.app.model.LensSettings
import kotlin.math.roundToInt

/**
 * Manages live screen capture via Android's [MediaProjection] + [VirtualDisplay] + [ImageReader]
 * for ClearLens's Live Magnifier Lens mode.
 *
 * Captures frames on a background thread, crops the target reading region based on current
 * magnification and reticle bounds, runs [OpticalImageProcessor] (unsharp-mask sharpening,
 * directional astigmatism compensation, contrast, and optical tint), and posts the processed
 * bitmap to the main thread for rendering inside [MagnifierLoupeView].
 */
class ScreenCaptureManager(
    private val context: Context,
    private val screenWidth: Int,
    private val screenHeight: Int,
    private val screenDensityDpi: Int,
    private val onProcessedFrame: (Bitmap) -> Unit,
    private val onStopped: () -> Unit
) {
    private val mainHandler = Handler(Looper.getMainLooper())
    private var captureThread: HandlerThread? = null
    private var captureHandler: Handler? = null

    private var mediaProjection: MediaProjection? = null
    private var virtualDisplay: VirtualDisplay? = null
    private var imageReader: ImageReader? = null

    // Capture at half resolution for fast real-time sharpening (< 4 ms per frame)
    private val captureScale = 0.5f
    private val captureWidth = (screenWidth * captureScale).roundToInt().coerceAtLeast(360)
    private val captureHeight = (screenHeight * captureScale).roundToInt().coerceAtLeast(640)

    @Volatile
    private var currentSettings: LensSettings = LensSettings()

    @Volatile
    private var targetRectOnScreen: Rect = Rect(
        (screenWidth * 0.08f).toInt(),
        (screenHeight * 0.42f).toInt(),
        (screenWidth * 0.92f).toInt(),
        (screenHeight * 0.58f).toInt()
    )

    @Volatile
    private var isRunning = false

    private var lastFrameMs = 0L
    private var fullBitmap: Bitmap? = null
    private var srcBuffer = IntArray(0)
    private var dstBuffer = IntArray(0)

    private val projectionCallback = object : MediaProjection.Callback() {
        override fun onStop() {
            stop()
            mainHandler.post(onStopped)
        }
    }

    fun start(resultCode: Int, data: Intent): Boolean {
        stop()
        val projectionManager = context.getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        val projection = runCatching { projectionManager.getMediaProjection(resultCode, data) }.getOrNull()
            ?: return false

        val thread = HandlerThread("ClearLensCapture").apply { start() }
        val handler = Handler(thread.looper)

        captureThread = thread
        captureHandler = handler
        mediaProjection = projection

        // Android 14+ requires registering a callback before creating the VirtualDisplay
        projection.registerCallback(projectionCallback, handler)

        val reader = ImageReader.newInstance(captureWidth, captureHeight, PixelFormat.RGBA_8888, 2)
        reader.setOnImageAvailableListener({ r -> processLatestImage(r) }, handler)
        imageReader = reader

        virtualDisplay = projection.createVirtualDisplay(
            "ClearLensOpticalCapture",
            captureWidth,
            captureHeight,
            (screenDensityDpi * captureScale).roundToInt().coerceAtLeast(160),
            DisplayManager.VIRTUAL_DISPLAY_FLAG_AUTO_MIRROR,
            reader.surface,
            null,
            handler
        )

        isRunning = true
        return true
    }

    fun updateSettings(settings: LensSettings) {
        currentSettings = settings
    }

    fun updateTargetRect(rect: Rect) {
        targetRectOnScreen = Rect(rect)
    }

    fun isActive(): Boolean = isRunning

    fun stop() {
        isRunning = false
        runCatching { imageReader?.setOnImageAvailableListener(null, null) }
        runCatching { virtualDisplay?.release() }
        runCatching { imageReader?.close() }
        runCatching { mediaProjection?.unregisterCallback(projectionCallback) }
        runCatching { mediaProjection?.stop() }
        runCatching { captureThread?.quitSafely() }

        virtualDisplay = null
        imageReader = null
        mediaProjection = null
        captureThread = null
        captureHandler = null
        fullBitmap?.recycle()
        fullBitmap = null
    }

    private fun processLatestImage(reader: ImageReader) {
        if (!isRunning) return
        val image = runCatching { reader.acquireLatestImage() }.getOrNull() ?: return
        try {
            // Throttle to ~24 fps for fluid reading and low battery draw
            val now = SystemClock.uptimeMillis()
            if (now - lastFrameMs < 40L) return
            lastFrameMs = now

            val settings = currentSettings
            if (!settings.isLensEnabled) return

            val plane = image.planes[0]
            val buffer = plane.buffer
            val pixelStride = plane.pixelStride
            val rowStride = plane.rowStride
            val rowPadding = rowStride - pixelStride * captureWidth
            val paddedWidth = captureWidth + rowPadding / pixelStride

            val full = fullBitmap?.takeIf { it.width == paddedWidth && it.height == captureHeight }
                ?: Bitmap.createBitmap(paddedWidth, captureHeight, Bitmap.Config.ARGB_8888).also {
                    fullBitmap?.recycle()
                    fullBitmap = it
                }
            full.copyPixelsFromBuffer(buffer)

            // Map screen-space target reading strip to capture buffer coordinates
            val rect = targetRectOnScreen
            val scaledLeft = (rect.left * captureScale).roundToInt().coerceIn(0, captureWidth - 20)
            val scaledTop = (rect.top * captureScale).roundToInt().coerceIn(0, captureHeight - 20)
            val scaledRight = (rect.right * captureScale).roundToInt().coerceIn(scaledLeft + 20, captureWidth)
            val scaledBottom = (rect.bottom * captureScale).roundToInt().coerceIn(scaledTop + 20, captureHeight)

            val regionW = (scaledRight - scaledLeft).coerceAtLeast(16)
            val regionH = (scaledBottom - scaledTop).coerceAtLeast(16)

            // Apply zoom crop centered inside the reading strip
            val zoom = settings.magnification.coerceIn(1.0f, 4.0f)
            val cropW = (regionW / zoom).roundToInt().coerceIn(24, regionW)
            val cropH = (regionH / zoom).roundToInt().coerceIn(16, regionH)
            val cropX = (scaledLeft + (regionW - cropW) / 2).coerceIn(0, captureWidth - cropW)
            val cropY = (scaledTop + (regionH - cropH) / 2).coerceIn(0, captureHeight - cropH)

            val count = cropW * cropH
            if (srcBuffer.size < count) {
                srcBuffer = IntArray(count)
                dstBuffer = IntArray(count)
            }

            full.getPixels(srcBuffer, 0, cropW, cropX, cropY, cropW, cropH)

            OpticalImageProcessor.processPixels(
                src = srcBuffer,
                dst = dstBuffer,
                width = cropW,
                height = cropH,
                config = OpticalImageProcessor.ProcessingConfig(
                    edgeSharpening = settings.edgeSharpening,
                    contrastBoost = settings.contrastBoost,
                    cylinderDiopters = settings.prescription.cylinderDiopters,
                    axisDegrees = settings.prescription.axisDegrees,
                    colorPreset = settings.colorPreset,
                    tintIntensity = settings.tintIntensity,
                    glareDimming = settings.glareDimming
                )
            )

            val output = Bitmap.createBitmap(cropW, cropH, Bitmap.Config.ARGB_8888)
            output.setPixels(dstBuffer, 0, cropW, 0, 0, cropW, cropH)

            mainHandler.post { onProcessedFrame(output) }
        } catch (_: Throwable) {
            // Skip transient frame errors cleanly during rapid rotation or resize
        } finally {
            image.close()
        }
    }
}
