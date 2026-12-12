package com.clearlens.app.ui

import android.Manifest
import android.content.ComponentName
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.provider.Settings
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.content.ContextCompat
import com.clearlens.app.service.ClearLensScrollService
import com.clearlens.app.service.LensOverlayService
import com.clearlens.app.ui.screens.MainDashboardScreen
import com.clearlens.app.ui.theme.ClearLensTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()
    private var hasOverlayPermission by mutableStateOf(false)
    private var isAccessibilityScrollEnabled by mutableStateOf(false)

    private val overlayPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) {
        refreshPermissions()
        if (hasOverlayPermission) {
            Toast.makeText(this, "Overlay permission granted — ready to launch ClearLens!", Toast.LENGTH_SHORT).show()
        }
    }

    private val notificationPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) {
        startFullScreenOverlay()
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        refreshPermissions()

        setContent {
            ClearLensTheme {
                val settings by viewModel.settings.collectAsState()
                val runtimeState by viewModel.runtimeState.collectAsState()

                MainDashboardScreen(
                    settings = settings,
                    runtimeState = runtimeState,
                    hasOverlayPermission = hasOverlayPermission,
                    isAccessibilityScrollEnabled = isAccessibilityScrollEnabled || runtimeState.isAccessibilityScrollConnected,
                    onRequestOverlayPermission = ::requestOverlayPermission,
                    onOpenAccessibilitySettings = ::openAccessibilitySettings,
                    onLaunchOverlay = ::launchOverlayFlow,
                    onLaunchScrollTune = {
                        if (Settings.canDrawOverlays(this)) {
                            LensOverlayService.openScrollTune(this)
                            moveTaskToBack(true)
                        } else {
                            requestOverlayPermission()
                        }
                    },
                    onStopOverlay = { LensOverlayService.stopOverlay(this) },
                    onApplyPreset = viewModel::applyPreset,
                    onStepSphere = viewModel::stepSphere,
                    onSetSphere = viewModel::setSphere,
                    onStepAdd = viewModel::stepReadingAdd,
                    onStepCylinder = viewModel::stepCylinder,
                    onSetAxis = viewModel::setAxisDegrees,
                    onSetDistance = viewModel::setReadingDistance,
                    onSetAutoCalibrate = viewModel::setAutoCalibrate,
                    onSelectProfile = viewModel::setFilterProfile,
                    onSetTintIntensity = viewModel::setTintIntensity,
                    onSetClarityContrast = viewModel::setClarityContrast,
                    onSetGlareDimming = viewModel::setGlareDimming,
                    onSetPeripheralVignette = viewModel::setPeripheralVignette,
                    onSetAstigmatismGuide = viewModel::setAstigmatismAxisGuide,
                    onSelectScrollMode = viewModel::setScrollRxMode,
                    onSetScrollSensitivity = viewModel::setScrollSensitivity,
                    onSetScrollDiopterSpan = viewModel::setScrollDiopterSpan,
                    onSetDockSide = viewModel::setWidgetDockSide,
                    onSetWidgetOpacity = viewModel::setWidgetOpacity,
                    onSetShowHud = viewModel::setShowDiopterHud,
                    onResetDefaults = viewModel::resetDefaults
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        refreshPermissions()
    }

    private fun refreshPermissions() {
        hasOverlayPermission = Settings.canDrawOverlays(this)
        isAccessibilityScrollEnabled = checkAccessibilityServiceEnabled()
    }

    private fun checkAccessibilityServiceEnabled(): Boolean {
        val expected = ComponentName(this, ClearLensScrollService::class.java).flattenToString()
        val enabled = Settings.Secure.getString(contentResolver, Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES)
            ?: return false
        return enabled.split(':').any { it.equals(expected, ignoreCase = true) }
    }

    private fun requestOverlayPermission() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
            Uri.parse("package:$packageName")
        )
        overlayPermissionLauncher.launch(intent)
    }

    private fun openAccessibilitySettings() {
        Toast.makeText(
            this,
            "Enable \"ClearLens Scroll-Rx Sync\" to link app scrolling with your filter prescription.",
            Toast.LENGTH_LONG
        ).show()
        startActivity(Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS))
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
        startFullScreenOverlay()
    }

    private fun startFullScreenOverlay() {
        LensOverlayService.startOverlay(this)
        moveTaskToBack(true)
    }
}
