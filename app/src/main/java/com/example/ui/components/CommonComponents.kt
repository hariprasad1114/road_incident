package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.data.model.SeverityLevel
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.MinorAmber
import com.example.ui.theme.MinorAmberContainer
import com.example.ui.theme.ModerateOrange
import com.example.ui.theme.ModerateOrangeContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavyPrimary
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

/**
 * Rich obsidian-navy layered atmospheric background with subtle radial cockpit lighting.
 */
@Composable
fun AmbientNavyBackdrop(
    modifier: Modifier = Modifier,
    topGlowColor: Color = TelemetryCyan,
    content: @Composable BoxScope.() -> Unit
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF050B18), NavyPrimary, Color(0xFF0A162B))
                )
            )
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(topGlowColor.copy(alpha = 0.14f), Color.Transparent),
                    center = Offset(size.width * 0.85f, size.height * 0.04f),
                    radius = size.width * 0.8f
                ),
                radius = size.width * 0.8f,
                center = Offset(size.width * 0.85f, size.height * 0.04f)
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(EmergencyRed.copy(alpha = 0.09f), Color.Transparent),
                    center = Offset(size.width * 0.12f, size.height * 0.55f),
                    radius = size.width * 0.72f
                ),
                radius = size.width * 0.72f,
                center = Offset(size.width * 0.12f, size.height * 0.55f)
            )
        }
        content()
    }
}

/**
 * Elevated glassmorphic cockpit card with specular top-left-to-bottom-right gradient hairline border.
 */
@Composable
fun TelemetryCard(
    modifier: Modifier = Modifier,
    containerColor: Color = Color(0xD80F1E3A),
    borderColor: Color? = null,
    cornerRadius: Dp = 20.dp,
    content: @Composable () -> Unit
) {
    val borderBrush = if (borderColor != null) {
        Brush.linearGradient(
            colors = listOf(borderColor.copy(alpha = 0.85f), borderColor.copy(alpha = 0.25f))
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.16f),
                NavyOutline.copy(alpha = 0.45f),
                TelemetryCyan.copy(alpha = 0.10f)
            )
        )
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        border = BorderStroke(1.dp, borderBrush),
        tonalElevation = 4.dp,
        shadowElevation = 6.dp
    ) {
        content()
    }
}

@Composable
fun PulsingBeacon(
    color: Color,
    isActive: Boolean = true,
    size: Dp = 10.dp
) {
    val transition = rememberInfiniteTransition(label = "beacon")
    val pulse by transition.animateFloat(
        initialValue = 1f,
        targetValue = 2.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beacon_scale"
    )
    val alpha by transition.animateFloat(
        initialValue = 0.65f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "beacon_alpha"
    )

    Box(
        modifier = Modifier.size(size * 2.2f),
        contentAlignment = Alignment.Center
    ) {
        if (isActive) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                drawCircle(
                    color = color.copy(alpha = alpha),
                    radius = (size.toPx() * 0.45f) * pulse
                )
            }
        }
        Box(
            modifier = Modifier
                .size(size)
                .clip(CircleShape)
                .background(color)
        )
    }
}

@Composable
fun SimulatedSensorBadge(
    modifier: Modifier = Modifier,
    text: String = "SIMULATED SENSOR DATA"
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = TelemetryCyanContainer.copy(alpha = 0.82f),
        border = BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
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
        color = bg.copy(alpha = 0.9f),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.65f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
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
    icon: ImageVector? = null,
    pulsing: Boolean = false
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.5f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            when {
                pulsing -> PulsingBeacon(color = color, isActive = true, size = 6.dp)
                icon != null -> Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(12.dp))
                else -> Box(Modifier.size(6.dp).clip(CircleShape).background(color))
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
fun TopScreenHeader(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (onBack != null) {
            Surface(
                shape = CircleShape,
                color = Color(0xFF132544),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.12f)),
                modifier = Modifier.size(48.dp)
            ) {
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
            }
            Spacer(Modifier.width(12.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = Color.White,
                fontWeight = FontWeight.Bold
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

/**
 * Precision radial G-force impact arc gauge for the Sensor Cockpit.
 */
@Composable
fun ImpactRadialGauge(
    impactG: Double,
    maxG: Double = 14.0,
    thresholdG: Double = 2.8,
    modifier: Modifier = Modifier
) {
    val normTarget = (impactG / maxG).toFloat().coerceIn(0.03f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = normTarget * 240f,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 220f),
        label = "g_gauge_sweep"
    )
    val activeColor = when {
        impactG >= 8.0 -> SevereCrimson
        impactG >= 4.8 -> ModerateOrange
        impactG >= thresholdG -> MinorAmber
        else -> TelemetryCyan
    }

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val strokePx = 18f
            val diameter = size.minDimension - strokePx
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            val arcSize = Size(diameter, diameter)

            // Outer faint track
            drawArc(
                color = Color(0xFF1A2E52).copy(alpha = 0.75f),
                startAngle = 150f,
                sweepAngle = 240f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
            // Soft aura behind active arc
            drawArc(
                color = activeColor.copy(alpha = 0.28f),
                startAngle = 150f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx + 14f, cap = StrokeCap.Round)
            )
            // Main glowing arc
            drawArc(
                brush = Brush.sweepGradient(
                    colors = listOf(TelemetryCyan, MinorAmber, activeColor, activeColor)
                ),
                startAngle = 150f,
                sweepAngle = animatedSweep,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = strokePx, cap = StrokeCap.Round)
            )
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = String.format("%.1f", impactG),
                style = MaterialTheme.typography.displayLarge,
                color = activeColor,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "PEAK G-FORCE",
                style = MaterialTheme.typography.labelSmall,
                color = SlateMuted
            )
        }
    }
}

