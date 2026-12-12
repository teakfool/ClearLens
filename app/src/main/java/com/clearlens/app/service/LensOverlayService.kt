package com.clearlens.app.service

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
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.view.Gravity
import android.view.WindowManager
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.clearlens.app.R
import com.clearlens.app.data.LensSettingsRepository
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.engine.ScrollPrescriptionEngine
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OpticalFilterProfile
import com.clearlens.app.model.OverlayRuntimeState
import com.clearlens.app.model.ScrollRxMode
import com.clearlens.app.model.WidgetDockSide
import com.clearlens.app.ui.MainActivity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

/**
 * Foreground overlay service powering ClearLens v2.0 across all Android apps.
 *
 * Manages:
 * 1. [FilterOverlayView]: 100% full-screen, edge-to-edge, touch-through optical prescription filter.
 * 2. [FloatingWidgetView]: Translucent vertical Edge Optical Capsule (tap for drawer, vertical scroll to dial Rx).
 * 3. [FloatingMenuView]: Bottom-anchored Warm Ivory & Deep Emerald floating adjustment drawer.
 * 4. [DiopterHudView]: Compact top HUD banner displaying live diopter changes while scrolling.
 * 5. [ScrollTuneOverlayView]: Optional 1-tap full-screen scroll-to-tune calibration gesture sheet.
 */
class LensOverlayService : Service() {

    private lateinit var windowManager: WindowManager
    private val serviceScope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val mainHandler = Handler(Looper.getMainLooper())
    private val directDialEngine = ScrollPrescriptionEngine()

    private var filterView: FilterOverlayView? = null
    private var hudView: DiopterHudView? = null
    private var floatingWidgetView: FloatingWidgetView? = null
    private var widgetParams: WindowManager.LayoutParams? = null
    private var floatingDrawerView: FloatingMenuView? = null
    private var scrollTuneView: ScrollTuneOverlayView? = null

    private var isDrawerOpen = false
    private var overlaysAttached = false
    private var lastShownHudTimestamp = 0L

