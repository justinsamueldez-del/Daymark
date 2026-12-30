package com.daymark.app.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.tween
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DaymarkPanel(
    modifier: Modifier = Modifier,
    palette: DaymarkPalette,
    radius: Int = 26,
    content: @Composable ColumnScope.() -> Unit
) {
    Column(
        modifier = modifier
            .animateContentSize(tween(220))
            .clip(RoundedCornerShape(radius.dp))
            .background(palette.surface.copy(alpha = if (palette.isDark) 0.82f else 0.94f))
            .border(BorderStroke(1.dp, palette.border), RoundedCornerShape(radius.dp))
            .padding(18.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        content = content
    )
}

@Composable
fun Eyebrow(text: String, palette: DaymarkPalette) {
    Text(
        text = text.uppercase(),
        color = palette.muted,
        fontSize = 10.sp,
        letterSpacing = 1.5.sp,
        fontWeight = FontWeight.SemiBold
    )
}

@Composable
fun MetricTile(
    title: String,
    value: String,
    detail: String,
    tint: Color,
    palette: DaymarkPalette,
    modifier: Modifier = Modifier
) {
    val number = value.filter { it.isDigit() }.toIntOrNull()
    val animatedNumber by animateIntAsState(number ?: 0, label = "metric-count")
    val displayValue = when {
        number == null -> value
        value.endsWith("%") -> "$animatedNumber%"
        else -> animatedNumber.toString()
    }
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(22.dp))
            .background(palette.surfaceRaised.copy(alpha = 0.94f))
            .border(1.dp, palette.border, RoundedCornerShape(22.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(title.uppercase(), color = palette.muted, fontSize = 9.sp, letterSpacing = 1.sp, fontWeight = FontWeight.SemiBold)
        Text(displayValue, color = tint, fontSize = 24.sp, fontWeight = FontWeight.SemiBold)
        Text(detail, color = palette.muted, fontSize = 10.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun CapsuleAction(
    label: String,
    palette: DaymarkPalette,
    modifier: Modifier = Modifier,
    active: Boolean = false,
    onClick: () -> Unit
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.96f else 1f,
        animationSpec = tween(durationMillis = 140),
        label = "capsule-press"
    )
    Box(
        modifier = modifier
            .defaultMinSize(minHeight = 48.dp)
            .graphicsLayer(scaleX = scale, scaleY = scale)
            .clip(CircleShape)
            .background(if (active) palette.accent else palette.surfaceRaised)
            .border(1.dp, if (active) Color.Transparent else palette.border, CircleShape)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            label,
            color = if (active) Color(0xFF10201D) else palette.text,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun StatusLabel(status: String, palette: DaymarkPalette) {
    val present = status == "PRESENT"
    val tint = if (present) palette.accent else palette.coral
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(tint.copy(alpha = 0.14f))
            .padding(horizontal = 10.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(Modifier.size(6.dp).background(tint, CircleShape))
        Text(if (present) "Present" else "Absent", color = tint, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
fun SmallIconAction(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    contentDescription: String,
    palette: DaymarkPalette,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(48.dp)
            .clip(CircleShape)
            .background(palette.surfaceRaised.copy(alpha = 0.85f))
            .border(1.dp, palette.border, CircleShape)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription, tint = palette.text, modifier = Modifier.size(20.dp))
    }
}

@Composable
fun InfoLine(label: String, value: String, palette: DaymarkPalette) {
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
        Text(label, color = palette.muted, fontSize = 12.sp)
        Spacer(Modifier.width(12.dp))
        Text(value, color = palette.text, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
