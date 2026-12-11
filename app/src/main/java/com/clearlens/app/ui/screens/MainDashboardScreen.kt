package com.clearlens.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoFixHigh
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FilterCenterFocus
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clearlens.app.model.BuiltInPresets
import com.clearlens.app.model.ColorFilterPreset
import com.clearlens.app.model.LensMode
import com.clearlens.app.model.LensSettings
import com.clearlens.app.model.OverlayRuntimeState
import com.clearlens.app.model.VisionPreset
import com.clearlens.app.ui.theme.OpticalAmber
import com.clearlens.app.ui.theme.OpticalBg
import com.clearlens.app.ui.theme.OpticalBorder
import com.clearlens.app.ui.theme.OpticalCoral
import com.clearlens.app.ui.theme.OpticalCyan
import com.clearlens.app.ui.theme.OpticalSurface
import com.clearlens.app.ui.theme.OpticalSurfaceElevated
import com.clearlens.app.ui.theme.OpticalTeal
import com.clearlens.app.ui.theme.OpticalTextPrimary
import com.clearlens.app.ui.theme.OpticalTextSecondary
import kotlin.math.roundToInt

@Composable
fun MainDashboardScreen(
    settings: LensSettings,
    runtimeState: OverlayRuntimeState,
    hasOverlayPermission: Boolean,
    onRequestOverlayPermission: () -> Unit,
    onLaunchOverlay: () -> Unit,
    onStopOverlay: () -> Unit,
    onApplyPreset: (VisionPreset) -> Unit,
    onStepSphere: (Float) -> Unit,
    onStepAdd: (Float) -> Unit,
    onStepCylinder: (Float) -> Unit,
    onSetAxis: (Int) -> Unit,
    onSetDistance: (Int) -> Unit,
    onSetAutoCalibrate: (Boolean) -> Unit,
    onSelectLensMode: (LensMode) -> Unit,
    onSetMagnification: (Float) -> Unit,
    onSetEdgeSharpening: (Float) -> Unit,
    onSetContrastBoost: (Float) -> Unit,
    onSelectColorPreset: (ColorFilterPreset) -> Unit,
    onSetTintIntensity: (Float) -> Unit,
    onSetGlareDimming: (Float) -> Unit,
    onSetApertureHeight: (Float) -> Unit,
    onSetApertureCenter: (Float) -> Unit,
    onSetApertureSurround: (Float) -> Unit,
    onSetWidgetOpacity: (Float) -> Unit,
    onResetDefaults: () -> Unit
) {
    var previewEnabled by remember { mutableStateOf(true) }
    var showInfoDialog by remember { mutableStateOf(false) }

    if (showInfoDialog) {
        OpticalInfoDialog(onDismiss = { showInfoDialog = false })
    }

    Scaffold(
        containerColor = OpticalBg,
        bottomBar = {
            Surface(
                color = OpticalSurface.copy(alpha = 0.97f),
                shadowElevation = 12.dp,
                border = BorderStroke(1.dp, OpticalBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (runtimeState.isServiceRunning) {
                        Button(
                            onClick = onStopOverlay,
                            modifier = Modifier
                                .weight(1f)
                                .height(54.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = OpticalCoral,
                                contentColor = Color(0xFF1F050A)
                            )
                        ) {
                            Icon(Icons.Rounded.Stop, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "Stop Lens Overlay",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold
                            )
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
                                containerColor = OpticalCyan,
                                contentColor = Color(0xFF04131E)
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
                                fontWeight = FontWeight.Bold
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
            // 1. Header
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
                                color = OpticalTextPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = if (runtimeState.isServiceRunning) {
                                    OpticalTeal.copy(alpha = 0.18f)
                                } else {
                                    OpticalCyan.copy(alpha = 0.14f)
                                },
                                border = BorderStroke(
                                    1.dp,
                                    if (runtimeState.isServiceRunning) OpticalTeal else OpticalCyan.copy(alpha = 0.5f)
                                )
                            ) {
                                Text(
                                    text = if (runtimeState.isServiceRunning) "OVERLAY ACTIVE" else "READY",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (runtimeState.isServiceRunning) OpticalTeal else OpticalCyan,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Prescription Vision & Reading Glasses Overlay",
                            style = MaterialTheme.typography.bodyMedium,
                            color = OpticalTextSecondary
                        )
                    }
                    Row {
                        IconButton(onClick = onResetDefaults) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = "Reset defaults",
                                tint = OpticalTextSecondary
                            )
                        }
                        IconButton(onClick = { showInfoDialog = true }) {
                            Icon(
                                imageVector = Icons.Rounded.Info,
                                contentDescription = "How ClearLens works",
                                tint = OpticalCyan
                            )
                        }
                    }
                }
            }

            // 2. Hero Launch & Permission Status Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(22.dp),
                    colors = CardDefaults.cardColors(containerColor = Color.Transparent),
                    border = BorderStroke(1.dp, OpticalCyan.copy(alpha = 0.45f))
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(Color(0xFF0E2942), Color(0xFF0C1D30))
                                )
                            )
                            .padding(16.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "Active Prescription Profile",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = OpticalTeal
                                    )
                                    Text(
                                        text = "${settings.prescription.formattedDiopterBadge()}  •  ${settings.lensMode.displayName}",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = OpticalTextPrimary
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                StatusPill(
                                    text = if (hasOverlayPermission) "Draw Over Apps: OK" else "Overlay Permission Needed",
                                    ok = hasOverlayPermission,
                                    onClick = if (!hasOverlayPermission) onRequestOverlayPermission else null
                                )
                                StatusPill(
                                    text = if (runtimeState.isLiveCaptureActive) "Live Loupe: Streaming" else "Floating Widget Ready",
                                    ok = true,
                                    onClick = null
                                )
                            }

                            Text(
                                text = "Configure all prescription & filter settings below, then tap Launch. A transparent floating widget stays over your apps—tap it anytime for on-the-fly adjustments.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = OpticalTextSecondary
                            )
                        }
                    }
                }
            }

            // 3. Live Reading Preview
            item {
                LiveVisionPreviewCard(
                    settings = settings,
                    previewEnabled = previewEnabled,
                    onTogglePreview = { previewEnabled = !previewEnabled }
                )
            }

            // 4. Quick Presets Strip
            item {
                SectionCard(
                    title = "Quick Prescription Presets",
                    subtitle = "One-tap reading glass strengths and comfort profiles"
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        BuiltInPresets.all.forEach { preset ->
                            val selected = settings.activePresetId == preset.id
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = if (selected) OpticalCyan.copy(alpha = 0.20f) else OpticalSurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) OpticalCyan else OpticalBorder),
                                modifier = Modifier.clickable { onApplyPreset(preset) }
                            ) {
                                Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                    Text(
                                        text = preset.title,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (selected) OpticalCyan else OpticalTextPrimary
                                    )
                                    Text(
                                        text = preset.subtitle,
                                        fontSize = 11.sp,
                                        color = OpticalTextSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 5. Eyeglass Prescription (Rx) Calibration
            item {
                SectionCard(
                    title = "Eyeglass Prescription (Rx)",
                    subtitle = "Match your reading or distance glasses in 0.25D steps",
                    trailing = {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Auto-Cal",
                                fontSize = 12.sp,
                                color = OpticalTeal,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Switch(
                                checked = settings.autoCalibrateFromRx,
                                onCheckedChange = onSetAutoCalibrate,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color(0xFF031F1B),
                                    checkedTrackColor = OpticalTeal
                                )
                            )
                        }
                    }
                ) {
                    val rx = settings.prescription
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val sphSign = if (rx.sphereDiopters >= 0f) "+" else ""
                        DiopterStepperTile(
                            label = "SPHERE (SPH)",
                            valueText = "$sphSign${"%.2f".format(rx.sphereDiopters)}",
                            caption = if (rx.sphereDiopters >= 0f) "Reading / Hyperopia" else "Myopia",
                            onDecrement = { onStepSphere(-0.25f) },
                            onIncrement = { onStepSphere(+0.25f) },
                            modifier = Modifier.weight(1f)
                        )
                        DiopterStepperTile(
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
                        DiopterStepperTile(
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
                                .clip(RoundedCornerShape(14.dp))
                                .background(OpticalSurfaceElevated)
                                .padding(12.dp)
                        ) {
                            Text(
                                text = "EFFECTIVE POWER",
                                style = MaterialTheme.typography.labelLarge,
                                color = OpticalTextSecondary
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = rx.formattedDiopterBadge(),
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = OpticalTeal
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Axis ${rx.axisDegrees}° • ${rx.readingDistanceCm} cm",
                                fontSize = 11.sp,
                                color = OpticalTextSecondary
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LabeledSliderRow(
                        label = "Astigmatism Axis",
                        valueText = "${rx.axisDegrees}°",
                        value = rx.axisDegrees.toFloat(),
                        valueRange = 0f..180f,
                        onValueChange = { onSetAxis(it.roundToInt()) },
                        accentColor = OpticalTeal
                    )

                    LabeledSliderRow(
                        label = "Typical Phone Reading Distance",
                        valueText = "${rx.readingDistanceCm} cm",
                        value = rx.readingDistanceCm.toFloat(),
                        valueRange = 20f..50f,
                        onValueChange = { onSetDistance(it.roundToInt()) },
                        accentColor = OpticalCyan
                    )
                }
            }

            // 6. Overlay Lens Mode Selection
            item {
                SectionCard(
                    title = "Overlay Lens Mode",
                    subtitle = "Choose how ClearLens displays over your apps"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        LensModeOptionCard(
                            mode = LensMode.MAGNIFIER_LOUPE,
                            icon = Icons.Rounded.Search,
                            selected = settings.lensMode == LensMode.MAGNIFIER_LOUPE,
                            badge = "Live Zoom + Sharpen",
                            onClick = { onSelectLensMode(LensMode.MAGNIFIER_LOUPE) }
                        )
                        LensModeOptionCard(
                            mode = LensMode.READING_APERTURE,
                            icon = Icons.Rounded.FilterCenterFocus,
                            selected = settings.lensMode == LensMode.READING_APERTURE,
                            badge = "Touch-Through",
                            onClick = { onSelectLensMode(LensMode.READING_APERTURE) }
                        )
                        LensModeOptionCard(
                            mode = LensMode.FULL_FILTER,
                            icon = Icons.Rounded.Layers,
                            selected = settings.lensMode == LensMode.FULL_FILTER,
                            badge = "Touch-Through",
                            onClick = { onSelectLensMode(LensMode.FULL_FILTER) }
                        )
                    }
                }
            }

            // 7. Optical Clarity & Filter Fine-Tuning
            item {
                SectionCard(
                    title = "Optical Lens & Filter Fine-Tuning",
                    subtitle = "Dial in magnification, sharpening, contrast, tint, and anti-glare"
                ) {
                    LabeledSliderRow(
                        label = "Lens Magnification",
                        valueText = "${"%.2f".format(settings.magnification)}x",
                        value = settings.magnification,
                        valueRange = 1.0f..4.0f,
                        onValueChange = onSetMagnification,
                        accentColor = OpticalCyan
                    )
                    LabeledSliderRow(
                        label = "Edge Sharpening (Deconvolution)",
                        valueText = "${(settings.edgeSharpening * 100).roundToInt()}%",
                        value = settings.edgeSharpening,
                        valueRange = 0f..1f,
                        onValueChange = onSetEdgeSharpening,
                        accentColor = OpticalTeal
                    )
                    LabeledSliderRow(
                        label = "Contrast & Crispness Boost",
                        valueText = "${(settings.contrastBoost * 100).roundToInt()}%",
                        value = settings.contrastBoost,
                        valueRange = 0f..1f,
                        onValueChange = onSetContrastBoost,
                        accentColor = OpticalCyan
                    )

                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Optical Color Filter",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.Medium,
                        color = OpticalTextPrimary
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ColorFilterPreset.entries.forEach { preset ->
                            val selected = settings.colorPreset == preset
                            val swatch = Color(preset.tintRed, preset.tintGreen, preset.tintBlue)
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) OpticalCyan.copy(alpha = 0.18f) else OpticalSurfaceElevated,
                                border = BorderStroke(1.dp, if (selected) OpticalCyan else OpticalBorder),
                                modifier = Modifier.clickable { onSelectColorPreset(preset) }
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(14.dp)
                                            .clip(CircleShape)
                                            .background(swatch)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = preset.displayName,
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) OpticalCyan else OpticalTextPrimary
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    LabeledSliderRow(
                        label = "Color Filter Intensity",
                        valueText = "${(settings.tintIntensity * 100).roundToInt()}%",
                        value = settings.tintIntensity,
                        valueRange = 0f..0.85f,
                        onValueChange = onSetTintIntensity,
                        accentColor = OpticalAmber
                    )
                    LabeledSliderRow(
                        label = "Anti-Glare Dimming",
                        valueText = "${(settings.glareDimming * 100).roundToInt()}%",
                        value = settings.glareDimming,
                        valueRange = 0f..0.70f,
                        onValueChange = onSetGlareDimming,
                        accentColor = OpticalAmber
                    )
                }
            }

            // 8. Pinhole Aperture & Floating Widget Settings
            item {
                SectionCard(
                    title = "Pinhole Reading Band & Floating Widget",
                    subtitle = "Customize reading focus strip and translucent floating bubble"
                ) {
                    LabeledSliderRow(
                        label = "Reading Band Height",
                        valueText = "${(settings.apertureHeightFraction * 100).roundToInt()}%",
                        value = settings.apertureHeightFraction,
                        valueRange = 0.14f..0.48f,
                        onValueChange = onSetApertureHeight,
                        accentColor = OpticalTeal
                    )
                    LabeledSliderRow(
                        label = "Reading Band Vertical Position",
                        valueText = "${(settings.apertureVerticalCenter * 100).roundToInt()}%",
                        value = settings.apertureVerticalCenter,
                        valueRange = 0.20f..0.80f,
                        onValueChange = onSetApertureCenter,
                        accentColor = OpticalTeal
                    )
                    LabeledSliderRow(
                        label = "Peripheral Mask Opacity",
                        valueText = "${(settings.apertureSurroundOpacity * 100).roundToInt()}%",
                        value = settings.apertureSurroundOpacity,
                        valueRange = 0.25f..0.88f,
                        onValueChange = onSetApertureSurround,
                        accentColor = OpticalCyan
                    )
                    LabeledSliderRow(
                        label = "Floating Widget Opacity",
                        valueText = "${(settings.widgetOpacity * 100).roundToInt()}%",
                        value = settings.widgetOpacity,
                        valueRange = 0.20f..0.95f,
                        onValueChange = onSetWidgetOpacity,
                        accentColor = OpticalCyan
                    )
                }
            }

            item { Spacer(modifier = Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    ok: Boolean,
    onClick: (() -> Unit)?
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = if (ok) OpticalTeal.copy(alpha = 0.14f) else OpticalAmber.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, if (ok) OpticalTeal.copy(alpha = 0.45f) else OpticalAmber),
        modifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (ok) Icons.Rounded.CheckCircle else Icons.Rounded.Warning,
                contentDescription = null,
                tint = if (ok) OpticalTeal else OpticalAmber,
                modifier = Modifier.size(14.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = if (ok) OpticalTeal else OpticalAmber
            )
        }
    }
}

@Composable
private fun LensModeOptionCard(
    mode: LensMode,
    icon: ImageVector,
    selected: Boolean,
    badge: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) OpticalCyan.copy(alpha = 0.14f) else OpticalSurfaceElevated,
        border = BorderStroke(1.2.dp, if (selected) OpticalCyan else OpticalBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (selected) OpticalCyan.copy(alpha = 0.22f) else OpticalSurface),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) OpticalCyan else OpticalTextSecondary
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = mode.displayName,
                        style = MaterialTheme.typography.titleMedium,
                        color = if (selected) OpticalCyan else OpticalTextPrimary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = OpticalSurface
                    ) {
                        Text(
                            text = badge,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = OpticalTeal,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = mode.description,
                    fontSize = 12.sp,
                    lineHeight = 16.sp,
                    color = OpticalTextSecondary
                )
            }
        }
    }
}
