package com.clearlens.app.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.LensSettings
import com.clearlens.app.ui.theme.AmberGold
import com.clearlens.app.ui.theme.AmberSoft
import com.clearlens.app.ui.theme.EmeraldDeep
import com.clearlens.app.ui.theme.EmeraldPrimary
import com.clearlens.app.ui.theme.EmeraldSoft
import com.clearlens.app.ui.theme.EspressoStage
import com.clearlens.app.ui.theme.InkPrimary
import com.clearlens.app.ui.theme.InkSecondary
import com.clearlens.app.ui.theme.IvoryCard
import com.clearlens.app.ui.theme.SandBorder
import com.clearlens.app.ui.theme.SandSurface
import com.clearlens.app.ui.theme.StageBorder
import com.clearlens.app.ui.theme.StageGold
import com.clearlens.app.ui.theme.StageMint

@Composable
fun StudioCard(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = IvoryCard),
        border = BorderStroke(1.dp, SandBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        color = InkPrimary
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = InkSecondary
                        )
                    }
                }
                if (trailing != null) {
                    Spacer(modifier = Modifier.width(10.dp))
                    trailing()
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

/**
 * Dark Espresso Optical Stage card displaying a live full-screen filter simulation
 * coupled directly to an interactive horizontal Diopter Precision Dial.
 */
@Composable
fun OpticalStageHeroCard(
    settings: LensSettings,
    previewEnabled: Boolean,
    onTogglePreview: () -> Unit,
    onStepSphere: (Float) -> Unit,
    onSetSphere: (Float) -> Unit
) {
    val renderState = PrescriptionCalculator.computeRenderState(settings)
    val active = previewEnabled && settings.isFilterEnabled

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = EspressoStage),
        border = BorderStroke(1.2.dp, StageBorder),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "FULL-SCREEN OPTICAL FILTER",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = StageGold,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${settings.prescription.formattedDiopterBadge()}  •  ${settings.filterProfile.displayName}",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFF6F3EC)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (previewEnabled) StageMint.copy(alpha = 0.18f) else Color(0xFF263130),
                    border = BorderStroke(1.dp, if (previewEnabled) StageMint else StageBorder),
                    modifier = Modifier.clickable(onClick = onTogglePreview)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (previewEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle preview",
                            tint = if (previewEnabled) StageMint else Color(0xFFA7B5B0),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (previewEnabled) "Filter ON" else "Original",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (previewEnabled) StageMint else Color(0xFFA7B5B0)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated full-screen phone reading surface showing real-time optical filter stack
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFAF9F6))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "LIVE SCREEN SIMULATION",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF5A6662),
                            letterSpacing = 0.7.sp
                        )
                        Text(
                            text = settings.scrollRxMode.shortName.uppercase(),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = EmeraldPrimary
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Scroll normally through articles, eBooks, or messages while ClearLens adapts the full-screen optical filter to match your comfort.",
                        fontSize = 14.sp,
                        lineHeight = 20.sp,
                        fontWeight = if (active && settings.clarityContrast > 0.40f) FontWeight.SemiBold else FontWeight.Normal,
                        color = Color(0xFF131A19)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Tint ${(settings.tintIntensity * 100).toInt()}% • Vignette ${(settings.peripheralVignette * 100).toInt()}% • Axis ${settings.prescription.axisDegrees}°",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color(0xFF4B5753)
                    )
                }

                if (active) {
                    // Full-screen diopter-coupled tint
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(
                                Color(
                                    red = renderState.tintRed / 255f,
                                    green = renderState.tintGreen / 255f,
                                    blue = renderState.tintBlue / 255f,
                                    alpha = renderState.tintAlpha
                                )
                            )
                    )
                    // Full-screen anti-glare attenuation
                    if (renderState.glareAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color(0xFF0A100F).copy(alpha = renderState.glareAlpha * 0.75f))
                        )
                    }
                    // Radial peripheral glare-reduction vignette
                    if (renderState.vignetteAlpha > 0.02f) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.62f to Color(0xFF0A1412).copy(alpha = renderState.vignetteAlpha * 0.18f),
                                            1.0f to Color(0xFF0A1412).copy(alpha = renderState.vignetteAlpha * 0.65f)
                                        )
                                    )
                                )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Interactive Horizontal Precision Diopter Dial
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF24302E),
                    border = BorderStroke(1.dp, StageBorder),
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { onStepSphere(-0.25f) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease 0.25D", tint = Color(0xFFF6F3EC))
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("-6.0D", fontSize = 10.sp, color = Color(0xFF93A39E), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "DIAL PRESCRIPTION (${settings.prescription.formattedDiopterBadge()})",
                            fontSize = 10.sp,
                            color = StageGold,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text("+4.5D", fontSize = 10.sp, color = Color(0xFF93A39E), fontWeight = FontWeight.SemiBold)
                    }
                    Slider(
                        value = settings.prescription.sphereDiopters,
                        onValueChange = onSetSphere,
                        valueRange = -6.00f..4.50f,
                        colors = SliderDefaults.colors(
                            thumbColor = StageGold,
                            activeTrackColor = StageMint,
                            inactiveTrackColor = Color(0xFF2E3C39)
                        )
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF24302E),
                    border = BorderStroke(1.dp, StageBorder),
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { onStepSphere(+0.25f) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase 0.25D", tint = Color(0xFFF6F3EC))
                    }
                }
            }
        }
    }
}

