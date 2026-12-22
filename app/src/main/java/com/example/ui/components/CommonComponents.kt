package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Science
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.SeverityLevel
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.MinorAmber
import com.example.ui.theme.MinorAmberContainer
import com.example.ui.theme.ModerateOrange
import com.example.ui.theme.ModerateOrangeContainer
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.SevereCrimsonContainer
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TelemetryCyanContainer
import kotlin.math.max

fun severityColor(severity: SeverityLevel): Color = when (severity) {
    SeverityLevel.MINOR -> MinorAmber
    SeverityLevel.MODERATE -> ModerateOrange
    SeverityLevel.SEVERE -> SevereCrimson
}

fun severityContainerColor(severity: SeverityLevel): Color = when (severity) {
    SeverityLevel.MINOR -> MinorAmberContainer
    SeverityLevel.MODERATE -> ModerateOrangeContainer
    SeverityLevel.SEVERE -> SevereCrimsonContainer
}

fun severityColorByLabel(label: String): Color = severityColor(SeverityLevel.fromLabel(label))
fun severityContainerByLabel(label: String): Color = severityContainerColor(SeverityLevel.fromLabel(label))

@Composable
fun SimulatedSensorBadge(
    modifier: Modifier = Modifier,
    text: String = "SIMULATED SENSOR DATA"
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = TelemetryCyanContainer,
        border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = Icons.Filled.Science,
                contentDescription = null,
                tint = TelemetryCyan,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall,
                color = TelemetryCyan,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun SeverityPill(
    label: String,
    modifier: Modifier = Modifier
) {
    val fg = severityColorByLabel(label)
    val bg = severityContainerByLabel(label)
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(fg)
            )
            Text(
                text = label.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun StatusPill(
    label: String,
    color: Color,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
            } else {
                Box(Modifier.size(6.dp).clip(CircleShape).background(color))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = color,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TelemetryCard(
    modifier: Modifier = Modifier,
    containerColor: Color = NavySurface,
    borderColor: Color = NavyOutline.copy(alpha = 0.7f),
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        tonalElevation = 2.dp
    ) {
        content()
    }
}

@Composable
fun TopScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.testTag("header_back_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Navigate back",
                    tint = MaterialTheme.colorScheme.onBackground
                )
            }
            Spacer(Modifier.width(4.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            }
        }
        if (trailing != null) {
            Spacer(Modifier.width(8.dp))
            trailing()
        }
    }
}

@Composable
fun SensorWaveformChart(
    values: List<Double>,
    lineColor: Color,
    label: String,
    unit: String,
    latestValue: Double,
    minBound: Double,
    maxBound: Double,
    modifier: Modifier = Modifier,
    thresholdValue: Double? = null
) {
    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = String.format("%.2f %s", latestValue, unit),
                style = MaterialTheme.typography.labelMedium,
                color = lineColor,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(6.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(82.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF071020))
        ) {
            val w = size.width
            val h = size.height
            val range = max(0.01, maxBound - minBound)

            // Subtle telemetry grid
            for (g in 1..3) {
                val y = h * (g / 4f)
                drawLine(
                    color = Color(0xFF1A2E52).copy(alpha = 0.6f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
            }

            // Threshold dashed line
            if (thresholdValue != null && thresholdValue in minBound..maxBound) {
                val ty = h - (((thresholdValue - minBound) / range).toFloat() * (h - 12f) + 6f)
                drawLine(
                    color = EmergencyRed.copy(alpha = 0.7f),
                    start = Offset(0f, ty),
                    end = Offset(w, ty),
                    strokeWidth = 2f
                )
            }

            if (values.size < 2) return@Canvas
            val stepX = w / (values.size - 1).coerceAtLeast(1)
            val linePath = Path()
            val fillPath = Path()

            values.forEachIndexed { idx, v ->
                val norm = ((v - minBound) / range).coerceIn(0.0, 1.0).toFloat()
                val x = idx * stepX
                val y = h - (norm * (h - 14f) + 7f)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    linePath.lineTo(x, y)
                    fillPath.lineTo(x, y)
                }
            }
            fillPath.lineTo(w, h)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.28f), Color.Transparent)
                )
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )

            // Live beacon dot at latest sample
            val lastNorm = ((values.last() - minBound) / range).coerceIn(0.0, 1.0).toFloat()
            val lastY = h - (lastNorm * (h - 14f) + 7f)
            drawCircle(color = lineColor.copy(alpha = 0.35f), radius = 10f, center = Offset(w - 4f, lastY))
            drawCircle(color = lineColor, radius = 4.5f, center = Offset(w - 4f, lastY))
        }
    }
}

@Composable
fun SeverityDistributionBar(
    minor: Int,
    moderate: Int,
    severe: Int,
    modifier: Modifier = Modifier
) {
    val total = (minor + moderate + severe).coerceAtLeast(1)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(12.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xFF071020))
    ) {
        if (minor + moderate + severe == 0) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(12.dp)
                    .background(SafeEmerald.copy(alpha = 0.3f))
            )
        } else {
            if (minor > 0) Box(Modifier.weight(minor.toFloat() / total).height(12.dp).background(MinorAmber))
            if (moderate > 0) Box(Modifier.weight(moderate.toFloat() / total).height(12.dp).background(ModerateOrange))
            if (severe > 0) Box(Modifier.weight(severe.toFloat() / total).height(12.dp).background(SevereCrimson))
        }
    }
}

@Composable
fun ProbabilityRow(
    label: String,
    probability: Double,
    color: Color,
    isWinner: Boolean
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isWinner) "$label · PREDICTED" else label,
                style = MaterialTheme.typography.labelLarge,
                color = if (isWinner) color else MaterialTheme.colorScheme.onSurfaceVariant,
                fontWeight = if (isWinner) FontWeight.Bold else FontWeight.Medium
            )
            Text(
                text = String.format("%.1f%%", probability * 100.0),
                style = MaterialTheme.typography.labelMedium,
                color = if (isWinner) color else SlateMuted,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(Modifier.height(5.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(10.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF071020))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(probability.toFloat().coerceIn(0.01f, 1f))
                    .height(10.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(color)
            )
        }
    }
}
