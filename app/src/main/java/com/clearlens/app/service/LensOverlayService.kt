package com.clearlens.app.service

import android.app.Activity
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.graphics.PixelFormat
import android.os.Build
import android.os.IBinder
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.clearlens.app.R
import com.clearlens.app.data.LensSettingsRepository
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.LensMode
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.VisionPreset
import com.clearlens.app.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Core foreground overlay service powering ClearLens across all Android apps.
 *
 * Manages up to four layered [WindowManager] overlays:
 * 1. [FilterOverlayView]: Full-screen touch-passthrough color filter & Pinhole Reading Band.
 * 2. [TargetReticleView] + [MagnifierLoupeView]: Real-time optical zoom & sharpening reading lens.
 * 3. [FloatingWidgetView]: Translucent, edge-snapping floating eyeglasses bubble.
 * 4. [FloatingMenuView]: Expandable on-the-fly prescription & filter quick-adjust menu.
 */
class LensOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)

    private var filterView: FilterOverlayView? = null
    private var reticleView: TargetReticleView? = null
    private var reticleParams: WindowManager.LayoutParams? = null
    private var loupeView: MagnifierLoupeView? = null
    private var loupeParams: WindowManager.LayoutParams? = null
    private var floatingWidgetView: FloatingWidgetView? = null
    private var widgetParams: WindowManager.LayoutParams? = null
    private var floatingMenuView: FloatingMenuView? = null

    private var captureManager: ScreenCaptureManager? = null
    private var isMenuOpen = false
    private var overlaysAttached = false

    override fun onCreate() {
        super.onCreate()
        LensSettingsRepository.initialize(this)
        windowManager = getSystemService(Context.WINDOW_SERVICE) as WindowManager
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP -> {
                stopSelf()
                return START_NOT_STICKY
            }

            ACTION_TOGGLE_ENABLED -> {
                LensSettingsRepository.updateSettings { it.copy(isLensEnabled = !it.isLensEnabled) }
                return START_STICKY
            }

            ACTION_START_WITH_PROJECTION -> {
                val resultCode = intent.getIntExtra(EXTRA_RESULT_CODE, Activity.RESULT_CANCELED)
                val data = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    intent.getParcelableExtra(EXTRA_RESULT_DATA, Intent::class.java)
                } else {
                    @Suppress("DEPRECATION")
                    intent.getParcelableExtra(EXTRA_RESULT_DATA)
                }
                startForegroundSafe(includeMediaProjection = true)
                ensureOverlaysAttached()
                if (resultCode == Activity.RESULT_OK && data != null) {
                    startScreenCapture(resultCode, data)
                }
                return START_STICKY
            }

            else -> {
                startForegroundSafe(includeMediaProjection = captureManager?.isActive() == true)
                ensureOverlaysAttached()
                return START_STICKY
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        captureManager?.stop()
        captureManager = null
        removeAllOverlays()
        serviceScope.cancel()
        LensSettingsRepository.updateRuntimeState {
            it.copy(isServiceRunning = false, isMenuExpanded = false, isLiveCaptureActive = false)
        }
    }

    private fun startForegroundSafe(includeMediaProjection: Boolean) {
        val notification = buildNotification(LensSettingsRepository.settings.value)
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            if (includeMediaProjection) {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE or ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
            } else {
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
            }
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && includeMediaProjection) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PROJECTION
        } else {
            0
        }
        ServiceCompat.startForeground(this, NOTIFICATION_ID, notification, serviceType)
    }

    private fun ensureOverlaysAttached() {
        if (!Settings.canDrawOverlays(this)) {
            stopSelf()
            return
        }
        if (overlaysAttached) return
        overlaysAttached = true

        attachFilterLayer()
        attachFloatingWidget()

        LensSettingsRepository.updateRuntimeState { it.copy(isServiceRunning = true) }

        serviceScope.launch {
            LensSettingsRepository.settings.collectLatest { settings ->
                applySettingsToOverlays(settings)
            }
        }
    }

    private fun attachFilterLayer() {
        val view = FilterOverlayView(this)
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT
        )
        runCatching {
            windowManager.addView(view, params)
            filterView = view
        }
    }

    private fun attachFloatingWidget() {
        val dm = resources.displayMetrics
        val density = dm.density
        val widget = FloatingWidgetView(
            context = this,
            onTap = { toggleFloatingMenu() },
            onDragMove = { dx, dy ->
                val p = widgetParams ?: return@FloatingWidgetView
                p.x = (p.x + dx).coerceIn(0, dm.widthPixels - (64 * density).roundToInt())
                p.y = (p.y + dy).coerceIn((40 * density).roundToInt(), dm.heightPixels - (120 * density).roundToInt())
                runCatching { windowManager.updateViewLayout(floatingWidgetView, p) }
            },
            onDragEnd = {
                // Snap gently to the nearest horizontal edge so reading area stays unobstructed
                val p = widgetParams ?: return@FloatingWidgetView
                val widgetW = (64 * density).roundToInt()
                val margin = (10 * density).roundToInt()
                p.x = if (p.x + widgetW / 2 < dm.widthPixels / 2) margin else dm.widthPixels - widgetW - margin
                runCatching { windowManager.updateViewLayout(floatingWidgetView, p) }
            }
        )
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = dm.widthPixels - (74 * density).roundToInt()
            y = (dm.heightPixels * 0.28f).roundToInt()
        }

        runCatching {
            windowManager.addView(widget, params)
            floatingWidgetView = widget
            widgetParams = params
        }
    }

    private fun attachLoupeLayersIfNeeded() {
        if (loupeView != null) return
        val dm = resources.displayMetrics
        val density = dm.density
        val horizontalMargin = (14 * density).roundToInt()
        val lensWidth = dm.widthPixels - horizontalMargin * 2
        val lensHeight = (dm.heightPixels * 0.24f).roundToInt().coerceIn((160 * density).toInt(), (260 * density).toInt())
        val reticleHeight = (dm.heightPixels * 0.14f).roundToInt().coerceIn((90 * density).toInt(), (150 * density).toInt())
        val gap = (12 * density).roundToInt()
        val startY = (dm.heightPixels * 0.12f).roundToInt()

        // 1. Touch-through reading reticle sits just below the magnifying lens (eliminates feedback loop)
        val reticle = TargetReticleView(this)
        val rParams = WindowManager.LayoutParams(
            lensWidth,
            reticleHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = horizontalMargin
            y = startY + lensHeight + gap
        }

        // 2. Draggable optical magnifier lens sits directly above the reading reticle
        val loupe = MagnifierLoupeView(this) { _, dy ->
            val lp = loupeParams ?: return@MagnifierLoupeView
            val rp = reticleParams ?: return@MagnifierLoupeView
            val maxLensY = dm.heightPixels - lensHeight - reticleHeight - gap - (32 * density).roundToInt()
            lp.y = (lp.y + dy).coerceIn((32 * density).roundToInt(), maxLensY.coerceAtLeast(40))
            rp.y = lp.y + lensHeight + gap
            runCatching {
                windowManager.updateViewLayout(loupeView, lp)
                windowManager.updateViewLayout(reticleView, rp)
            }
            captureManager?.updateTargetRect(reticle.getScreenRect(rp.x, rp.y))
        }
        val lParams = WindowManager.LayoutParams(
            lensWidth,
            lensHeight,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = horizontalMargin
            y = startY
        }

        // Keep floating widget above the loupe by detaching/re-attaching widget if needed
        runCatching {
            windowManager.addView(reticle, rParams)
            windowManager.addView(loupe, lParams)
            reticleView = reticle
            reticleParams = rParams
            loupeView = loupe
            loupeParams = lParams

            // Re-elevate floating widget on top of the loupe
            floatingWidgetView?.let { w ->
                widgetParams?.let { wp ->
                    windowManager.removeViewImmediate(w)
                    windowManager.addView(w, wp)
                }
            }
        }

        captureManager?.updateTargetRect(reticle.getScreenRect(rParams.x, rParams.y))
    }

    private fun detachLoupeLayers() {
        loupeView?.let {
            it.releaseBitmap()
            runCatching { windowManager.removeViewImmediate(it) }
        }
        reticleView?.let {
            runCatching { windowManager.removeViewImmediate(it) }
        }
        loupeView = null
        loupeParams = null
        reticleView = null
        reticleParams = null
    }

    private fun startScreenCapture(resultCode: Int, data: Intent) {
        val dm = resources.displayMetrics
        captureManager?.stop()
        val manager = ScreenCaptureManager(
            context = this,
            screenWidth = dm.widthPixels,
            screenHeight = dm.heightPixels,
            screenDensityDpi = dm.densityDpi,
            onProcessedFrame = { bitmap -> loupeView?.updateFrame(bitmap) },
            onStopped = {
                LensSettingsRepository.updateRuntimeState { it.copy(isLiveCaptureActive = false) }
                detachLoupeLayers()
            }
        )
        manager.updateSettings(LensSettingsRepository.settings.value)
        val started = manager.start(resultCode, data)
        if (started) {
            captureManager = manager
            LensSettingsRepository.updateRuntimeState { it.copy(isLiveCaptureActive = true) }
            applySettingsToOverlays(LensSettingsRepository.settings.value)
        }
    }

    private fun toggleFloatingMenu() {
        if (isMenuOpen) dismissFloatingMenu() else showFloatingMenu()
    }

    private fun showFloatingMenu() {
        if (floatingMenuView != null) return
        val menu = FloatingMenuView(
            context = this,
            callbacks = object : FloatingMenuView.Callbacks {
                override fun onToggleEnabled(enabled: Boolean) {
                    LensSettingsRepository.updateSettings { it.copy(isLensEnabled = enabled) }
                }

                override fun onStepSphere(delta: Float) {
                    LensSettingsRepository.updateSettings { PrescriptionCalculator.stepSphere(it, delta) }
                }

                override fun onSelectMode(mode: LensMode) {
                    LensSettingsRepository.updateSettings { it.copy(lensMode = mode, isLensEnabled = true) }
                    if (mode == LensMode.MAGNIFIER_LOUPE && captureManager?.isActive() != true) {
                        dismissFloatingMenu()
                        val captureIntent = Intent(this@LensOverlayService, MainActivity::class.java).apply {
                            action = MainActivity.ACTION_REQUEST_LIVE_CAPTURE
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(captureIntent)
                    }
                }

                override fun onSelectPreset(preset: VisionPreset) {
                    LensSettingsRepository.applyPreset(preset)
                    if (preset.lensMode == LensMode.MAGNIFIER_LOUPE && captureManager?.isActive() != true) {
                        dismissFloatingMenu()
                        val captureIntent = Intent(this@LensOverlayService, MainActivity::class.java).apply {
                            action = MainActivity.ACTION_REQUEST_LIVE_CAPTURE
                            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                        }
                        startActivity(captureIntent)
                    }
                }

                override fun onMagnificationChanged(value: Float) {
                    LensSettingsRepository.updateSettings { it.copy(magnification = value, activePresetId = null) }
                }

                override fun onSharpeningChanged(value: Float) {
                    LensSettingsRepository.updateSettings { it.copy(edgeSharpening = value, activePresetId = null) }
                }

                override fun onContrastChanged(value: Float) {
                    LensSettingsRepository.updateSettings { it.copy(contrastBoost = value, activePresetId = null) }
                }

                override fun onTintChanged(value: Float) {
                    LensSettingsRepository.updateSettings { it.copy(tintIntensity = value, activePresetId = null) }
                }

                override fun onGlareChanged(value: Float) {
                    LensSettingsRepository.updateSettings { it.copy(glareDimming = value, activePresetId = null) }
                }

                override fun onAperturePositionChanged(value: Float) {
                    LensSettingsRepository.updateSettings { it.copy(apertureVerticalCenter = value) }
                }

                override fun onOpenFullSettings() {
                    dismissFloatingMenu()
                    val openIntent = Intent(this@LensOverlayService, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    startActivity(openIntent)
                }

                override fun onStopOverlay() {
                    stopSelf()
                }

                override fun onDismissMenu() {
                    dismissFloatingMenu()
                }
            }
        )
        menu.bind(LensSettingsRepository.settings.value)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.CENTER
        }

        runCatching {
            windowManager.addView(menu, params)
            floatingMenuView = menu
            isMenuOpen = true
            floatingWidgetView?.updateState(LensSettingsRepository.settings.value, menuOpen = true)
            LensSettingsRepository.updateRuntimeState { it.copy(isMenuExpanded = true) }
        }
    }

    private fun dismissFloatingMenu() {
        floatingMenuView?.let { runCatching { windowManager.removeViewImmediate(it) } }
        floatingMenuView = null
        isMenuOpen = false
        floatingWidgetView?.updateState(LensSettingsRepository.settings.value, menuOpen = false)
        LensSettingsRepository.updateRuntimeState { it.copy(isMenuExpanded = false) }
    }

    private fun applySettingsToOverlays(settings: LensSettings) {
        filterView?.updateSettings(settings)
        floatingWidgetView?.updateState(settings, isMenuOpen)
        floatingMenuView?.bind(settings)
        captureManager?.updateSettings(settings)

        val shouldShowLoupe = settings.isLensEnabled &&
            settings.lensMode == LensMode.MAGNIFIER_LOUPE &&
            captureManager?.isActive() == true

        if (shouldShowLoupe) {
            attachLoupeLayersIfNeeded()
            loupeView?.updateSettings(settings)
            reticleParams?.let { rp ->
                reticleView?.let { rv ->
                    captureManager?.updateTargetRect(rv.getScreenRect(rp.x, rp.y))
                }
            }
        } else {
            detachLoupeLayers()
        }

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(settings))
    }

    private fun removeAllOverlays() {
        dismissFloatingMenu()
        detachLoupeLayers()
        floatingWidgetView?.let { runCatching { windowManager.removeViewImmediate(it) } }
        filterView?.let { runCatching { windowManager.removeViewImmediate(it) } }
        floatingWidgetView = null
        filterView = null
        overlaysAttached = false
    }

    private fun createNotificationChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            getString(R.string.notification_channel_name),
            NotificationManager.IMPORTANCE_LOW
        ).apply {
            description = getString(R.string.notification_channel_desc)
            setShowBadge(false)
        }
        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.createNotificationChannel(channel)
    }

    private fun buildNotification(settings: LensSettings): Notification {
        val openAppIntent = PendingIntent.getActivity(
            this,
            1,
            Intent(this, MainActivity::class.java).apply {
                addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP)
            },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val toggleIntent = PendingIntent.getService(
            this,
            2,
            Intent(this, LensOverlayService::class.java).apply { action = ACTION_TOGGLE_ENABLED },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )
        val stopIntent = PendingIntent.getService(
            this,
            3,
            Intent(this, LensOverlayService::class.java).apply { action = ACTION_STOP },
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val statusLabel = if (settings.isLensEnabled) {
            "${settings.prescription.formattedDiopterBadge()} • ${settings.lensMode.shortName}"
        } else {
            "Paused — tap Toggle to resume"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_lens_notification)
            .setContentTitle("${getString(R.string.notification_title)} ($statusLabel)")
            .setContentText(getString(R.string.notification_text))
            .setContentIntent(openAppIntent)
            .setOngoing(true)
            .setSilent(true)
            .addAction(0, getString(R.string.action_toggle), toggleIntent)
            .addAction(0, getString(R.string.action_settings), openAppIntent)
            .addAction(0, getString(R.string.action_stop), stopIntent)
            .build()
    }

    companion object {
        private const val CHANNEL_ID = "clearlens_overlay_channel"
        private const val NOTIFICATION_ID = 4108

        const val ACTION_START = "com.clearlens.app.ACTION_START"
        const val ACTION_START_WITH_PROJECTION = "com.clearlens.app.ACTION_START_WITH_PROJECTION"
        const val ACTION_TOGGLE_ENABLED = "com.clearlens.app.ACTION_TOGGLE_ENABLED"
        const val ACTION_STOP = "com.clearlens.app.ACTION_STOP"

        private const val EXTRA_RESULT_CODE = "extra_result_code"
        private const val EXTRA_RESULT_DATA = "extra_result_data"

        fun startOverlay(context: Context) {
            val intent = Intent(context, LensOverlayService::class.java).apply { action = ACTION_START }
            context.startForegroundService(intent)
        }

        fun startWithProjection(context: Context, resultCode: Int, data: Intent) {
            val intent = Intent(context, LensOverlayService::class.java).apply {
                action = ACTION_START_WITH_PROJECTION
                putExtra(EXTRA_RESULT_CODE, resultCode)
                putExtra(EXTRA_RESULT_DATA, data)
            }
            context.startForegroundService(intent)
        }

        fun stopOverlay(context: Context) {
            val intent = Intent(context, LensOverlayService::class.java).apply { action = ACTION_STOP }
            context.startService(intent)
        }
    }
}
