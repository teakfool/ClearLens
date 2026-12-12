package com.clearlens.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clearlens.app.model.AppThemeMode
import com.clearlens.app.model.BuiltInPresets
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OpticalFilterProfile
import com.clearlens.app.model.OverlayRuntimeState
import com.clearlens.app.model.ScrollRxMode
import com.clearlens.app.model.VisionPreset
import com.clearlens.app.model.WidgetDockSide
import com.clearlens.app.ui.theme.LocalClearLensPalette
import kotlin.math.roundToInt

@Composable
fun MainDashboardScreen(
    settings: LensSettings,
    runtimeState: OverlayRuntimeState,
    hasOverlayPermission: Boolean,
    hasSystemFontPermission: Boolean,
    isAccessibilityEnabled: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onRequestSystemFontPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
    onToggleQuickTheme: (Boolean) -> Unit,
    onSelectThemeMode: (AppThemeMode) -> Unit,
    onLaunchOverlay: () -> Unit,
    onLaunchScrollTune: () -> Unit,
    onStopOverlay: () -> Unit,
    onApplyPreset: (VisionPreset) -> Unit,
    onStepSphere: (Float) -> Unit,
    onSetSphere: (Float) -> Unit,
    onStepAdd: (Float) -> Unit,
    onStepCylinder: (Float) -> Unit,
    onSetAxis: (Int) -> Unit,
    onSetDistance: (Int) -> Unit,
    onSetAutoCalibrate: (Boolean) -> Unit,
    onSetSystemFontEnabled: (Boolean) -> Unit,
    onSetSystemFontScale: (Float) -> Unit,
    onSetGpuZoomEnabled: (Boolean) -> Unit,
    onSetGpuZoomScale: (Float) -> Unit,
    onSetColorFilterEnabled: (Boolean) -> Unit,
    onSelectProfile: (OpticalFilterProfile) -> Unit,
    onSetTintIntensity: (Float) -> Unit,
    onSetGlareDimming: (Float) -> Unit,
    onSetPeripheralVignette: (Float) -> Unit,
    onSetAstigmatismGuide: (Boolean) -> Unit,
    onSelectScrollMode: (ScrollRxMode) -> Unit,
    onSetScrollSensitivity: (Float) -> Unit,
    onSetScrollDiopterSpan: (Float) -> Unit,
    onSetDockSide: (WidgetDockSide) -> Unit,
    onSetWidgetOpacity: (Float) -> Unit,
    onSetShowHud: (Boolean) -> Unit,
    onResetDefaults: () -> Unit
) {
    val p = LocalClearLensPalette.current
    var selectedTab by remember { mutableIntStateOf(0) }
    var previewEnabled by remember { mutableStateOf(true) }
    var showInfoDialog by remember { mutableStateOf(false) }

    if (showInfoDialog) {
        OpticalInfoDialogV3(onDismiss = { showInfoDialog = false })
    }

    val tabs = listOf("Prescription", "Font & Zoom", "Scroll & Theme")

    Scaffold(
        containerColor = p.background,
        bottomBar = {
            Surface(
                color = p.card,
                shadowElevation = if (p.isDark) 0.dp else 10.dp,
                border = BorderStroke(1.dp, p.border)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (runtimeState.isServiceRunning) {
                        OutlinedButton(
                            onClick = onLaunchScrollTune,
                            modifier = Modifier.height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            border = BorderStroke(1.5.dp, p.skyPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = p.skyDeep)
                        ) {
                            Icon(Icons.Rounded.SwapVert, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Scroll Tune", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = onStopOverlay,
                            modifier = Modifier
                                .weight(1f)
                                .height(52.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = p.stopAccent,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop & Restore", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
                        }
                    } else {
                        Button(
                            onClick = {
                                if (hasOverlayPermission) onLaunchOverlay() else onRequestOverlayPermission()
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = p.skyPrimary,
                                contentColor = p.onSkyPrimary
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasOverlayPermission) {
                                    "Launch ClearLens Overlay"
                                } else {
                                    "Grant Overlay Permission"
                                },
                                fontSize = 16.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            // 1. Clean Light Blue & White Studio Header with 1-Tap Light/Dark Theme Switch
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "ClearLens",
                                style = MaterialTheme.typography.headlineMedium,
                                color = p.inkPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = p.skySoft,
                                border = BorderStroke(1.dp, p.skyPrimary)
                            ) {
                                Text(
                                    text = if (runtimeState.isServiceRunning) "ACTIVE" else "v3.0",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = p.skyDeep,
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "Real System Font, GPU Zoom & Optical Filter",
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.inkSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        IconButton(
                            onClick = { onToggleQuickTheme(p.isDark) },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(p.card)
                                .border(1.dp, p.border, CircleShape)
                        ) {
                            Icon(
                                imageVector = if (p.isDark) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle Light or Dark Theme",
                                tint = p.skyPrimary
                            )
                        }
                        IconButton(
                            onClick = onResetDefaults,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(p.card)
                                .border(1.dp, p.border, CircleShape)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset defaults", tint = p.inkSecondary)
                        }
                        IconButton(
                            onClick = { showInfoDialog = true },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(p.card)
                                .border(1.dp, p.border, CircleShape)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = "How ClearLens works", tint = p.skyDeep)
                        }
                    }
                }
            }

            // 2. Hero Midnight Sapphire Optical Stage + Live Font/Zoom Preview & Diopter Dial
            item {
                OpticalStageHeroCard(
                    settings = settings,
                    previewEnabled = previewEnabled,
                    onTogglePreview = { previewEnabled = !previewEnabled },
                    onStepSphere = onStepSphere,
                    onSetSphere = onSetSphere
                )
            }

            // 3. 3-Pill Cross-App Permission & Engine Readiness Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    EngineStatusPill(
                        label = if (hasOverlayPermission) "Overlay ✓" else "Overlay",
                        ok = hasOverlayPermission,
                        onClick = if (!hasOverlayPermission) onRequestOverlayPermission else null,
                        modifier = Modifier.weight(1f)
                    )
                    EngineStatusPill(
                        label = if (hasSystemFontPermission) "Font Scale ✓" else "Enable Font",
                        ok = hasSystemFontPermission,
                        onClick = onRequestSystemFontPermission,
                        modifier = Modifier.weight(1f)
                    )
                    EngineStatusPill(
                        label = if (isAccessibilityEnabled) "GPU Zoom ✓" else "Enable Zoom",
                        ok = isAccessibilityEnabled,
                        onClick = onOpenAccessibilitySettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. 3-Tab Segmented Workspace Switcher
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = p.surfaceSoft,
                    border = BorderStroke(1.dp, p.border),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tabs.forEachIndexed { idx, label ->
                            val selected = selectedTab == idx
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (selected) p.skyPrimary else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) p.onSkyPrimary else p.inkSecondary
                                )
                            }
                        }
                    }
                }
            }

            // 5. Active Tab Content
            when (selectedTab) {
                0 -> {
                    // TAB 1: PRESCRIPTION
                    item {
                        StudioCard(
                            title = "Eyeglass Prescription (Rx)",
                            subtitle = "Automatically scales real browser fonts & GPU zoom in 0.25D steps",
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Auto",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = p.skyDeep
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Switch(
                                        checked = settings.autoCalibrateFromRx,
                                        onCheckedChange = onSetAutoCalibrate,
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = p.onSkyPrimary,
                                            checkedTrackColor = p.skyPrimary
                                        )
                                    )
                                }
                            }
                        ) {
                            val rx = settings.prescription
                            val sphSign = if (rx.sphereDiopters >= 0f) "+" else ""
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OptometryStepperCard(
                                    label = "SPHERE (SPH)",
                                    valueText = "$sphSign${"%.2f".format(rx.sphereDiopters)}",
                                    caption = if (rx.sphereDiopters >= 0f) "Reading / Plus" else "Myopia / Minus",
                                    onDecrement = { onStepSphere(-0.25f) },
                                    onIncrement = { onStepSphere(+0.25f) },
                                    modifier = Modifier.weight(1f)
                                )
                                OptometryStepperCard(
                                    label = "READING ADD",
                                    valueText = "+${"%.2f".format(rx.readingAddDiopters)}",
                                    caption = "Near-vision boost",
                                    onDecrement = { onStepAdd(-0.25f) },
                                    onIncrement = { onStepAdd(+0.25f) },
                                    modifier = Modifier.weight(1f)
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                OptometryStepperCard(
                                    label = "CYLINDER (CYL)",
                                    valueText = "${"%.2f".format(rx.cylinderDiopters)}",
                                    caption = "Astigmatism",
                                    onDecrement = { onStepCylinder(-0.25f) },
                                    onIncrement = { onStepCylinder(+0.25f) },
                                    modifier = Modifier.weight(1f)
                                )
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(p.skySoft)
                                        .border(1.dp, p.skyPrimary.copy(alpha = 0.45f), RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "EFFECTIVE RX",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = p.skyDeep
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = rx.formattedDiopterBadge(),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = p.skyPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Font ${"%.2f".format(settings.systemFontScale)}x • ${rx.readingDistanceCm} cm",
                                        fontSize = 11.sp,
                                        color = p.skyDeep
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            StudioSliderRow(
                                label = "Astigmatism Axis",
                                valueText = "${rx.axisDegrees}°",
                                value = rx.axisDegrees.toFloat(),
                                valueRange = 0f..180f,
                                onValueChange = { onSetAxis(it.roundToInt()) },
                                accentColor = p.skyPrimary
                            )
                            StudioSliderRow(
                                label = "Holding Distance",
                                valueText = "${rx.readingDistanceCm} cm",
                                value = rx.readingDistanceCm.toFloat(),
                                valueRange = 20f..50f,
                                onValueChange = { onSetDistance(it.roundToInt()) },
                                accentColor = p.skyDeep
                            )
                        }
                    }

                    item {
                        StudioCard(
                            title = "Quick Reading Presets",
                            subtitle = "One-tap prescription profiles calibrated for browsers & apps"
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                BuiltInPresets.all.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { preset ->
                                            val selected = settings.activePresetId == preset.id
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (selected) p.skySoft else p.surfaceSoft,
                                                border = BorderStroke(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) p.skyPrimary else p.border
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { onApplyPreset(preset) }
                                            ) {
                                                Column(modifier = Modifier.padding(12.dp)) {
                                                    Text(
                                                        text = preset.title,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        fontSize = 14.sp,
                                                        color = if (selected) p.skyDeep else p.inkPrimary
                                                    )
                                                    Text(
                                                        text = preset.subtitle,
                                                        fontSize = 11.5.sp,
                                                        color = p.inkSecondary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                1 -> {
                    // TAB 2: FONT & ZOOM (Real Cross-App Browser Font & GPU Magnification!)
                    item {
                        StudioCard(
                            title = "System-Wide Font Scaling",
                            subtitle = "Actually enlarges text in Chrome, browsers, Messages & all apps (auto-restores on Stop)",
                            trailing = {
                                Switch(
                                    checked = settings.systemFontScaleEnabled,
                                    onCheckedChange = onSetSystemFontEnabled,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = p.onSkyPrimary,
                                        checkedTrackColor = p.skyPrimary
                                    )
                                )
                            }
                        ) {
                            StudioSliderRow(
                                label = "Browser & System Font Size",
                                valueText = "${"%.2f".format(settings.systemFontScale)}x",
                                value = settings.systemFontScale,
                                valueRange = 1.00f..2.00f,
                                onValueChange = onSetSystemFontScale,
                                accentColor = p.skyPrimary
                            )
                            if (!hasSystemFontPermission) {
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = onRequestSystemFontPermission,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.3.dp, p.skyPrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.skyDeep)
                                ) {
                                    Text("Grant \"Modify System Settings\" for Real Browser Fonts", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        StudioCard(
                            title = "Hardware Full-Screen GPU Zoom",
                            subtitle = "Uses Android's native 60–120 fps display magnifier across websites, PDFs & images",
                            trailing = {
                                Switch(
                                    checked = settings.hardwareOpticalZoomEnabled,
                                    onCheckedChange = onSetGpuZoomEnabled,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = p.onSkyPrimary,
                                        checkedTrackColor = p.skyPrimary
                                    )
                                )
                            }
                        ) {
                            StudioSliderRow(
                                label = "Full-Screen Optical Zoom",
                                valueText = "${"%.2f".format(settings.hardwareOpticalZoomScale)}x",
                                value = settings.hardwareOpticalZoomScale,
                                valueRange = 1.00f..3.00f,
                                onValueChange = onSetGpuZoomScale,
                                accentColor = p.skyDeep
                            )
                            if (!isAccessibilityEnabled) {
                                Spacer(modifier = Modifier.height(6.dp))
                                OutlinedButton(
                                    onClick = onOpenAccessibilitySettings,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.3.dp, p.skyPrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = p.skyDeep)
                                ) {
                                    Text("Enable ClearLens GPU Zoom & Scroll-Rx Service", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        StudioCard(
                            title = "Optional Clarity & Glare Veil",
                            subtitle = "Turn off for pure font + zoom with zero screen tint, or pick a subtle comfort glaze",
                            trailing = {
                                Switch(
                                    checked = settings.colorFilterEnabled,
                                    onCheckedChange = onSetColorFilterEnabled,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = p.onSkyPrimary,
                                        checkedTrackColor = p.skyPrimary
                                    )
                                )
                            }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OpticalFilterProfile.entries.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { profile ->
                                            val selected = settings.filterProfile == profile && settings.colorFilterEnabled
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (selected) p.skySoft else p.surfaceSoft,
                                                border = BorderStroke(
                                                    if (selected) 1.5.dp else 1.dp,
                                                    if (selected) p.skyPrimary else p.border
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { onSelectProfile(profile) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(11.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(20.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                Color(profile.tintRed, profile.tintGreen, profile.tintBlue)
                                                            )
                                                            .border(1.dp, p.inkSecondary.copy(alpha = 0.35f), CircleShape)
                                                    )
                                                    Spacer(modifier = Modifier.width(8.dp))
                                                    Text(
                                                        text = profile.displayName,
                                                        fontSize = 12.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) p.skyDeep else p.inkPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            StudioSliderRow(
                                label = "Tint Depth",
                                valueText = "${(settings.tintIntensity * 100).roundToInt()}%",
                                value = settings.tintIntensity,
                                valueRange = 0f..0.80f,
                                onValueChange = onSetTintIntensity,
                                accentColor = p.skyPrimary
                            )
                            StudioSliderRow(
                                label = "Anti-Glare Attenuation",
                                valueText = "${(settings.glareDimming * 100).roundToInt()}%",
                                value = settings.glareDimming,
                                valueRange = 0f..0.70f,
                                onValueChange = onSetGlareDimming,
                                accentColor = p.skyDeep
                            )
                            StudioSliderRow(
                                label = "Peripheral Focus Vignette",
                                valueText = "${(settings.peripheralVignette * 100).roundToInt()}%",
                                value = settings.peripheralVignette,
                                valueRange = 0f..0.80f,
                                onValueChange = onSetPeripheralVignette,
                                accentColor = p.skyPrimary
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(p.surfaceSoft)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Astigmatism Axis Guide",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = p.inkPrimary
                                    )
                                    Text(
                                        text = "Subtle edge ticks aligned to ${settings.prescription.axisDegrees}°",
                                        fontSize = 11.5.sp,
                                        color = p.inkSecondary
                                    )
                                }
                                Switch(
                                    checked = settings.astigmatismAxisGuide,
                                    onCheckedChange = onSetAstigmatismGuide,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = p.onSkyPrimary,
                                        checkedTrackColor = p.skyPrimary
                                    )
                                )
                            }
                        }
                    }
                }

                else -> {
                    // TAB 3: SCROLL & THEME
                    item {
                        StudioCard(
                            title = "App & Widget Theme",
                            subtitle = "Switch between Light Blue & White or Dark Sapphire across the app and floating controls"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AppThemeMode.entries.forEach { mode ->
                                    val selected = settings.themeMode == mode
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) p.skyPrimary else p.surfaceSoft,
                                        border = BorderStroke(1.dp, if (selected) p.skyPrimary else p.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onSelectThemeMode(mode) }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 11.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = mode.displayName,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 13.sp,
                                                color = if (selected) p.onSkyPrimary else p.inkPrimary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        StudioCard(
                            title = "Scroll-Linked Prescription Engine",
                            subtitle = "Adapt optical zoom & font scaling dynamically while scrolling inside browsers & apps"
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ScrollRxMode.entries.forEach { mode ->
                                    val selected = settings.scrollRxMode == mode
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) p.skySoft else p.surfaceSoft,
                                        border = BorderStroke(
                                            if (selected) 1.5.dp else 1.dp,
                                            if (selected) p.skyPrimary else p.border
                                        ),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onSelectScrollMode(mode) }
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp)) {
                                            Text(
                                                text = mode.displayName,
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp,
                                                color = if (selected) p.skyDeep else p.inkPrimary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = mode.description,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                color = p.inkSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            StudioSliderRow(
                                label = "Scroll-to-Rx Sensitivity",
                                valueText = "${(settings.scrollSensitivity * 100).roundToInt()}%",
                                value = settings.scrollSensitivity,
                                valueRange = 0.10f..1.0f,
                                onValueChange = onSetScrollSensitivity,
                                accentColor = p.skyPrimary
                            )
                            StudioSliderRow(
                                label = "Live App-Scroll Diopter Span",
                                valueText = "±${"%.2f".format(settings.scrollDiopterSpan)}D",
                                value = settings.scrollDiopterSpan,
                                valueRange = 0.50f..3.00f,
                                onValueChange = onSetScrollDiopterSpan,
                                accentColor = p.skyDeep
                            )
                        }
                    }

                    item {
                        StudioCard(
                            title = "Floating Edge Capsule Widget",
                            subtitle = "Slide vertically to adjust Rx, tap to open drawer, long-press to move"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WidgetDockSide.entries.forEach { side ->
                                    val selected = settings.widgetDockSide == side
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) p.skyPrimary else p.surfaceSoft,
                                        border = BorderStroke(1.dp, if (selected) p.skyPrimary else p.border),
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { onSetDockSide(side) }
                                    ) {
                                        Box(
                                            modifier = Modifier.padding(vertical = 10.dp),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Text(
                                                text = side.displayName,
                                                fontWeight = FontWeight.Bold,
                                                fontSize = 13.sp,
                                                color = if (selected) p.onSkyPrimary else p.inkPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            StudioSliderRow(
                                label = "Capsule Opacity",
                                valueText = "${(settings.widgetOpacity * 100).roundToInt()}%",
                                value = settings.widgetOpacity,
                                valueRange = 0.22f..0.95f,
                                onValueChange = onSetWidgetOpacity,
                                accentColor = p.skyPrimary
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(p.surfaceSoft)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Top Diopter HUD Toast",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = p.inkPrimary
                                    )
                                    Text(
                                        text = "Show live Rx, font & zoom pill while scrolling",
                                        fontSize = 11.5.sp,
                                        color = p.inkSecondary
                                    )
                                }
                                Switch(
                                    checked = settings.showDiopterHud,
                                    onCheckedChange = onSetShowHud,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = p.onSkyPrimary,
                                        checkedTrackColor = p.skyPrimary
                                    )
                                )
                            }
                        }
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun EngineStatusPill(
    label: String,
    ok: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val p = LocalClearLensPalette.current
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = if (ok) p.skySoft else p.warningBg,
        border = BorderStroke(1.dp, if (ok) p.skyPrimary.copy(alpha = 0.6f) else p.warningAccent),
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (ok) p.skyDeep else p.warningAccent,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.ExtraBold,
                color = if (ok) p.skyDeep else p.warningInk,
                maxLines = 1
            )
        }
    }
}
