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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clearlens.app.engine.PrescriptionCalculator
import com.clearlens.app.model.LensSettings
import com.clearlens.app.ui.theme.LocalClearLensPalette

@Composable
fun StudioCard(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    val p = LocalClearLensPalette.current
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = p.card),
        border = BorderStroke(1.dp, p.border),
        elevation = CardDefaults.cardElevation(defaultElevation = if (p.isDark) 0.dp else 1.dp)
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
                        color = p.inkPrimary
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = p.inkSecondary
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
 * Midnight Sapphire Optical Stage card displaying a live browser-text preview showing real
 * font enlargement (`systemFontScale`) + GPU optical zoom (`hardwareOpticalZoomScale`) + clarity veil,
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
    val p = LocalClearLensPalette.current
    val renderState = PrescriptionCalculator.computeRenderState(settings)
    val active = previewEnabled && settings.isFilterEnabled

    // Visual preview scale reflecting active cross-app font scale & optical zoom
    val visualScale = if (active) {
        val fontFactor = if (settings.systemFontScaleEnabled) settings.systemFontScale else 1.0f
        val zoomFactor = if (settings.hardwareOpticalZoomEnabled) {
            1.0f + (settings.hardwareOpticalZoomScale - 1.0f) * 0.45f
        } else {
            1.0f
        }
        (fontFactor * zoomFactor).coerceIn(1.0f, 1.95f)
    } else {
        1.0f
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = p.stageBg),
        border = BorderStroke(1.2.dp, p.stageBorder),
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
                        text = "LIVE BROWSER & APP ENGINE",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = p.stageAccent,
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${settings.prescription.formattedDiopterBadge()}  •  Font ${"%.2f".format(settings.systemFontScale)}x  •  Zoom ${"%.1f".format(settings.hardwareOpticalZoomScale)}x",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (previewEnabled) p.stageAccent.copy(alpha = 0.18f) else Color(0xFF152A45),
                    border = BorderStroke(1.dp, if (previewEnabled) p.stageAccent else p.stageBorder),
                    modifier = Modifier.clickable(onClick = onTogglePreview)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (previewEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle preview",
                            tint = if (previewEnabled) p.stageAccent else Color(0xFF94A3B8),
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (previewEnabled) "ON" else "OFF",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (previewEnabled) p.stageAccent else Color(0xFF94A3B8)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated browser card reacting live to font scale + optical zoom + optional clarity filter
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFFFFFF))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "CHROME / BROWSER PREVIEW",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF64748B),
                            letterSpacing = 0.7.sp
                        )
                        Text(
                            text = if (active) "${"%.2f".format(visualScale)}x EFFECTIVE" else "1.00x ORIGINAL",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0284C7)
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Actual browser text scales across Chrome, Gmail, and Messages using Android System Font Scaling & GPU Magnification.",
                        fontSize = (11.5f * visualScale).sp,
                        lineHeight = (16.5f * visualScale).sp,
                        fontWeight = if (active) FontWeight.Medium else FontWeight.Normal,
                        color = Color(0xFF0F172A),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (active && settings.colorFilterEnabled) {
                    if (renderState.tintAlpha > 0.01f) {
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
                    }
                    if (renderState.glareAlpha > 0.01f) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(Color(0xFF081220).copy(alpha = renderState.glareAlpha * 0.7f))
                        )
                    }
                    if (renderState.vignetteAlpha > 0.02f) {
                        Box(
                            modifier = Modifier
                                .matchParentSize()
                                .background(
                                    Brush.radialGradient(
                                        colorStops = arrayOf(
                                            0.0f to Color.Transparent,
                                            0.68f to Color(0xFF081322).copy(alpha = renderState.vignetteAlpha * 0.14f),
                                            1.0f to Color(0xFF081322).copy(alpha = renderState.vignetteAlpha * 0.55f)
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
                    color = Color(0xFF142B47),
                    border = BorderStroke(1.dp, p.stageBorder),
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { onStepSphere(-0.25f) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Remove, contentDescription = "Decrease 0.25D", tint = Color.White)
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("-6.0D", fontSize = 10.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "DIAL PRESCRIPTION (${settings.prescription.formattedDiopterBadge()})",
                            fontSize = 10.sp,
                            color = p.stageAccent,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text("+4.5D", fontSize = 10.sp, color = Color(0xFF94A3B8), fontWeight = FontWeight.SemiBold)
                    }
                    Slider(
                        value = settings.prescription.sphereDiopters,
                        onValueChange = onSetSphere,
                        valueRange = -6.00f..4.50f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = p.stageAccent,
                            inactiveTrackColor = Color(0xFF1E3A5F)
                        )
                    )
                }

                Surface(
                    shape = CircleShape,
                    color = Color(0xFF142B47),
                    border = BorderStroke(1.dp, p.stageBorder),
                    modifier = Modifier
                        .size(38.dp)
                        .clickable { onStepSphere(+0.25f) }
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(Icons.Rounded.Add, contentDescription = "Increase 0.25D", tint = Color.White)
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
    val p = LocalClearLensPalette.current
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(p.surfaceSoft)
            .border(1.dp, p.border, RoundedCornerShape(16.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.ExtraBold,
            color = p.inkSecondary,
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
                    .background(p.card)
                    .border(1.dp, p.border, CircleShape)
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Decrease $label", tint = p.skyDeep)
            }
            Text(
                text = valueText,
                fontSize = 19.sp,
                fontWeight = FontWeight.ExtraBold,
                color = p.inkPrimary
            )
            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(p.card)
                    .border(1.dp, p.border, CircleShape)
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Increase $label", tint = p.skyDeep)
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = caption,
            fontSize = 11.sp,
            color = p.inkSecondary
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
    accentColor: Color = LocalClearLensPalette.current.skyPrimary
) {
    val p = LocalClearLensPalette.current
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
                color = p.inkPrimary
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
                inactiveTrackColor = p.border
            )
        )
    }
}

@Composable
fun OpticalInfoDialogV3(onDismiss: () -> Unit) {
    val p = LocalClearLensPalette.current
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = p.card,
        icon = {
            Icon(Icons.Rounded.Info, contentDescription = null, tint = p.skyPrimary)
        },
        title = {
            Text("How ClearLens 3.0 Resizes Real Text", color = p.inkPrimary, fontWeight = FontWeight.ExtraBold)
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "A colored overlay alone cannot change fonts in Chrome or other apps. ClearLens 3.0 combines two real Android system engines with an optional clarity layer:",
                    color = p.inkPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• System-Wide Font Scaling (WRITE_SETTINGS): Directly resizes real fonts (1.0x–2.0x) inside Chrome, Messages, Gmail, and all Android apps based on your reading diopter (+D), automatically restoring your original font size when stopped.\n" +
                        "• Native GPU Full-Screen Optical Zoom (Accessibility MagnificationController): Smoothly zooms the entire display (1.0x–3.0x) at native 60–120 fps for websites, images, and fine print—plus links to Scroll-Rx.\n" +
                        "• Optional Full-Screen Clarity Veil: Defaults to Crystal Clear (near-zero tint) so you only add warmth or glare dimming if you want it.",
                    color = p.inkSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = p.warningBg,
                    border = BorderStroke(1.dp, p.warningAccent.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "Optical Physics Note: Physical eyeglasses bend light rays to shift focal distance. A flat smartphone glass screen emits light from a fixed plane, so software cannot optically refocus light rays without physical microlens hardware—instead, ClearLens maximizes real text legibility via system font scaling, GPU optical zoom, and glare control.",
                        color = p.warningInk,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = p.skyPrimary, fontWeight = FontWeight.ExtraBold)
            }
        }
    )
}
