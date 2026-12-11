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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.clearlens.app.model.LensMode
import com.clearlens.app.model.LensSettings
import com.clearlens.app.ui.theme.OpticalAmber
import com.clearlens.app.ui.theme.OpticalBorder
import com.clearlens.app.ui.theme.OpticalCyan
import com.clearlens.app.ui.theme.OpticalSurface
import com.clearlens.app.ui.theme.OpticalSurfaceElevated
import com.clearlens.app.ui.theme.OpticalTeal
import com.clearlens.app.ui.theme.OpticalTextPrimary
import com.clearlens.app.ui.theme.OpticalTextSecondary

@Composable
fun SectionCard(
    title: String,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = OpticalSurface),
        border = BorderStroke(1.dp, OpticalBorder)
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
                        color = OpticalTextPrimary
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.bodyMedium,
                            color = OpticalTextSecondary
                        )
                    }
                }
                if (trailing != null) {
                    Spacer(modifier = Modifier.width(12.dp))
                    trailing()
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
            content()
        }
    }
}

@Composable
fun LiveVisionPreviewCard(
    settings: LensSettings,
    previewEnabled: Boolean,
    onTogglePreview: () -> Unit
) {
    val active = previewEnabled && settings.isLensEnabled
    val tintColor = if (active) {
        Color(
            red = settings.colorPreset.tintRed / 255f,
            green = settings.colorPreset.tintGreen / 255f,
            blue = settings.colorPreset.tintBlue / 255f,
            alpha = (settings.tintIntensity * 0.55f).coerceIn(0f, 0.5f)
        )
    } else {
        Color.Transparent
    }
    val dimAlpha = if (active) (settings.glareDimming * 0.45f).coerceIn(0f, 0.35f) else 0f

    // Scale sample text dynamically so users can test comfortable reading scale without glasses
    val effectiveScale = if (active) {
        if (settings.lensMode == LensMode.MAGNIFIER_LOUPE) {
            settings.magnification.coerceIn(1.0f, 2.35f)
        } else {
            (1.0f + (settings.magnification - 1.0f) * 0.25f).coerceIn(1.0f, 1.45f)
        }
    } else {
        1.0f
    }

    val previewWeight = if (active && (settings.edgeSharpening > 0.45f || settings.contrastBoost > 0.40f)) {
        FontWeight.SemiBold
    } else {
        FontWeight.Normal
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = OpticalSurface),
        border = BorderStroke(1.dp, if (active) OpticalCyan.copy(alpha = 0.55f) else OpticalBorder)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Live Reading Preview",
                        style = MaterialTheme.typography.titleMedium,
                        color = OpticalTextPrimary
                    )
                    Text(
                        text = "${settings.prescription.formattedDiopterBadge()} • ${"%.2f".format(settings.magnification)}x • ${settings.colorPreset.displayName}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = OpticalCyan
                    )
                }
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (previewEnabled) OpticalCyan.copy(alpha = 0.16f) else OpticalSurfaceElevated,
                    border = BorderStroke(1.dp, if (previewEnabled) OpticalCyan else OpticalBorder),
                    modifier = Modifier.clickable(onClick = onTogglePreview)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (previewEnabled) Icons.Rounded.Visibility else Icons.Rounded.VisibilityOff,
                            contentDescription = "Toggle preview",
                            tint = if (previewEnabled) OpticalCyan else OpticalTextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (previewEnabled) "Lens ON" else "Original",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (previewEnabled) OpticalCyan else OpticalTextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Simulated phone page surface showing real-time effect of prescription settings
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFF6F7F9))
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text(
                        text = "JAEGER READING TEST • 11 PT BODY",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF475569),
                        letterSpacing = 0.8.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Take your reading glasses off and adjust Sphere, Zoom, and Edge Sharpness until these letters look crisp and effortless to scan.",
                        fontSize = (12.5f * effectiveScale).sp,
                        lineHeight = (18.5f * effectiveScale).sp,
                        fontWeight = previewWeight,
                        color = Color(0xFF0F172A),
                        maxLines = 4,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Fine print: 0.25D steps • Axis ${settings.prescription.axisDegrees}° • ${settings.prescription.readingDistanceCm} cm",
                        fontSize = (10.5f * effectiveScale).sp,
                        lineHeight = (15f * effectiveScale).sp,
                        fontWeight = previewWeight,
                        color = Color(0xFF334155),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Optical tint veil
                if (tintColor.alpha > 0f) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(tintColor)
                    )
                }

                // Anti-glare dimming veil
                if (dimAlpha > 0f) {
                    Box(
                        modifier = Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = dimAlpha))
                    )
                }

                // Pinhole reading aperture surround preview when Aperture mode is selected
                if (active && settings.lensMode == LensMode.READING_APERTURE) {
                    Column(modifier = Modifier.matchParentSize()) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.24f)
                                .background(Color.Black.copy(alpha = settings.apertureSurroundOpacity * 0.72f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.52f)
                                .border(1.5.dp, OpticalCyan.copy(alpha = 0.75f))
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(0.24f)
                                .background(Color.Black.copy(alpha = settings.apertureSurroundOpacity * 0.72f))
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DiopterStepperTile(
    label: String,
    valueText: String,
    caption: String,
    onDecrement: () -> Unit,
    onIncrement: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(OpticalSurfaceElevated)
            .border(1.dp, OpticalBorder, RoundedCornerShape(14.dp))
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = OpticalTextSecondary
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
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(OpticalSurface)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Remove,
                    contentDescription = "Decrease $label",
                    tint = OpticalTextPrimary
                )
            }
            Text(
                text = valueText,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = OpticalCyan
            )
            IconButton(
                onClick = onIncrement,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(OpticalSurface)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = "Increase $label",
                    tint = OpticalTextPrimary
                )
            }
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = caption,
            fontSize = 11.sp,
            color = OpticalTextSecondary
        )
    }
}

