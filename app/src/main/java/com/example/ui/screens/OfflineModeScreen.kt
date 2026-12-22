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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.SyncQueueEntity
import com.example.data.model.NetworkStatus
import com.example.ui.components.AmbientNavyBackdrop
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
fun OfflineModeScreen(
    networkStatus: NetworkStatus,
    syncQueue: List<SyncQueueEntity>,
    apiBaseUrl: String,
    isSyncing: Boolean,
    syncMessage: String?,
    onBack: () -> Unit,
    onToggleSimulatedOffline: (Boolean) -> Unit,
    onSyncNow: () -> Unit,
    onSaveApiUrl: (String) -> Unit
) {
    BackHandler { onBack() }
    var urlDraft by rememberSaveable(apiBaseUrl) { mutableStateOf(apiBaseUrl) }
    val pendingCount = syncQueue.count { it.syncStatus in listOf("PENDING", "FAILED") }
    val syncedCount = syncQueue.count { it.syncStatus.startsWith("SYNCED") }

    AmbientNavyBackdrop {
    Column(modifier = Modifier.fillMaxSize()) {
        TopScreenHeader(
            title = "Offline Mode & Sync",
            subtitle = "SQLite local persistence & deduplicated queue",
            onBack = onBack
        )

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Connectivity Status Card
            item {
                val accent = if (networkStatus.isEffectivelyOnline) SafeEmerald else MinorAmber
                TelemetryCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = accent.copy(alpha = 0.55f)
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = if (networkStatus.isEffectivelyOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(28.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = networkStatus.statusLabel,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = accent
                                )
                                Text(
                                    text = "Device internet: ${if (networkStatus.hasSystemNetwork) "Available" else "Unavailable"}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SlateMuted
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "Force Offline Demo Mode",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = "Simulate signal loss to verify local SQLite queueing & auto-sync on restore.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateMuted
                                )
                            }
                            Spacer(Modifier.width(8.dp))
                            Switch(
                                checked = networkStatus.simulatedOffline,
                                onCheckedChange = onToggleSimulatedOffline,
                                colors = SwitchDefaults.colors(
                                    checkedThumbColor = Color.White,
                                    checkedTrackColor = MinorAmber
                                ),
                                modifier = Modifier.testTag("toggle_offline_demo_switch")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            QueueCountBox("Pending", pendingCount, MinorAmber, Modifier.weight(1f))
                            QueueCountBox("Synced", syncedCount, SafeEmerald, Modifier.weight(1f))
                        }

                        Button(
                            onClick = onSyncNow,
                            enabled = !isSyncing,
                            colors = ButtonDefaults.buttonColors(containerColor = TelemetryCyan),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("sync_now_button")
                        ) {
                            if (isSyncing) {
                                CircularProgressIndicator(modifier = Modifier.size(18.dp), color = NavyDeep, strokeWidth = 2.dp)
                            } else {
                                Icon(Icons.Filled.Sync, contentDescription = null, tint = NavyDeep)
                            }
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = if (isSyncing) "Synchronizing…" else "Sync Pending Records",
                                color = NavyDeep,
                                fontWeight = FontWeight.Bold
                            )
                        }

                        if (!syncMessage.isNullOrBlank()) {
                            Text(
                                text = syncMessage,
                                style = MaterialTheme.typography.bodyMedium,
                                color = TelemetryCyan
                            )
                        }
                    }
                }
            }

            // Optional FastAPI Backend Endpoint Config
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = "Optional FastAPI Backend URL",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Leave blank for standalone local SQLite demo sync, or enter your FastAPI server base URL (e.g., http://10.0.2.2:8000) to push POST /api/accidents.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        OutlinedTextField(
                            value = urlDraft,
                            onValueChange = { urlDraft = it },
                            label = { Text("Base URL (optional)") },
                            placeholder = { Text("http://10.0.2.2:8000") },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = TelemetryCyan,
                                unfocusedBorderColor = NavyOutline,
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            modifier = Modifier.fillMaxWidth()
                        )
                        OutlinedButton(
                            onClick = { onSaveApiUrl(urlDraft) },
                            border = BorderStroke(1.dp, TelemetryCyan),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                        ) {
                            Text("Save Backend Endpoint", color = TelemetryCyan)
                        }
                    }
                }
            }

            // Sync Queue Entries
            item {
                Text(
                    text = "SQLite SyncQueue Log (Unique per Accident)",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            if (syncQueue.isEmpty()) {
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Queue is empty. Toggle 'Force Offline Demo Mode', trigger an accident, and watch it save here until connectivity returns.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            } else {
                val fmt = SimpleDateFormat("dd MMM · hh:mm:ss a", Locale.US)
                items(syncQueue, key = { it.syncId }) { entry ->
                    val pillColor = when {
                        entry.syncStatus.startsWith("SYNCED") -> SafeEmerald
                        entry.syncStatus == "FAILED" -> EmergencyRed
                        else -> MinorAmber
                    }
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
                                Text(entry.accidentId, style = MaterialTheme.typography.labelMedium, color = TelemetryCyan, fontWeight = FontWeight.Bold)
                                StatusPill(entry.syncStatus, pillColor)
                            }
                            Text(
                                text = "Attempts: ${entry.attempts}" + (entry.lastAttemptAt?.let { " · Last: ${fmt.format(Date(it))}" } ?: ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                            if (!entry.errorMessage.isNullOrBlank()) {
                                Text(entry.errorMessage, style = MaterialTheme.typography.bodyMedium, color = MinorAmber)
                            }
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
private fun QueueCountBox(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(count.toString(), style = MaterialTheme.typography.headlineMedium, color = color, fontWeight = FontWeight.Bold)
            Text(label, style = MaterialTheme.typography.labelSmall, color = SlateMuted)
        }
    }
}
