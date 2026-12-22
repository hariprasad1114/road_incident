package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.EmergencyAlertEntity
import com.example.data.local.EmergencyContactEntity
import com.example.ui.components.AmbientNavyBackdrop
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryCard
import com.example.ui.components.TopScreenHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.MinorAmber
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DualAlertScreen(
    contacts: List<EmergencyContactEntity>,
    alerts: List<EmergencyAlertEntity>,
    onBack: () -> Unit,
    onSaveContact: (slot: Int, name: String, phone: String, relationship: String) -> Unit
) {
    BackHandler { onBack() }

    val c1 = contacts.firstOrNull { it.slotNumber == 1 }
    val c2 = contacts.firstOrNull { it.slotNumber == 2 }

    AmbientNavyBackdrop {
    Column(modifier = Modifier.fillMaxSize()) {
        TopScreenHeader(
            title = "Dual Emergency Alerts",
            subtitle = "Manage Contact 1 & Contact 2 recipients",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            item {
                SimulatedSensorBadge(text = "SIMULATED DISPATCH · REAL SMS DRAFT OPTIONAL")
            }

            item {
                ContactEditorCard(
                    slot = 1,
                    initial = c1,
                    accent = EmergencyRed,
                    onSave = { name, phone, rel -> onSaveContact(1, name, phone, rel) }
                )
            }

            item {
                ContactEditorCard(
                    slot = 2,
                    initial = c2,
                    accent = TelemetryCyan,
                    onSave = { name, phone, rel -> onSaveContact(2, name, phone, rel) }
                )
            }

            item {
                Text(
                    text = "Recent Alert Dispatch History",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            if (alerts.isEmpty()) {
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "No emergency alerts dispatched yet. Confirm an accident scenario to inspect separate tracking for Contact 1 and Contact 2.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                val fmt = SimpleDateFormat("dd MMM · hh:mm:ss a", Locale.US)
                items(alerts.take(20), key = { it.alertId }) { alert ->
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NavyDeep,
                        border = BorderStroke(1.dp, NavyOutline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "C${alert.contactSlot}: ${alert.contactName}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                StatusPill(
                                    label = if (alert.isSimulated) "SIM · ${alert.deliveryStatus.removePrefix("SIMULATED_")}" else alert.deliveryStatus,
                                    color = when (alert.deliveryStatus) {
                                        "SMS_DRAFT_OPENED" -> SafeEmerald
                                        "SIMULATED_SENT" -> TelemetryCyan
                                        else -> MinorAmber
                                    }
                                )
                            }
                            Text(
                                text = "${alert.accidentId} · ${alert.phoneNumber} · ${fmt.format(Date(alert.sentTimestamp))}",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(14.dp)) }
        }
    }
    }
}

@Composable
private fun ContactEditorCard(
    slot: Int,
    initial: EmergencyContactEntity?,
    accent: Color,
    onSave: (String, String, String) -> Unit
) {
    var name by rememberSaveable(slot) { mutableStateOf(initial?.contactName ?: "") }
    var phone by rememberSaveable(slot) { mutableStateOf(initial?.phoneNumber ?: "") }
    var relationship by rememberSaveable(slot) { mutableStateOf(initial?.relationship ?: "") }

    LaunchedEffect(initial?.contactId, initial?.contactName, initial?.phoneNumber, initial?.relationship) {
        if (initial != null) {
            name = initial.contactName
            phone = initial.phoneNumber
            relationship = initial.relationship
        }
    }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = accent,
        unfocusedBorderColor = NavyOutline,
        focusedLabelColor = accent,
        unfocusedLabelColor = SlateMuted,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White
    )

    TelemetryCard(
        modifier = Modifier.fillMaxWidth(),
        borderColor = accent.copy(alpha = 0.5f)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Filled.ContactPhone, contentDescription = null, tint = accent)
                Text(
                    text = "Emergency Contact $slot",
                    style = MaterialTheme.typography.titleLarge,
                    color = Color.White
                )
            }
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                label = { Text("Contact Name") },
                singleLine = true,
                colors = colors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_${slot}_name")
            )
            OutlinedTextField(
                value = phone,
                onValueChange = { phone = it },
                label = { Text("Phone Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                singleLine = true,
                colors = colors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_${slot}_phone")
            )
            OutlinedTextField(
                value = relationship,
                onValueChange = { relationship = it },
                label = { Text("Relationship (e.g. Family, Hospital)") },
                singleLine = true,
                colors = colors,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("contact_${slot}_relationship")
            )
            Button(
                onClick = { onSave(name, phone, relationship) },
                colors = ButtonDefaults.buttonColors(containerColor = accent),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("save_contact_${slot}_button")
            ) {
                Icon(Icons.Filled.Save, contentDescription = null, tint = if (accent == TelemetryCyan) Color(0xFF071020) else Color.White)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Save Contact $slot",
                    color = if (accent == TelemetryCyan) Color(0xFF071020) else Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}
