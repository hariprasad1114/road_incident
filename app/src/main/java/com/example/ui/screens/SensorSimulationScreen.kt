package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.example.ui.components.ProbabilityRow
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

    Column(modifier = Modifier.fillMaxSize()) {
        TopScreenHeader(
            title = "IoT Sensor Simulator",
            subtitle = "Software-emulated IMU & impact telemetry",
            trailing = {
                StatusPill(
                    label = if (isMonitoring) "LIVE" else "PAUSED",
                    color = if (isMonitoring) SafeEmerald else SlateMuted
                )
            }
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SimulatedSensorBadge(text = "SIMULATED SENSOR DATA · NO PHYSICAL IOT REQUIRED")
            }

            // Vehicle Radar Telemetry Banner
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(152.dp)
                        .clip(RoundedCornerShape(18.dp))
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_vehicle_radar_1797917323767),
                        contentDescription = "Top-down vehicle sensor schematic",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(NavyDeep.copy(alpha = 0.2f), NavyDeep.copy(alpha = 0.85f))
                                )
                            )
                            .padding(14.dp)
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = currentReading.movementStatus.uppercase(Locale.US),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentReading.impactIntensity >= 2.8) EmergencyRed else TelemetryCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = String.format("%.0f km/h", currentReading.speedKmh),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                MiniReadout("AX", String.format("%.1f", currentReading.accelX))
                                MiniReadout("AY", String.format("%.1f", currentReading.accelY))
                                MiniReadout("AZ", String.format("%.1f", currentReading.accelZ))
                                MiniReadout("IMPACT", String.format("%.2fG", currentReading.impactIntensity), highlight = currentReading.impactIntensity >= 2.8)
                                MiniReadout("VIB", String.format("%.0f%%", currentReading.vibration))
                            }
                        }
                    }
                }
            }

            // Stream Controls + Scenarios
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onStartMonitoring,
                                enabled = !isMonitoring,
                                colors = ButtonDefaults.buttonColors(containerColor = SafeEmerald),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sensor_start_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null)
                                Spacer(Modifier.width(6.dp))
                                Text("Start Stream")
                            }
                            OutlinedButton(
                                onClick = onStopMonitoring,
                                enabled = isMonitoring,
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, if (isMonitoring) EmergencyRed else NavyOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("sensor_stop_button")
                            ) {
                                Icon(Icons.Filled.Stop, contentDescription = null, tint = if (isMonitoring) EmergencyRed else SlateMuted)
                                Spacer(Modifier.width(6.dp))
                                Text("Stop", color = if (isMonitoring) EmergencyRed else SlateMuted)
                            }
                        }

                        Spacer(Modifier.height(14.dp))
                        Text(
                            text = "Test Scenarios (User-Triggered Only)",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "No random accidents are injected automatically during demonstrations.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        Spacer(Modifier.height(10.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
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
                                    shape = RoundedCornerShape(12.dp),
                                    color = if (selected) accent.copy(alpha = 0.2f) else NavyDeep,
                                    border = BorderStroke(1.dp, if (selected) accent else NavyOutline)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = scenario.title,
                                                style = MaterialTheme.typography.titleMedium,
                                                color = if (selected) accent else MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = scenario.subtitle,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = SlateMuted
                                            )
                                        }
                                        Text(
                                            text = "RUN",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = accent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Stage 1: Separate Accident Detection Status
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
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = if (detected) Icons.Filled.Warning else Icons.Filled.CheckCircle,
                                contentDescription = null,
                                tint = accent
                            )
                            Text(
                                text = "Stage 1 · Accident Detection Engine",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(
                            text = lastDetection?.triggerReason
                                ?: "Waiting for sensor input (Threshold: Impact ≥ 2.8G OR Jerk ≥ 22 & Vib ≥ 26).",
                            style = MaterialTheme.typography.bodyMedium,
                            color = if (detected) accent else SlateMuted
                        )
                        if (lastDetection != null) {
                            val fmt = SimpleDateFormat("hh:mm:ss a", Locale.US)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "Evaluated at ${fmt.format(Date(lastDetection.detectedAtMs))} · Cooldown dedup: 8s",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                        }
                    }
                }
            }

            // Live Waveform Graphs
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Text(
                            text = "Live Sensor Waveforms",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        SensorWaveformChart(
                            values = history.map { it.impactIntensity },
                            lineColor = EmergencyRed,
                            label = "Impact Intensity (Red line = 2.8G trigger)",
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
                            label = "Chassis Vibration Intensity",
                            unit = "%",
                            latestValue = currentReading.vibration,
                            minBound = 0.0,
                            maxBound = 100.0
                        )
                    }
                }
            }

            // Manual Sensor Input
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Tune, contentDescription = null, tint = TelemetryCyan)
                            Text(
                                text = "Manual Sensor Input",
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Adjust raw values to test boundary cases through detection + the trained RF-RFE + MLP model.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        Spacer(Modifier.height(12.dp))

                        SensorSlider("Impact Intensity", manualImpact, 1.0f..14.0f, "G") { manualImpact = it.toDouble() }
                        SensorSlider("Vibration RMS", manualVib, 0.0f..100.0f, "%") { manualVib = it.toDouble() }
                        SensorSlider("Jerk Rate", manualJerk, 0.0f..130.0f, "m/s³") { manualJerk = it.toDouble() }
                        SensorSlider("Accel X (Longitudinal)", manualAx, -45.0f..10.0f, "m/s²") { manualAx = it.toDouble() }
                        SensorSlider("Accel Y (Lateral)", manualAy, -30.0f..30.0f, "m/s²") { manualAy = it.toDouble() }
                        SensorSlider("Accel Z (Vertical)", manualAz, 0.0f..25.0f, "m/s²") { manualAz = it.toDouble() }
                        SensorSlider("Pre-Impact Speed", manualSpeed, 0.0f..130.0f, "km/h") { manualSpeed = it.toDouble() }

                        Spacer(Modifier.height(12.dp))
                        Button(
                            onClick = {
                                onRunManualReading(manualAx, manualAy, manualAz, manualVib, manualImpact, manualJerk, manualSpeed)
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("run_manual_sensor_button")
                        ) {
                            Text("Run Detection & ML Pipeline", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun MiniReadout(label: String, value: String, highlight: Boolean = false) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = SlateMuted
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelMedium,
            color = if (highlight) EmergencyRed else Color.White,
            fontWeight = FontWeight.Bold
        )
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
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                String.format("%.1f %s", value, unit),
                style = MaterialTheme.typography.labelMedium,
                color = TelemetryCyan,
                fontWeight = FontWeight.Bold
            )
        }
        Slider(
            value = value.toFloat().coerceIn(range.start, range.endInclusive),
            onValueChange = onChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = TelemetryCyan,
                activeTrackColor = TelemetryCyan,
                inactiveTrackColor = Color(0xFF1A2E52)
            )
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
    val progress = (pending.secondsRemaining.toFloat() / pending.totalSeconds.coerceAtLeast(1)).coerceIn(0f, 1f)

    AlertDialog(
        onDismissRequest = onCancelFalseAlarm,
        containerColor = NavySurface,
        titleContentColor = Color.White,
        title = {
            Column {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(Icons.Filled.Warning, contentDescription = null, tint = EmergencyRed, modifier = Modifier.size(28.dp))
                    Text(
                        text = "Accident Detected!",
                        style = MaterialTheme.typography.headlineMedium,
                        color = EmergencyRed
                    )
                }
                Spacer(Modifier.height(6.dp))
                SimulatedSensorBadge(text = "SIMULATED IMPACT · CANCEL IF FALSE ALARM")
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LinearProgressIndicator(
                    progress = { progress },
                    color = sevColor,
                    trackColor = NavyDeep,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(999.dp))
                )
                Text(
                    text = "Dispatching dual emergency alerts in ${pending.secondsRemaining}s…",
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White
                )
                Text(
                    text = pending.detection.triggerReason,
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = NavyDeep,
                    border = BorderStroke(1.dp, sevColor.copy(alpha = 0.55f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Stage 2 · ML Prediction", style = MaterialTheme.typography.labelLarge, color = SlateMuted)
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
                Text("Cancel False Alarm", color = SafeEmerald)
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