/**
 * Interactive-look donut chart for accident severity breakdown on the Dashboard.
 */
@Composable
fun SeverityDonutChart(
    minor: Int,
    moderate: Int,
    severe: Int,
    modifier: Modifier = Modifier
) {
    val total = minor + moderate + severe
    val sweepMinor by animateFloatAsState(
        targetValue = if (total == 0) 0f else (minor.toFloat() / total) * 360f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "donut_minor"
    )
    val sweepMod by animateFloatAsState(
        targetValue = if (total == 0) 0f else (moderate.toFloat() / total) * 360f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "donut_mod"
    )
    val sweepSev by animateFloatAsState(
        targetValue = if (total == 0) 0f else (severe.toFloat() / total) * 360f,
        animationSpec = tween(550, easing = FastOutSlowInEasing),
        label = "donut_sev"
    )

    Box(modifier = modifier, contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize().padding(6.dp)) {
            val stroke = 20f
            val d = size.minDimension - stroke
            val topLeft = Offset((size.width - d) / 2f, (size.height - d) / 2f)
            val arcSize = Size(d, d)

            drawArc(
                color = Color(0xFF1A2E52),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke)
            )
            if (total == 0) {
                drawArc(
                    color = SafeEmerald.copy(alpha = 0.55f),
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            } else {
                var start = -90f
                if (sweepMinor > 0f) {
                    drawArc(MinorAmber, start, sweepMinor, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
                    start += sweepMinor
                }
                if (sweepMod > 0f) {
                    drawArc(ModerateOrange, start, sweepMod, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
                    start += sweepMod
                }
                if (sweepSev > 0f) {
                    drawArc(SevereCrimson, start, sweepSev, false, topLeft, arcSize, style = Stroke(stroke, cap = StrokeCap.Butt))
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = total.toString(),
                style = MaterialTheme.typography.headlineLarge,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (total == 0) "SAFE" else "EVENTS",
                style = MaterialTheme.typography.labelSmall,
                color = if (total == 0) SafeEmerald else SlateMuted
            )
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
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = lineColor.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, lineColor.copy(alpha = 0.4f))
            ) {
                Text(
                    text = String.format("%.2f %s", latestValue, unit),
                    style = MaterialTheme.typography.labelMedium,
                    color = lineColor,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                )
            }
        }
        Spacer(Modifier.height(8.dp))
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF050B18))
        ) {
            val w = size.width
            val h = size.height
            val range = max(0.01, maxBound - minBound)

            // Crisp oscilloscope grid
            for (g in 1..3) {
                val y = h * (g / 4f)
                drawLine(
                    color = Color(0xFF1A2E52).copy(alpha = 0.55f),
                    start = Offset(0f, y),
                    end = Offset(w, y),
                    strokeWidth = 1f
                )
            }
            for (v in 1..5) {
                val x = w * (v / 6f)
                drawLine(
                    color = Color(0xFF1A2E52).copy(alpha = 0.25f),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1f
                )
            }

            if (thresholdValue != null && thresholdValue in minBound..maxBound) {
                val ty = h - (((thresholdValue - minBound) / range).toFloat() * (h - 14f) + 7f)
                drawLine(
                    color = EmergencyRed.copy(alpha = 0.85f),
                    start = Offset(0f, ty),
                    end = Offset(w, ty),
                    strokeWidth = 2f,
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                )
            }

            if (values.size < 2) return@Canvas
            val stepX = w / (values.size - 1).coerceAtLeast(1)
            val linePath = Path()
            val fillPath = Path()

            values.forEachIndexed { idx, v ->
                val norm = ((v - minBound) / range).coerceIn(0.0, 1.0).toFloat()
                val x = idx * stepX
                val y = h - (norm * (h - 16f) + 8f)
                if (idx == 0) {
                    linePath.moveTo(x, y)
                    fillPath.moveTo(x, h)
                    fillPath.lineTo(x, y)
                } else {
                    val prevNorm = ((values[idx - 1] - minBound) / range).coerceIn(0.0, 1.0).toFloat()
                    val prevX = (idx - 1) * stepX
                    val prevY = h - (prevNorm * (h - 16f) + 8f)
                    val cx = (prevX + x) / 2f
                    linePath.cubicTo(cx, prevY, cx, y, x, y)
                    fillPath.cubicTo(cx, prevY, cx, y, x, y)
                }
            }
            fillPath.lineTo(w, h)
            fillPath.close()

            drawPath(
                path = fillPath,
                brush = Brush.verticalGradient(
                    colors = listOf(lineColor.copy(alpha = 0.34f), Color.Transparent)
                )
            )
            // Soft outer neon stroke glow
            drawPath(
                path = linePath,
                color = lineColor.copy(alpha = 0.28f),
                style = Stroke(width = 8f, cap = StrokeCap.Round)
            )
            drawPath(
                path = linePath,
                color = lineColor,
                style = Stroke(width = 3f, cap = StrokeCap.Round)
            )

            val lastNorm = ((values.last() - minBound) / range).coerceIn(0.0, 1.0).toFloat()
            val lastY = h - (lastNorm * (h - 16f) + 8f)
            drawCircle(color = lineColor.copy(alpha = 0.35f), radius = 12f, center = Offset(w - 5f, lastY))
            drawCircle(color = Color.White, radius = 4f, center = Offset(w - 5f, lastY))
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
            .height(10.dp)
            .clip(RoundedCornerShape(999.dp))
            .background(Color(0xFF050B18))
    ) {
        if (minor + moderate + severe == 0) {
            Box(Modifier.weight(1f).height(10.dp).background(SafeEmerald.copy(alpha = 0.35f)))
        } else {
            if (minor > 0) Box(Modifier.weight(minor.toFloat() / total).height(10.dp).background(MinorAmber))
            if (moderate > 0) Box(Modifier.weight(moderate.toFloat() / total).height(10.dp).background(ModerateOrange))
            if (severe > 0) Box(Modifier.weight(severe.toFloat() / total).height(10.dp).background(SevereCrimson))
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
    val animatedFrac by animateFloatAsState(
        targetValue = probability.toFloat().coerceIn(0.02f, 1f),
        animationSpec = spring(dampingRatio = 0.78f, stiffness = 200f),
        label = "prob_bar_$label"
    )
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
        Spacer(Modifier.height(6.dp))
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(11.dp)
                .clip(RoundedCornerShape(999.dp))
                .background(Color(0xFF050B18))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(animatedFrac)
                    .height(11.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(color.copy(alpha = 0.7f), color)
                        )
                    )
            )
        }
    }
}

/**
 * Animated radar sweep overlay rendered on top of the vehicle sensor blueprint.
 */
@Composable
fun RadarScanOverlay(
    accentColor: Color,
    isActive: Boolean,
    modifier: Modifier = Modifier
) {
    val transition = rememberInfiniteTransition(label = "radar")
    val ring1 by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "ring1"
    )
    val ring2 by transition.animateFloat(
        initialValue = 0.15f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(tween(2200, delayMillis = 1100, easing = LinearEasing)),
        label = "ring2"
    )

    Canvas(modifier = modifier) {
        if (!isActive) return@Canvas
        val center = Offset(size.width / 2f, size.height / 2f)
        val maxR = size.minDimension * 0.62f
        drawCircle(
            color = accentColor.copy(alpha = (1f - ring1) * 0.45f),
            radius = maxR * ring1,
            center = center,
            style = Stroke(width = 3f)
        )
        drawCircle(
            color = accentColor.copy(alpha = (1f - ring2) * 0.45f),
            radius = maxR * ring2,
            center = center,
            style = Stroke(width = 3f)
        )
    }
}
