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
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Tune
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
import com.clearlens.app.model.BuiltInPresets
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OpticalFilterProfile
import com.clearlens.app.model.OverlayRuntimeState
import com.clearlens.app.model.ScrollRxMode
import com.clearlens.app.model.VisionPreset
import com.clearlens.app.model.WidgetDockSide
import com.clearlens.app.ui.theme.AmberGold
import com.clearlens.app.ui.theme.AmberSoft
import com.clearlens.app.ui.theme.EmeraldDeep
import com.clearlens.app.ui.theme.EmeraldPrimary
import com.clearlens.app.ui.theme.EmeraldSoft
import com.clearlens.app.ui.theme.InkPrimary
import com.clearlens.app.ui.theme.InkSecondary
import com.clearlens.app.ui.theme.IvoryCard
import com.clearlens.app.ui.theme.LinenBackground
import com.clearlens.app.ui.theme.SandBorder
import com.clearlens.app.ui.theme.SandSurface
import com.clearlens.app.ui.theme.TerracottaStop
import kotlin.math.roundToInt

@Composable
fun MainDashboardScreen(
    settings: LensSettings,
    runtimeState: OverlayRuntimeState,
    hasOverlayPermission: Boolean,
    isAccessibilityScrollEnabled: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onOpenAccessibilitySettings: () -> Unit,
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
    onSelectProfile: (OpticalFilterProfile) -> Unit,
    onSetTintIntensity: (Float) -> Unit,
    onSetClarityContrast: (Float) -> Unit,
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
    var selectedTab by remember { mutableIntStateOf(0) }
    var previewEnabled by remember { mutableStateOf(true) }
    var showInfoDialog by remember { mutableStateOf(false) }

    if (showInfoDialog) {
        OpticalInfoDialogV2(onDismiss = { showInfoDialog = false })
    }

    val tabs = listOf("Prescription", "Optical Filter", "Scroll & Widget")

    Scaffold(
        containerColor = LinenBackground,
        bottomBar = {
            Surface(
                color = IvoryCard,
                shadowElevation = 10.dp,
                border = BorderStroke(1.dp, SandBorder)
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
                            border = BorderStroke(1.5.dp, EmeraldPrimary),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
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
                                containerColor = TerracottaStop,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Stop Filter", fontSize = 15.5.sp, fontWeight = FontWeight.ExtraBold)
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
                                containerColor = EmeraldPrimary,
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (hasOverlayPermission) {
                                    "Launch Full-Screen Filter"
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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // 1. Clean Optical Studio Top Bar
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
                                color = InkPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (runtimeState.isServiceRunning) EmeraldSoft else AmberSoft,
                                border = BorderStroke(
                                    1.dp,
                                    if (runtimeState.isServiceRunning) EmeraldPrimary else AmberGold
                                )
                            ) {
                                Text(
                                    text = if (runtimeState.isServiceRunning) "ACTIVE" else "v2.0",
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (runtimeState.isServiceRunning) EmeraldDeep else Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                                )
                            }
                        }
                        Text(
                            text = "Full-Screen Prescription Filter • Scroll-Rx Engine",
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        IconButton(
                            onClick = onResetDefaults,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(IvoryCard)
                                .border(1.dp, SandBorder, CircleShape)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = "Reset defaults", tint = InkSecondary)
                        }
                        IconButton(
                            onClick = { showInfoDialog = true },
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(IvoryCard)
                                .border(1.dp, SandBorder, CircleShape)
                        ) {
                            Icon(Icons.Rounded.Info, contentDescription = "How ClearLens works", tint = EmeraldPrimary)
                        }
                    }
                }
            }

            // 2. Hero Espresso Optical Stage + Interactive Horizontal Diopter Dial
            item {
                OpticalStageHeroCard(
                    settings = settings,
                    previewEnabled = previewEnabled,
                    onTogglePreview = { previewEnabled = !previewEnabled },
                    onStepSphere = onStepSphere,
                    onSetSphere = onSetSphere
                )
            }

            // 3. Compact Permission & Scroll-Sync Status Strip
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PermissionBadge(
                        label = if (hasOverlayPermission) "Overlay: Ready" else "Grant Overlay",
                        ok = hasOverlayPermission,
                        onClick = if (!hasOverlayPermission) onRequestOverlayPermission else null,
                        modifier = Modifier.weight(1f)
                    )
                    PermissionBadge(
                        label = if (isAccessibilityScrollEnabled) "Scroll-Rx: Linked" else "Enable Scroll-Rx",
                        ok = isAccessibilityScrollEnabled,
                        onClick = onOpenAccessibilitySettings,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // 4. 3-Tab Segmented Workspace Switcher
            item {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = SandSurface,
                    border = BorderStroke(1.dp, SandBorder),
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
                                    .background(if (selected) EmeraldPrimary else Color.Transparent)
                                    .clickable { selectedTab = idx }
                                    .padding(vertical = 10.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selected) Color.White else InkSecondary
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
                            subtitle = "Fine-tune Sphere, Reading ADD, Cylinder & Axis in 0.25D steps",
                            trailing = {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = "Auto",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = EmeraldPrimary
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Switch(
                                        checked = settings.autoCalibrateFromRx,
                                        onCheckedChange = onSetAutoCalibrate,
                                        colors = SwitchDefaults.colors(
                                            checkedThumbColor = Color.White,
                                            checkedTrackColor = EmeraldPrimary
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
                                        .background(EmeraldSoft)
                                        .border(1.dp, EmeraldPrimary.copy(alpha = 0.35f), RoundedCornerShape(16.dp))
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = "EFFECTIVE RX",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldDeep
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = rx.formattedDiopterBadge(),
                                        fontSize = 22.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = EmeraldPrimary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "Axis ${rx.axisDegrees}° • ${rx.readingDistanceCm} cm",
                                        fontSize = 11.sp,
                                        color = EmeraldDeep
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
                                accentColor = EmeraldPrimary
                            )
                            StudioSliderRow(
                                label = "Holding Distance",
                                valueText = "${rx.readingDistanceCm} cm",
                                value = rx.readingDistanceCm.toFloat(),
                                valueRange = 20f..50f,
                                onValueChange = { onSetDistance(it.roundToInt()) },
                                accentColor = AmberGold
                            )
                        }
                    }

                    item {
                        StudioCard(
                            title = "Quick Prescription Presets",
                            subtitle = "Tap any profile to configure your full-screen filter instantly"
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
                                                color = if (selected) EmeraldSoft else SandSurface,
                                                border = BorderStroke(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) EmeraldPrimary else SandBorder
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
                                                        color = if (selected) EmeraldDeep else InkPrimary
                                                    )
                                                    Text(
                                                        text = preset.subtitle,
                                                        fontSize = 11.5.sp,
                                                        color = InkSecondary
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
                    // TAB 2: OPTICAL FILTER
                    item {
                        StudioCard(
                            title = "Full-Screen Optical Tint Profiles",
                            subtitle = "Applies edge-to-edge across your entire phone display"
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OpticalFilterProfile.entries.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        pair.forEach { profile ->
                                            val selected = settings.filterProfile == profile
                                            Surface(
                                                shape = RoundedCornerShape(14.dp),
                                                color = if (selected) EmeraldSoft else SandSurface,
                                                border = BorderStroke(
                                                    width = if (selected) 1.5.dp else 1.dp,
                                                    color = if (selected) EmeraldPrimary else SandBorder
                                                ),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable { onSelectProfile(profile) }
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(22.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                Color(profile.tintRed, profile.tintGreen, profile.tintBlue)
                                                            )
                                                            .border(1.dp, InkPrimary.copy(alpha = 0.25f), CircleShape)
                                                    )
                                                    Spacer(modifier = Modifier.width(9.dp))
                                                    Text(
                                                        text = profile.displayName,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (selected) EmeraldDeep else InkPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item {
                        StudioCard(
                            title = "Full-Screen Clarity & Glare Controls",
                            subtitle = "Fine-tune spectral tint, contrast veil, and peripheral glare reduction"
                        ) {
                            StudioSliderRow(
                                label = "Filter Tint Depth",
                                valueText = "${(settings.tintIntensity * 100).roundToInt()}%",
                                value = settings.tintIntensity,
                                valueRange = 0f..0.80f,
                                onValueChange = onSetTintIntensity,
                                accentColor = AmberGold
                            )
                            StudioSliderRow(
                                label = "Optical Clarity & Contrast",
                                valueText = "${(settings.clarityContrast * 100).roundToInt()}%",
                                value = settings.clarityContrast,
                                valueRange = 0f..1f,
                                onValueChange = onSetClarityContrast,
                                accentColor = EmeraldPrimary
                            )
                            StudioSliderRow(
                                label = "Anti-Glare Luminance Cut",
                                valueText = "${(settings.glareDimming * 100).roundToInt()}%",
                                value = settings.glareDimming,
                                valueRange = 0f..0.70f,
                                onValueChange = onSetGlareDimming,
                                accentColor = AmberGold
                            )
                            StudioSliderRow(
                                label = "Peripheral Focus Vignette",
                                valueText = "${(settings.peripheralVignette * 100).roundToInt()}%",
                                value = settings.peripheralVignette,
                                valueRange = 0f..0.80f,
                                onValueChange = onSetPeripheralVignette,
                                accentColor = EmeraldPrimary
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SandSurface)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Astigmatism Meridian Guide",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Show subtle edge ticks aligned to Axis ${settings.prescription.axisDegrees}°",
                                        fontSize = 11.5.sp,
                                        color = InkSecondary
                                    )
                                }
                                Switch(
                                    checked = settings.astigmatismAxisGuide,
                                    onCheckedChange = onSetAstigmatismGuide,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EmeraldPrimary
                                    )
                                )
                            }
                        }
                    }
                }

                else -> {
                    // TAB 3: SCROLL & WIDGET
                    item {
                        StudioCard(
                            title = "Scroll-Linked Prescription Engine",
                            subtitle = "Scroll naturally inside your phone & apps while ClearLens shifts your filter Rx",
                            trailing = {
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (isAccessibilityScrollEnabled) EmeraldSoft else AmberSoft,
                                    modifier = Modifier.clickable(onClick = onOpenAccessibilitySettings)
                                ) {
                                    Text(
                                        text = if (isAccessibilityScrollEnabled) "Linked ✓" else "Connect",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isAccessibilityScrollEnabled) EmeraldDeep else Color(0xFF92400E),
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                ScrollRxMode.entries.forEach { mode ->
                                    val selected = settings.scrollRxMode == mode
                                    Surface(
                                        shape = RoundedCornerShape(14.dp),
                                        color = if (selected) EmeraldSoft else SandSurface,
                                        border = BorderStroke(
                                            if (selected) 1.5.dp else 1.dp,
                                            if (selected) EmeraldPrimary else SandBorder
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
                                                color = if (selected) EmeraldDeep else InkPrimary
                                            )
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = mode.description,
                                                fontSize = 12.sp,
                                                lineHeight = 16.sp,
                                                color = InkSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            StudioSliderRow(
                                label = "Scroll-to-Rx Sensitivity",
                                valueText = "${(settings.scrollSensitivity * 100).roundToInt()}%",
                                value = settings.scrollSensitivity,
                                valueRange = 0.10f..1.0f,
                                onValueChange = onSetScrollSensitivity,
                                accentColor = EmeraldPrimary
                            )
                            StudioSliderRow(
                                label = "Live App-Scroll Diopter Span",
                                valueText = "±${"%.2f".format(settings.scrollDiopterSpan)}D",
                                value = settings.scrollDiopterSpan,
                                valueRange = 0.50f..3.00f,
                                onValueChange = onSetScrollDiopterSpan,
                                accentColor = AmberGold
                            )

                            if (!isAccessibilityScrollEnabled) {
                                Spacer(modifier = Modifier.height(8.dp))
                                OutlinedButton(
                                    onClick = onOpenAccessibilitySettings,
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    border = BorderStroke(1.2.dp, EmeraldPrimary),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = EmeraldPrimary)
                                ) {
                                    Icon(Icons.Rounded.Tune, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text("Enable ClearLens Scroll-Rx Sync in Settings", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    item {
                        StudioCard(
                            title = "Floating Edge Capsule Widget",
                            subtitle = "Slide vertically on the capsule to dial Rx, tap for bottom drawer, long-press to move"
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                WidgetDockSide.entries.forEach { side ->
                                    val selected = settings.widgetDockSide == side
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = if (selected) EmeraldPrimary else SandSurface,
                                        border = BorderStroke(1.dp, if (selected) EmeraldPrimary else SandBorder),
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
                                                color = if (selected) Color.White else InkPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))

                            StudioSliderRow(
                                label = "Capsule Opacity",
                                valueText = "${(settings.widgetOpacity * 100).roundToInt()}%",
                                value = settings.widgetOpacity,
                                valueRange = 0.22f..0.95f,
                                onValueChange = onSetWidgetOpacity,
                                accentColor = EmeraldPrimary
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(SandSurface)
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Top Diopter HUD Toast",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp,
                                        color = InkPrimary
                                    )
                                    Text(
                                        text = "Briefly show active Rx pill while scrolling",
                                        fontSize = 11.5.sp,
                                        color = InkSecondary
                                    )
                                }
                                Switch(
                                    checked = settings.showDiopterHud,
                                    onCheckedChange = onSetShowHud,
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = Color.White,
                                        checkedTrackColor = EmeraldPrimary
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
private fun PermissionBadge(
    label: String,
    ok: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (ok) EmeraldSoft else AmberSoft,
        border = BorderStroke(1.dp, if (ok) EmeraldPrimary.copy(alpha = 0.5f) else AmberGold),
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (ok) EmeraldPrimary else AmberGold,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (ok) EmeraldDeep else Color(0xFF92400E)
            )
        }
    }
}