@Composable
fun LabeledSliderRow(
    label: String,
    valueText: String,
    value: Float,
    valueRange: ClosedFloatingPointRange<Float>,
    onValueChange: (Float) -> Unit,
    accentColor: Color = OpticalCyan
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
                fontWeight = FontWeight.Medium,
                color = OpticalTextPrimary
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
                inactiveTrackColor = OpticalBorder
            )
        )
    }
}

@Composable
fun OpticalInfoDialog(onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = OpticalSurface,
        icon = {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = OpticalTeal
            )
        },
        title = {
            Text(
                text = "How ClearLens Works",
                color = OpticalTextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "ClearLens maps your eyeglass prescription (Sphere, Reading ADD, Cylinder, Axis, and reading distance) into real-time visual-aid overlays that run above any Android app:",
                    color = OpticalTextPrimary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Text(
                    text = "• Live Magnifier Lens: Real-time optical zoom loupe with unsharp-mask edge sharpening and directional astigmatism axis clarity.\n" +
                        "• Pinhole Reading Band: Masks peripheral glare around your active line of text to narrow pupil aperture and reduce crowding.\n" +
                        "• Clarity & Blue-Light Filter: Touch-through warm paper, amber, high-contrast, and anti-glare filters.\n" +
                        "• Floating Widget & Quick Menu: A translucent floating lens pill lets you adjust diopter strength and filters on the fly.",
                    color = OpticalTextSecondary,
                    style = MaterialTheme.typography.bodyMedium
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = OpticalAmber.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, OpticalAmber.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = "Optical Note: A phone screen emits light from a fixed glass plane, so software overlays cannot physically refract light like prescription glass lenses. ClearLens is a visual-aid tool designed to improve readability without glasses and is not a certified medical device.",
                        color = OpticalTextPrimary,
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Got it", color = OpticalCyan, fontWeight = FontWeight.Bold)
            }
        }
    )
}
