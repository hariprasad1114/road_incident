package com.example.ui.screens

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.DetectionOutcome
import com.example.data.model.PendingDetection
import com.example.data.model.SensorReading
import com.example.data.model.SimulationScenario
import com.example.ui.components.AmbientNavyBackdrop
import com.example.ui.components.ImpactRadialGauge
import com.example.ui.components.ProbabilityRow
import com.example.ui.components.RadarScanOverlay
import com.example.ui.components.SensorWaveformChart
import com.example.ui.components.SeverityPill
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryCard
import com.example.ui.components.TopScreenHeader
import com.example.ui.components.severityColor
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.MinorAmber
import com.example.ui.theme.ModerateOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TelemetryPurple
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun SensorSimulationScreen(
    isMonitoring: Boolean,
    activeScenario: SimulationScenario,
    currentReading: SensorReading,
    history: List<SensorReading>,
    lastDetection: DetectionOutcome?,
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit,
    onSelectScenario: (SimulationScenario) -> Unit,
    onRunManualReading: (Double, Double, Double, Double, Double, Double, Double) -> Unit
) {
    var manualAx by rememberSaveable { mutableDoubleStateOf(-18.0) }
    var manualAy by rememberSaveable { mutableDoubleStateOf(9.5) }
    var manualAz by rememberSaveable { mutableDoubleStateOf(10.8) }
    var manualVib by rememberSaveable { mutableDoubleStateOf(52.0) }
    var manualImpact by rememberSaveable { mutableDoubleStateOf(5.8) }
    var manualJerk by rememberSaveable { mutableDoubleStateOf(48.0) }
    var manualSpeed by rememberSaveable { mutableDoubleStateOf(54.0) }

    val impactColor = when {
        currentReading.impactIntensity >= 8.0 -> SevereCrimson
        currentReading.impactIntensity >= 4.8 -> ModerateOrange
        currentReading.impactIntensity >= 2.8 -> MinorAmber
        else -> TelemetryCyan
    }

    AmbientNavyBackdrop(topGlowColor = impactColor) {
        Column(modifier = Modifier.fillMaxSize()) {
            TopScreenHeader(
                title = "IoT Sensor Cockpit",
                subtitle = "Live simulated IMU & impact fusion",
                trailing = {
                    StatusPill(
                        label = if (isMonitoring) "LIVE" else "PAUSED",
                        color = if (isMonitoring) SafeEmerald else SlateMuted,
                        pulsing = isMonitoring
                    )
                }
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item {
                    SimulatedSensorBadge(text = "SIMULATED SENSOR DATA · NO PHYSICAL IOT")
                }

                // Animated Radar Vehicle Schematic Card
                item {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        border = BorderStroke(
                            1.dp,
                            Brush.linearGradient(listOf(impactColor.copy(0.6f), Color.White.copy(0.12f)))
                        ),
                        shadowElevation = 10.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(162.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.img_vehicle_radar_1797917323767),
                                contentDescription = "Top-down vehicle sensor schematic",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            RadarScanOverlay(
                                accentColor = impactColor,
                                isActive = true,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(NavyDeep.copy(alpha = 0.25f), NavyDeep.copy(alpha = 0.85f))
                                        )
                                    )
                                    .padding(14.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.TopCenter),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    StatusPill(
                                        label = currentReading.movementStatus.uppercase(Locale.US),
                                        color = impactColor
                                    )
                                    Text(
                                        text = String.format("%.0f km/h", currentReading.speedKmh),
                                        style = MaterialTheme.typography.titleMedium,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth().align(Alignment.BottomCenter),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    MiniReadout("AX", String.format("%.1f", currentReading.accelX))
                                    MiniReadout("AY", String.format("%.1f", currentReading.accelY))
                                    MiniReadout("AZ", String.format("%.1f", currentReading.accelZ))
                                    MiniReadout("JERK", String.format("%.0f", currentReading.jerkRate))
                                    MiniReadout("VIB", String.format("%.0f%%", currentReading.vibration))
                                }
                            }
                        }
                    }
                }

                // Live G-Force Radial Gauge + Stream Controls
                item {
                    TelemetryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = impactColor.copy(alpha = 0.4f)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            ImpactRadialGauge(
                                impactG = currentReading.impactIntensity,
                                modifier = Modifier.size(134.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (currentReading.impactIntensity >= 2.8) "THRESHOLD EXCEEDED" else "WITHIN SAFE ENVELOPE",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentReading.impactIntensity >= 2.8) EmergencyRed else SafeEmerald,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Trigger limit: 2.8G peak or Jerk ≥ 22 & Vibration ≥ 26%.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateMuted
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Button(
                                        onClick = onStartMonitoring,
                                        enabled = !isMonitoring,
                                        colors = ButtonDefaults.buttonColors(containerColor = SafeEmerald),
                                        shape = RoundedCornerShape(12.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("sensor_start_button")
                                    ) {
                                        Icon(Icons.Filled.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Start")
                                    }
                                    OutlinedButton(
                                        onClick = onStopMonitoring,
                                        enabled = isMonitoring,
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, if (isMonitoring) EmergencyRed else NavyOutline),
                                        contentPadding = PaddingValues(horizontal = 10.dp),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(48.dp)
                                            .testTag("sensor_stop_button")
                                    ) {
                                        Icon(Icons.Filled.Stop, contentDescription = null, tint = if (isMonitoring) EmergencyRed else SlateMuted, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Stop", color = if (isMonitoring) EmergencyRed else SlateMuted)
                                    }
                                }
                            }
                        }
                    }
                }

                // Scenarios Deck
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Test Scenarios (User-Triggered)", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Text("Zero random accidents during demos — run any scenario deterministically.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)

                            SimulationScenario.entries.forEach { scenario ->
                                val accent = when (scenario) {
                                    SimulationScenario.NORMAL -> SafeEmerald
                                    SimulationScenario.SUDDEN_BRAKING -> TelemetryCyan
                                    SimulationScenario.MINOR_ACCIDENT -> MinorAmber
                                    SimulationScenario.MODERATE_ACCIDENT -> ModerateOrange
                                    SimulationScenario.SEVERE_ACCIDENT -> SevereCrimson
                                }
                                val selected = activeScenario == scenario
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable { onSelectScenario(scenario) }
                                        .testTag("scenario_${scenario.name.lowercase()}"),
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent.copy(alpha = 0.2f) else Color(0xFF071020),
                                    border = BorderStroke(1.dp, if (selected) accent else NavyOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .height(34.dp)
                                                .background(accent, RoundedCornerShape(999.dp))
                                        )
                                        Spacer(Modifier.width(12.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(scenario.title, style = MaterialTheme.typography.titleMedium, color = if (selected) accent else Color.White)
                                            Text(scenario.subtitle, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = accent.copy(alpha = 0.16f)
                                        ) {
                                            Text(
                                                "RUN",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = accent,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Stage 1 Detection Status
                item {
                    val detected = lastDetection?.isAccidentDetected == true
                    val accent = when {
                        detected -> EmergencyRed
                        lastDetection?.suppressedAsDuplicate == true -> MinorAmber
                        else -> SafeEmerald
                    }
                    TelemetryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = accent.copy(alpha = 0.55f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(if (detected) Icons.Filled.Warning else Icons.Filled.CheckCircle, contentDescription = null, tint = accent)
                                Text("Stage 1 · Detection Gate", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            }
                            Text(
                                text = lastDetection?.triggerReason ?: "Awaiting sensor reading.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (detected) accent else SlateMuted
                            )
                            if (lastDetection != null) {
                                val fmt = SimpleDateFormat("hh:mm:ss a", Locale.US)
                                Text(
                                    text = "Last check ${fmt.format(Date(lastDetection.detectedAtMs))} · 8s dedup cooldown",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = SlateMuted
                                )
                            }
                        }
                    }
                }

                // Live Oscilloscope Waveforms
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            Text("Live Oscilloscope Waveforms", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            SensorWaveformChart(
                                values = history.map { it.impactIntensity },
                                lineColor = EmergencyRed,
                                label = "Impact Intensity (dashed = 2.8G)",
                                unit = "G",
                                latestValue = currentReading.impactIntensity,
                                minBound = 0.0,
                                maxBound = 14.0,
                                thresholdValue = 2.8
                            )
                            SensorWaveformChart(
                                values = history.map { it.accelX },
                                lineColor = TelemetryCyan,
                                label = "Acceleration X (Longitudinal)",
                                unit = "m/s²",
                                latestValue = currentReading.accelX,
                                minBound = -45.0,
                                maxBound = 10.0
                            )
                            SensorWaveformChart(
                                values = history.map { it.vibration },
                                lineColor = TelemetryPurple,
                                label = "Chassis Vibration RMS",
                                unit = "%",
                                latestValue = currentReading.vibration,
                                minBound = 0.0,
                                maxBound = 100.0
                            )
                        }
                    }
                }

                // Manual Sensor Sliders
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Tune, contentDescription = null, tint = TelemetryCyan)
                                Text("Manual Sensor Input", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                            Text("Test custom boundary readings through Detection + RF-RFE MLP.", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                            Spacer(Modifier.height(8.dp))

                            SensorSlider("Impact Intensity", manualImpact, 1.0f..14.0f, "G") { manualImpact = it.toDouble() }
                            SensorSlider("Vibration RMS", manualVib, 0.0f..100.0f, "%") { manualVib = it.toDouble() }
                            SensorSlider("Jerk Rate", manualJerk, 0.0f..130.0f, "m/s³") { manualJerk = it.toDouble() }
                            SensorSlider("Accel X (Long.)", manualAx, -45.0f..10.0f, "m/s²") { manualAx = it.toDouble() }
                            SensorSlider("Accel Y (Lat.)", manualAy, -30.0f..30.0f, "m/s²") { manualAy = it.toDouble() }
                            SensorSlider("Accel Z (Vert.)", manualAz, 0.0f..25.0f, "m/s²") { manualAz = it.toDouble() }
                            SensorSlider("Pre-Impact Speed", manualSpeed, 0.0f..130.0f, "km/h") { manualSpeed = it.toDouble() }

                            Spacer(Modifier.height(8.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(52.dp)
                                    .background(
                                        Brush.horizontalGradient(listOf(Color(0xFFB71C1C), EmergencyRed)),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable {
                                        onRunManualReading(manualAx, manualAy, manualAz, manualVib, manualImpact, manualJerk, manualSpeed)
                                    }
                                    .testTag("run_manual_sensor_button"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("Run Detection & ML Pipeline", color = Color.White, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(18.dp)) }
            }
        }
    }
}

@Composable
private fun MiniReadout(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
        Text(value, style = MaterialTheme.typography.labelMedium, color = Color.White, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun SensorSlider(
    label: String,
    value: Double,
    range: ClosedFloatingPointRange<Float>,
    unit: String,
    onChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(String.format("%.1f %s", value, unit), style = MaterialTheme.typography.labelMedium, color = TelemetryCyan, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value.toFloat().coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(thumbColor = TelemetryCyan, activeTrackColor = TelemetryCyan, inactiveTrackColor = Color(0xFF1A2E52))
        )
    }
}

@Composable
fun AccidentDetectionDialog(
    pending: PendingDetection,
    onCancelFalseAlarm: () -> Unit,
    onConfirmNow: () -> Unit
) {
    val sevColor = severityColor(pending.prediction.severity)
    val progressTarget = (pending.secondsRemaining.toFloat() / pending.totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progressTarget,
        animationSpec = tween(450, easing = FastOutSlowInEasing),
        label = "countdown_ring"
    )

    AlertDialog(
        onDismissRequest = onCancelFalseAlarm,
        containerColor = NavySurface,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Box(modifier = Modifier.size(86.dp), contentAlignment = Alignment.Center) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val stroke = 12f
                        val d = size.minDimension - stroke
                        val tl = Offset(stroke / 2f, stroke / 2f)
                        drawArc(Color(0xFF1A2E52), 0f, 360f, false, tl, Size(d, d), style = Stroke(stroke))
                        drawArc(sevColor, -90f, animatedProgress * 360f, false, tl, Size(d, d), style = Stroke(stroke, cap = StrokeCap.Round))
                    }
                    Text(
                        text = "${pending.secondsRemaining}s",
                        style = MaterialTheme.typography.headlineMedium,
                        color = sevColor,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(Modifier.height(10.dp))
                Text("Accident Detected!", style = MaterialTheme.typography.headlineMedium, color = EmergencyRed, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(6.dp))
                SimulatedSensorBadge(text = "SIMULATED · CANCEL IF FALSE ALARM")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(pending.detection.triggerReason, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD0DCF0))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NavyDeep,
                    border = BorderStroke(1.dp, sevColor.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("ML Severity Prediction", style = MaterialTheme.typography.labelLarge, color = SlateMuted)
                            SeverityPill(pending.prediction.severity.label)
                        }
                        ProbabilityRow("Minor", pending.prediction.probMinor, MinorAmber, pending.prediction.severity.label == "Minor")
                        ProbabilityRow("Moderate", pending.prediction.probModerate, ModerateOrange, pending.prediction.severity.label == "Moderate")
                        ProbabilityRow("Severe", pending.prediction.probSevere, SevereCrimson, pending.prediction.severity.label == "Severe")
                    }
                }
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onCancelFalseAlarm,
                border = BorderStroke(1.dp, SafeEmerald),
                modifier = Modifier.testTag("cancel_false_alarm_button")
            ) {
                Icon(Icons.Filled.Cancel, contentDescription = null, tint = SafeEmerald, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(4.dp))
                Text("Cancel", color = SafeEmerald)
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirmNow,
                colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                modifier = Modifier.testTag("confirm_accident_alert_button")
            ) {
                Text("Send Alerts Now", color = Color.White)
            }
        }
    )
}
