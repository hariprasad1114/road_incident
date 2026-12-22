package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Sms
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AccidentEntity
import com.example.data.local.EmergencyAlertEntity
import com.example.ui.components.AmbientNavyBackdrop
import com.example.ui.components.ProbabilityRow
import com.example.ui.components.SeverityPill
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryCard
import com.example.ui.components.TopScreenHeader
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
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccidentDetailsScreen(
    accident: AccidentEntity?,
    alerts: List<EmergencyAlertEntity>,
    onBack: () -> Unit,
    onDelete: (String) -> Unit,
    onSmsDraftOpened: (Long, String) -> Unit
) {
    BackHandler { onBack() }
    val context = LocalContext.current
    var showDeleteConfirm by remember { mutableStateOf(false) }

    AmbientNavyBackdrop {
    Column(modifier = Modifier.fillMaxSize()) {
        TopScreenHeader(
            title = "Accident Report",
            subtitle = accident?.accidentId ?: "Record not found",
            onBack = onBack,
            trailing = {
                if (accident != null) {
                    IconButton(
                        onClick = {
                            val shareText = buildShareReport(accident, alerts)
                            val intent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "RoadSafe AI Report ${accident.accidentId}")
                                putExtra(Intent.EXTRA_TEXT, shareText)
                            }
                            runCatching {
                                context.startActivity(Intent.createChooser(intent, "Share Accident Report"))
                            }
                        },
                        modifier = Modifier.testTag("share_report_button")
                    ) {
                        Icon(Icons.Filled.Share, contentDescription = "Share report", tint = TelemetryCyan)
                    }
                }
            }
        )

        if (accident == null) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text("This accident record is no longer available.", color = SlateMuted)
                Spacer(Modifier.height(12.dp))
                OutlinedButton(onClick = onBack) { Text("Back") }
            }
        } else {
            val fmt = SimpleDateFormat("dd MMM yyyy · hh:mm:ss a", Locale.US)

            LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SimulatedSensorBadge(text = if (accident.isSimulated) "SIMULATED INCIDENT" else "DEVICE DATA")
                            SeverityPill(accident.severity)
                        }
                        Text(
                            text = accident.accidentId,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = fmt.format(Date(accident.timestamp)),
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        Text(
                            text = accident.locationLabel,
                            style = MaterialTheme.typography.labelMedium,
                            color = TelemetryCyan
                        )
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            StatusPill(
                                label = "SYNC: ${accident.syncStatus}",
                                color = if (accident.syncStatus.startsWith("SYNCED")) SafeEmerald else MinorAmber
                            )
                            StatusPill(
                                label = "ALERT: ${accident.alertStatus}",
                                color = if (accident.alertStatus == "SMS_HANDOFF") SafeEmerald else TelemetryCyan
                            )
                        }
                    }
                }
            }

            // Sensor Telemetry Readings
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "Captured Sensor Readings",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        DetailRow("Trigger Reason", accident.triggerReason)
                        DetailRow("Vehicle State", accident.movementStatus)
                        DetailRow("Impact Intensity", String.format("%.2f G", accident.impactIntensity), EmergencyRed)
                        DetailRow("Vibration RMS", String.format("%.1f %%", accident.vibration))
                        DetailRow("Jerk Rate", String.format("%.1f m/s³", accident.jerkRate))
                        DetailRow("Pre-Impact Speed", String.format("%.1f km/h", accident.speedKmh))
                        DetailRow("Accel X (Long.)", String.format("%.2f m/s²", accident.accelerationX))
                        DetailRow("Accel Y (Lateral)", String.format("%.2f m/s²", accident.accelerationY))
                        DetailRow("Accel Z (Vertical)", String.format("%.2f m/s²", accident.accelerationZ))
                    }
                }
            }

            // ML Severity Prediction Probabilities
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "RF-RFE + Deep MLP Probabilities",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Predicted: ${accident.severity} (${String.format("%.1f%%", accident.confidence * 100)} confidence)",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateMuted
                        )
                        ProbabilityRow("Minor", accident.probMinor, MinorAmber, accident.severity == "Minor")
                        ProbabilityRow("Moderate", accident.probModerate, ModerateOrange, accident.severity == "Moderate")
                        ProbabilityRow("Severe", accident.probSevere, SevereCrimson, accident.severity == "Severe")
                    }
                }
            }

            // Dual Emergency Alerts Status
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Dual Emergency Alert Log",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Simulated alerts are explicitly labeled. Use 'Open SMS Draft' to hand off to your device's real messaging app.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        alerts.forEach { alert ->
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = NavyDeep,
                                border = BorderStroke(1.dp, NavyOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column {
                                            Text(
                                                "Contact ${alert.contactSlot} · ${alert.contactName}",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = Color.White
                                            )
                                            Text(
                                                "${alert.relationship} · ${alert.phoneNumber}",
                                                style = MaterialTheme.typography.labelMedium,
                                                color = SlateMuted
                                            )
                                        }
                                        StatusPill(
                                            label = alert.deliveryStatus.replace("_", " "),
                                            color = when (alert.deliveryStatus) {
                                                "SMS_DRAFT_OPENED" -> SafeEmerald
                                                "SIMULATED_SENT" -> TelemetryCyan
                                                else -> MinorAmber
                                            }
                                        )
                                    }
                                    if (alert.phoneNumber != "Not Configured") {
                                        OutlinedButton(
                                            onClick = {
                                                val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
                                                    data = Uri.parse("smsto:${alert.phoneNumber}")
                                                    putExtra("sms_body", alert.messageBody)
                                                }
                                                runCatching { context.startActivity(smsIntent) }
                                                onSmsDraftOpened(alert.alertId, alert.accidentId)
                                            },
                                            border = BorderStroke(1.dp, TelemetryCyan),
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(48.dp)
                                                .testTag("open_sms_contact_${alert.contactSlot}")
                                        ) {
                                            Icon(Icons.Filled.Sms, contentDescription = null, tint = TelemetryCyan)
                                            Spacer(Modifier.width(8.dp))
                                            Text("Open Real SMS Draft", color = TelemetryCyan)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            // Delete record action
            item {
                OutlinedButton(
                    onClick = { showDeleteConfirm = true },
                    border = BorderStroke(1.dp, EmergencyRed),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("delete_accident_button")
                ) {
                    Icon(Icons.Filled.Delete, contentDescription = null, tint = EmergencyRed)
                    Spacer(Modifier.width(8.dp))
                    Text("Delete Accident Record", color = EmergencyRed)
                }
                Spacer(Modifier.height(16.dp))
            }
        }
        }
    }
    }

    if (showDeleteConfirm && accident != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = NavySurface,
            title = { Text("Delete Accident Record?") },
            text = { Text("Remove ${accident.accidentId} and its linked alerts from local SQLite storage?") },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(accident.accidentId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) { Text("Delete", color = Color.White) }
            }
        )
    }
}

@Composable
private fun DetailRow(label: String, value: String, valueColor: Color = MaterialTheme.colorScheme.onSurface) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
        Spacer(Modifier.width(12.dp))
        Text(value, style = MaterialTheme.typography.labelMedium, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}

private fun buildShareReport(accident: AccidentEntity, alerts: List<EmergencyAlertEntity>): String = buildString {
    appendLine("RoadSafe AI — Accident Report (${accident.accidentId})")
    appendLine("Simulated Data: ${accident.isSimulated}")
    appendLine("Predicted Severity: ${accident.severity} (${String.format("%.1f%%", accident.confidence * 100)})")
    appendLine("Impact: ${String.format("%.2fG", accident.impactIntensity)} | Vibration: ${String.format("%.1f%%", accident.vibration)}")
    appendLine("Location: ${accident.locationLabel}")
    appendLine("Alerts:")
    alerts.forEach { appendLine("- ${it.contactName} (${it.phoneNumber}): ${it.deliveryStatus}") }
}
