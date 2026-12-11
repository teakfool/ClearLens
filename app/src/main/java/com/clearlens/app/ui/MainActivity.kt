package com.clearlens.app.ui

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.projection.MediaProjectionManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.clearlens.app.model.LensMode
import com.clearlens.app.service.LensOverlayService
import com.clearlens.app.ui.screens.MainDashboardScreen
import com.clearlens.app.ui.theme.ClearLensTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var hasOverlayPermission by mutableStateOf(false)
    private var minimizeAfterCapture = false

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        hasOverlayPermission = Settings.canDrawOverlays(this)
        if (hasOverlayPermission) {
            Toast.makeText(this, "Overlay permission granted — ready to launch ClearLens!", Toast.LENGTH_SHORT).show()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        // Proceed regardless; notification permission is optional on older/custom ROMs
        proceedLaunchOverlay()
    }

    private val mediaProjectionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK && result.data != null) {
            LensOverlayService.startWithProjection(this, result.resultCode, result.data!!)
            if (minimizeAfterCapture) {
                moveTaskToBack(true)
            }
        } else {
            // Gracefully fall back to touch-through Pinhole Reading Band so the floating widget still launches
            if (viewModel.settings.value.lensMode == LensMode.MAGNIFIER_LOUPE) {
                viewModel.setLensMode(LensMode.READING_APERTURE)
            }
            LensOverlayService.startOverlay(this)
            Toast.makeText(
                this,
                "Launched in Pinhole Reading Band mode (screen capture declined).",
                Toast.LENGTH_LONG
            ).show()
        }
        minimizeAfterCapture = false
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        hasOverlayPermission = Settings.canDrawOverlays(this)

        handleIncomingIntent(intent)

        setContent {
            ClearLensTheme {
                val settings by viewModel.settings.collectAsState()
                val runtimeState by viewModel.runtimeState.collectAsState()

                MainDashboardScreen(
                    settings = settings,
                    runtimeState = runtimeState,
                    hasOverlayPermission = hasOverlayPermission,
                    onRequestOverlayPermission = ::requestOverlayPermission,
                    onLaunchOverlay = ::launchOverlayFlow,
                    onStopOverlay = { LensOverlayService.stopOverlay(this) },
                    onApplyPreset = viewModel::applyPreset,
                    onStepSphere = viewModel::stepSphere,
                    onStepAdd = viewModel::stepReadingAdd,
                    onStepCylinder = viewModel::stepCylinder,
                    onSetAxis = viewModel::setAxisDegrees,
                    onSetDistance = viewModel::setReadingDistance,
                    onSetAutoCalibrate = viewModel::setAutoCalibrate,
                    onSelectLensMode = { mode ->
                        viewModel.setLensMode(mode)
                        if (mode == LensMode.MAGNIFIER_LOUPE &&
                            runtimeState.isServiceRunning &&
                            !runtimeState.isLiveCaptureActive
                        ) {
                            requestMediaProjection(minimizeOnSuccess = false)
                        }
                    },
                    onSetMagnification = viewModel::setMagnification,
                    onSetEdgeSharpening = viewModel::setEdgeSharpening,
                    onSetContrastBoost = viewModel::setContrastBoost,
                    onSelectColorPreset = viewModel::setColorPreset,
                    onSetTintIntensity = viewModel::setTintIntensity,
                    onSetGlareDimming = viewModel::setGlareDimming,
                    onSetApertureHeight = viewModel::setApertureHeight,
                    onSetApertureCenter = viewModel::setApertureVerticalCenter,
                    onSetApertureSurround = viewModel::setApertureSurroundOpacity,
                    onSetWidgetOpacity = viewModel::setWidgetOpacity,
                    onResetDefaults = viewModel::resetDefaults
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIncomingIntent(intent)
    }

    override fun onResume() {
        super.onResume()
        hasOverlayPermission = Settings.canDrawOverlays(this)
    }

    private fun handleIncomingIntent(intent: Intent?) {
        if (intent?.action == ACTION_REQUEST_LIVE_CAPTURE) {
            if (Settings.canDrawOverlays(this)) {
                requestMediaProjection(minimizeOnSuccess = true)
            } else {
                requestOverlayPermission()
            }
        }
    }

    private fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlayPermissionLauncher.launch(intent)
    }

    private fun launchOverlayFlow() {
        if (!Settings.canDrawOverlays(this)) {
            requestOverlayPermission()
            return
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            return
        }
        proceedLaunchOverlay()
    }

    private fun proceedLaunchOverlay() {
        val currentMode = viewModel.settings.value.lensMode
        if (currentMode.requiresScreenCapture && !viewModel.runtimeState.value.isLiveCaptureActive) {
            requestMediaProjection(minimizeOnSuccess = true)
        } else {
            LensOverlayService.startOverlay(this)
            // Send app to background so the user immediately sees the floating widget over their home/reading app
            moveTaskToBack(true)
        }
    }

    private fun requestMediaProjection(minimizeOnSuccess: Boolean) {
        minimizeAfterCapture = minimizeOnSuccess
        val projectionManager = getSystemService(Context.MEDIA_PROJECTION_SERVICE) as MediaProjectionManager
        mediaProjectionLauncher.launch(projectionManager.createScreenCaptureIntent())
    }

    companion object {
        const val ACTION_REQUEST_LIVE_CAPTURE = "com.clearlens.app.ACTION_REQUEST_LIVE_CAPTURE"
    }
}