    private val hideHudRunnable = Runnable { hudView?.hideSmoothly() }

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
                LensSettingsRepository.updateSettings { it.copy(isFilterEnabled = !it.isFilterEnabled) }
                return START_STICKY
            }

            ACTION_OPEN_SCROLL_TUNE -> {
                startForegroundSafe()
                ensureOverlaysAttached()
                enterScrollTuneMode()
                return START_STICKY
            }

            else -> {
                startForegroundSafe()
                ensureOverlaysAttached()
                return START_STICKY
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onDestroy() {
        super.onDestroy()
        mainHandler.removeCallbacks(hideHudRunnable)
        removeAllOverlays()
        serviceScope.cancel()
        LensSettingsRepository.updateRuntimeState {
            it.copy(
                isServiceRunning = false,
                isDrawerExpanded = false,
                isScrollTuneModeActive = false,
                dynamicScrollBoost = 0f
            )
        }
    }

    private fun startForegroundSafe() {
        val notification = buildNotification(LensSettingsRepository.settings.value)
        val serviceType = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE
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

        attachFullScreenFilter()
        attachDiopterHud()
        attachFloatingCapsule()

        LensSettingsRepository.updateRuntimeState { it.copy(isServiceRunning = true) }

        serviceScope.launch {
            combine(
                LensSettingsRepository.settings,
                LensSettingsRepository.runtimeState
            ) { settings, runtime -> settings to runtime }
                .collect { (settings, runtime) ->
                    applyStateToOverlays(settings, runtime)
                }
        }
    }

    private fun attachFullScreenFilter() {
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

    private fun attachDiopterHud() {
        val hud = DiopterHudView(this)
        val density = resources.displayMetrics.density
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.CENTER_HORIZONTAL
            y = (46 * density).roundToInt()
        }
        runCatching {
            windowManager.addView(hud, params)
            hudView = hud
        }
    }

    private fun attachFloatingCapsule() {
        val dm = resources.displayMetrics
        val density = dm.density
        val capsuleWidth = (42 * density).roundToInt()
        val capsuleHeight = (118 * density).roundToInt()
        val edgeMargin = (6 * density).roundToInt()

        val capsule = FloatingWidgetView(
            context = this,
            onTap = { toggleFloatingDrawer() },
            onScrollDialDelta = { dy ->
                val current = LensSettingsRepository.settings.value
                val result = directDialEngine.onDirectDialDrag(
                    settings = current,
                    deltaY = dy,
                    pxPerQuarterDiopter = 28f * density
                )
                result.updatedSettings?.let { next ->
                    LensSettingsRepository.updateSettings { next }
                }
                if (current.showDiopterHud && !result.hudLabel.isNullOrBlank()) {
                    LensSettingsRepository.postHudBanner(result.hudLabel)
                }
            },
            onScrollDialEnd = { directDialEngine.resetAccumulator() },
            onRepositionMove = { dx, dy ->
                val p = widgetParams ?: return@FloatingWidgetView
                p.x = (p.x + dx).coerceIn(0, dm.widthPixels - capsuleWidth)
                p.y = (p.y + dy).coerceIn((44 * density).roundToInt(), dm.heightPixels - capsuleHeight - (48 * density).roundToInt())
                runCatching { windowManager.updateViewLayout(floatingWidgetView, p) }
            },
            onRepositionEnd = {
                val p = widgetParams ?: return@FloatingWidgetView
                val snapLeft = p.x + capsuleWidth / 2 < dm.widthPixels / 2
                p.x = if (snapLeft) edgeMargin else dm.widthPixels - capsuleWidth - edgeMargin
                runCatching { windowManager.updateViewLayout(floatingWidgetView, p) }
                LensSettingsRepository.updateSettings {
                    it.copy(widgetDockSide = if (snapLeft) WidgetDockSide.LEFT else WidgetDockSide.RIGHT)
                }
            }
        )

        val dockLeft = LensSettingsRepository.settings.value.widgetDockSide == WidgetDockSide.LEFT
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = if (dockLeft) edgeMargin else dm.widthPixels - capsuleWidth - edgeMargin
            y = (dm.heightPixels * 0.36f).roundToInt()
        }

        runCatching {
            windowManager.addView(capsule, params)
            floatingWidgetView = capsule
            widgetParams = params
        }
    }

    private fun toggleFloatingDrawer() {
        if (isDrawerOpen) dismissFloatingDrawer() else showFloatingDrawer()
    }

    private fun showFloatingDrawer() {
        if (floatingDrawerView != null) return
        exitScrollTuneMode()

        val drawer = FloatingMenuView(
            context = this,
            callbacks = object : FloatingMenuView.Callbacks {
                override fun onToggleEnabled(enabled: Boolean) {
                    LensSettingsRepository.updateSettings { it.copy(isFilterEnabled = enabled) }
                }

                override fun onStepSphere(delta: Float) {
                    LensSettingsRepository.updateSettings { PrescriptionCalculator.stepSphere(it, delta) }
                    val updated = LensSettingsRepository.settings.value
                    LensSettingsRepository.postHudBanner("${updated.prescription.formattedDiopterBadge()} • ${updated.filterProfile.displayName}")
                }

                override fun onSetSphere(diopters: Float) {
                    LensSettingsRepository.updateSettings { PrescriptionCalculator.setSphere(it, diopters) }
                }

                override fun onSelectScrollMode(mode: ScrollRxMode) {
                    LensSettingsRepository.updateSettings { it.copy(scrollRxMode = mode) }
                    LensSettingsRepository.postHudBanner("Scroll Mode: ${mode.displayName}")
                }

                override fun onSelectProfile(profile: OpticalFilterProfile) {
                    LensSettingsRepository.updateSettings {
                        it.copy(
                            filterProfile = profile,
                            tintIntensity = profile.defaultTintIntensity,
                            isFilterEnabled = true,
                            activePresetId = null
                        )
                    }
                    LensSettingsRepository.postHudBanner("Filter: ${profile.displayName}")
                }

                override fun onTintChanged(value: Float) {
                    LensSettingsRepository.updateSettings { it.copy(tintIntensity = value, activePresetId = null) }
                }

                override fun onVignetteChanged(value: Float) {
                    LensSettingsRepository.updateSettings { it.copy(peripheralVignette = value, activePresetId = null) }
                }

                override fun onEnterScrollTuneMode() {
                    dismissFloatingDrawer()
                    enterScrollTuneMode()
                }

                override fun onOpenFullSettings() {
                    dismissFloatingDrawer()
                    val openIntent = Intent(this@LensOverlayService, MainActivity::class.java).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP)
                    }
                    startActivity(openIntent)
                }

                override fun onStopOverlay() {
                    stopSelf()
                }

                override fun onDismissMenu() {
                    dismissFloatingDrawer()
                }
            }
        )
        drawer.bind(LensSettingsRepository.settings.value)

        val density = resources.displayMetrics.density
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.WRAP_CONTENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL or
                WindowManager.LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        ).apply {
            gravity = Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL
            y = (22 * density).roundToInt()
        }

        runCatching {
            windowManager.addView(drawer, params)
            floatingDrawerView = drawer
            isDrawerOpen = true
            floatingWidgetView?.updateState(LensSettingsRepository.settings.value, drawerOpen = true)
            LensSettingsRepository.updateRuntimeState { it.copy(isDrawerExpanded = true) }
        }
    }

    private fun dismissFloatingDrawer() {
        floatingDrawerView?.let { runCatching { windowManager.removeViewImmediate(it) } }
        floatingDrawerView = null
        isDrawerOpen = false
        floatingWidgetView?.updateState(LensSettingsRepository.settings.value, drawerOpen = false)
        LensSettingsRepository.updateRuntimeState { it.copy(isDrawerExpanded = false) }
    }

    private fun enterScrollTuneMode() {
        if (scrollTuneView != null) return
        val density = resources.displayMetrics.density
        directDialEngine.resetAccumulator()

        val tuneView = ScrollTuneOverlayView(
            context = this,
            onVerticalScrollDelta = { dy ->
                val current = LensSettingsRepository.settings.value
                val result = directDialEngine.onDirectDialDrag(
                    settings = current,
                    deltaY = dy,
                    pxPerQuarterDiopter = 34f * density
                )
                result.updatedSettings?.let { next ->
                    LensSettingsRepository.updateSettings { next }
                }
            },
            onLockAndClose = { exitScrollTuneMode() }
        )
        tuneView.bind(LensSettingsRepository.settings.value)

        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        runCatching {
            windowManager.addView(tuneView, params)
            scrollTuneView = tuneView
            LensSettingsRepository.updateRuntimeState { it.copy(isScrollTuneModeActive = true) }
        }
    }

    private fun exitScrollTuneMode() {
        scrollTuneView?.let { runCatching { windowManager.removeViewImmediate(it) } }
        scrollTuneView = null
        directDialEngine.resetAccumulator()
        LensSettingsRepository.updateRuntimeState { it.copy(isScrollTuneModeActive = false) }
    }

    private fun applyStateToOverlays(settings: LensSettings, runtime: OverlayRuntimeState) {
        filterView?.updateState(settings, runtime.dynamicScrollBoost)
        floatingWidgetView?.updateState(settings, isDrawerOpen)
        floatingDrawerView?.bind(settings)
        scrollTuneView?.bind(settings)

        // Synchronize dock side if changed from MainActivity
        widgetParams?.let { p ->
            val dm = resources.displayMetrics
            val density = dm.density
            val capsuleWidth = (42 * density).roundToInt()
            val edgeMargin = (6 * density).roundToInt()
            val targetX = if (settings.widgetDockSide == WidgetDockSide.LEFT) {
                edgeMargin
            } else {
                dm.widthPixels - capsuleWidth - edgeMargin
            }
            if (p.x != targetX && floatingWidgetView != null) {
                p.x = targetX
                runCatching { windowManager.updateViewLayout(floatingWidgetView, p) }
            }
        }

        // Flash compact HUD banner on new prescription shift
        if (settings.showDiopterHud &&
            runtime.lastHudTimestampMs > lastShownHudTimestamp &&
            runtime.lastHudMessage.isNotBlank()
        ) {
            lastShownHudTimestamp = runtime.lastHudTimestampMs
            hudView?.showMessage(runtime.lastHudMessage)
            mainHandler.removeCallbacks(hideHudRunnable)
            mainHandler.postDelayed(hideHudRunnable, 1450L)
        }

        val nm = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        nm.notify(NOTIFICATION_ID, buildNotification(settings))
    }

    private fun removeAllOverlays() {
        dismissFloatingDrawer()
        exitScrollTuneMode()
        floatingWidgetView?.let { runCatching { windowManager.removeViewImmediate(it) } }
        hudView?.let { runCatching { windowManager.removeViewImmediate(it) } }
        filterView?.let { runCatching { windowManager.removeViewImmediate(it) } }
        floatingWidgetView = null
        hudView = null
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
            Intent(this, MainActivity::class.java).apply { addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP) },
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

        val summary = if (settings.isFilterEnabled) {
            "${settings.prescription.formattedDiopterBadge()} • ${settings.filterProfile.displayName} • ${settings.scrollRxMode.shortName}"
        } else {
            "Filter paused — tap Toggle to resume"
        }

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_lens_notification)
            .setContentTitle("${getString(R.string.notification_title)} ($summary)")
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
        private const val CHANNEL_ID = "clearlens_overlay_v2_channel"
        private const val NOTIFICATION_ID = 4208

        const val ACTION_START = "com.clearlens.app.ACTION_START"
        const val ACTION_TOGGLE_ENABLED = "com.clearlens.app.ACTION_TOGGLE_ENABLED"
        const val ACTION_OPEN_SCROLL_TUNE = "com.clearlens.app.ACTION_OPEN_SCROLL_TUNE"
        const val ACTION_STOP = "com.clearlens.app.ACTION_STOP"

        fun startOverlay(context: Context) {
            val intent = Intent(context, LensOverlayService::class.java).apply { action = ACTION_START }
            context.startForegroundService(intent)
        }

        fun openScrollTune(context: Context) {
            val intent = Intent(context, LensOverlayService::class.java).apply { action = ACTION_OPEN_SCROLL_TUNE }
            context.startForegroundService(intent)
        }

        fun stopOverlay(context: Context) {
            val intent = Intent(context, LensOverlayService::class.java).apply { action = ACTION_STOP }
            context.startService(intent)
        }
    }
}