@Composable
fun OptometryStepperCard(
    label: String,
    valueText: String,
    caption: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(SandSurface)
            .border(1.dp, SandBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = InkSecondary,
            letterSpacing = 0.5.sp
        )
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth()
        ) {
            IconButton(
                onClick = onDecrement,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(IvoryCard)
                    .border(1.dp, SandBorder, CircleShape)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = EmeraldPrimary)
            }
            Text(
                text = valueText,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = EmeraldDeep
            )
            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(IvoryCard)
                    .border(1.dp, SandBorder, CircleShape)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = EmeraldPrimary)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = caption,
            fontSize = 11.sp,
            color = InkSecondary
        )
    }
}

@Composable
fun StudioSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    accentColor: Color = EmeraldPrimary
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = InkPrimary
            )
            Text(
                text = valueText,
                style = MaterialTheme.typography.labelLarge,
                color = accentColor
            )
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = valueRange,
            colors = SliderDefaults.colors(
                thumbColor = accentColor,
                activeTrackColor = accentColor,
                inactiveTrackColor = SandBorder
            )
        )
    }
}

@Composable
fun OpticalInfoDialogV2(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = IvoryCard,
        icon = {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = EmeraldPrimary)
        },
        title = {
            Text("How ClearLens 2.0 Works", color = InkPrimary, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ClearLens 2.0 wraps your entire Android display in a touch-through optical prescription filter and lets you adapt your prescription as you scroll:",
                    color = InkPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• Full-Screen Optical Filter: Covers 100% of the screen edge-to-edge with diopter-coupled spectral warmth/crispness, anti-glare attenuation, radial peripheral focus vignette, and astigmatism meridian balance.\n" +
                        "• Scroll-Linked Prescription: Enable App-Scroll Sync so scrolling inside any app smoothly modulates your filter prescription in real time—or slide vertically on the translucent Edge Capsule or launch 1-tap Scroll-to-Tune anywhere on screen.\n" +
                        "• Bottom-Anchored Floating Drawer: Tap the edge capsule over any app to fine-tune Rx without blocking what you're reading.",
                    color = InkSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = AmberSoft,
                    border = BorderStroke(1.dp, AmberGold.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "Optical Notice: Smartphone screens emit light from a fixed glass plane, so software overlays cannot physically refract light like prescription glass lenses. ClearLens is an accessibility & visual-comfort utility and is not a certified medical device.",
                        color = Color(0xFF78350F),
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = EmeraldPrimary, fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}
