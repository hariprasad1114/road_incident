package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.AccidentEntity
import com.example.ui.components.SeverityPill
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryCard
import com.example.ui.components.TopScreenHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.MinorAmber
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun AccidentHistoryScreen(
    accidents: List<AccidentEntity>,
    onOpenDetails: (String) -> Unit,
    onClearAll: () -> Unit
) {
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var selectedFilter by rememberSaveable { mutableStateOf("All") }
    var showClearDialog by remember { mutableStateOf(false) }

    val filtered = remember(accidents, searchQuery, selectedFilter) {
        accidents.filter { item ->
            val matchesFilter = selectedFilter == "All" || item.severity.equals(selectedFilter, ignoreCase = true)
            val q = searchQuery.trim().lowercase(Locale.US)
            val matchesQuery = q.isEmpty() ||
                item.accidentId.lowercase(Locale.US).contains(q) ||
                item.severity.lowercase(Locale.US).contains(q) ||
                item.alertStatus.lowercase(Locale.US).contains(q) ||
                item.syncStatus.lowercase(Locale.US).contains(q)
            matchesFilter && matchesQuery
        }
    }

    val fmt = remember { SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.US) }

    Column(modifier = Modifier.fillMaxSize()) {
        TopScreenHeader(
            title = "Accident History",
            subtitle = "${accidents.size} stored in local SQLite",
            trailing = {
                if (accidents.isNotEmpty()) {
                    IconButton(
                        onClick = { showClearDialog = true },
                        modifier = Modifier.testTag("clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.DeleteSweep,
                            contentDescription = "Clear all accident history",
                            tint = EmergencyRed
                        )
                    }
                }
            }
        )

        Column(modifier = Modifier.padding(horizontal = 16.dp)) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search ID, severity, status…") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = TelemetryCyan,
                    unfocusedBorderColor = NavyOutline,
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input")
            )
            Spacer(Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("All", "Minor", "Moderate", "Severe").forEach { filter ->
                    FilterChip(
                        selected = selectedFilter == filter,
                        onClick = { selectedFilter = filter },
                        label = { Text(filter) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = TelemetryCyan.copy(alpha = 0.22f),
                            selectedLabelColor = TelemetryCyan
                        ),
                        border = BorderStroke(1.dp, if (selectedFilter == filter) TelemetryCyan else NavyOutline),
                        modifier = Modifier.testTag("history_filter_${filter.lowercase()}")
                    )
                }
            }
        }

        Spacer(Modifier.height(10.dp))

        if (filtered.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(32.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Filled.History,
                    contentDescription = null,
                    tint = SlateMuted,
                    modifier = Modifier.size(54.dp)
                )
                Spacer(Modifier.height(12.dp))
                Text(
                    text = if (accidents.isEmpty()) "No Recorded Accidents" else "No Matching Results",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = if (accidents.isEmpty()) {
                        "Run a demo accident from the Dashboard or Sensors tab to populate SQLite history."
                    } else {
                        "Try adjusting your search query or severity filter."
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = SlateMuted
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.accidentId }) { item ->
                    TelemetryCard(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { onOpenDetails(item.accidentId) }
                            .testTag("accident_card_${item.accidentId}")
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = item.accidentId,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = TelemetryCyan,
                                    fontWeight = FontWeight.Bold
                                )
                                SeverityPill(item.severity)
                            }
                            Text(
                                text = fmt.format(Date(item.timestamp)),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Impact: ${String.format("%.2fG", item.impactIntensity)} · Vib: ${String.format("%.0f%%", item.vibration)} · Conf: ${String.format("%.1f%%", item.confidence * 100)}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMuted
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                StatusPill(
                                    label = item.alertStatus.replace("_", " "),
                                    color = if (item.alertStatus == "SMS_HANDOFF") SafeEmerald else TelemetryCyan
                                )
                                StatusPill(
                                    label = item.syncStatus,
                                    color = if (item.syncStatus.startsWith("SYNCED")) SafeEmerald else MinorAmber
                                )
                            }
                        }
                    }
                }
                item { Spacer(Modifier.height(12.dp)) }
            }
        }
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            containerColor = NavySurface,
            title = { Text("Clear Accident History?") },
            text = { Text("This deletes all ${accidents.size} stored accident records, alert logs, and sync entries from SQLite.") },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) { Text("Cancel") }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearAll()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = EmergencyRed)
                ) { Text("Clear All", color = Color.White) }
            }
        )
    }
}
