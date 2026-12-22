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
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.data.local.AccidentEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.model.NetworkStatus
import com.example.data.model.SimulationScenario
import com.example.data.model.UserSession
import com.example.ui.components.SeverityDistributionBar
import com.example.ui.components.SeverityPill
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.components.StatusPill
import com.example.ui.components.TelemetryCard
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.MinorAmber
import com.example.ui.theme.ModerateOrange
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SevereCrimson
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    session: UserSession?,
    isMonitoring: Boolean,
    networkStatus: NetworkStatus,
    accidents: List<AccidentEntity>,
    contacts: List<EmergencyContactEntity>,
    pendingSyncCount: Int,
    onStartMonitoring: () -> Unit,
    onStopMonitoring: () -> Unit,
    onOpenSensors: () -> Unit,
    onOpenMlLab: () -> Unit,
    onOpenContacts: () -> Unit,
    onOpenOfflineMode: () -> Unit,
    onOpenAccidentDetails: (String) -> Unit,
    onRunDemoScenario: (SimulationScenario) -> Unit
) {
    val minorCount = accidents.count { it.severity.equals("Minor", true) }
    val moderateCount = accidents.count { it.severity.equals("Moderate", true) }
    val severeCount = accidents.count { it.severity.equals("Severe", true) }
    val recentAccident = accidents.firstOrNull()
    val configuredContacts = contacts.count { it.phoneNumber.isNotBlank() && it.phoneNumber != "Not Configured" }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Editorial Hero Command Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(176.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_roadsafe_1797917322556),
                    contentDescription = "RoadSafe AI Telemetry Highway",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(NavyDeep.copy(alpha = 0.94f), NavyDeep.copy(alpha = 0.48f))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SimulatedSensorBadge(text = "DEMO MODE")
                            StatusPill(
                                label = if (isMonitoring) "MONITORING" else "STANDBY",
                                color = if (isMonitoring) SafeEmerald else SlateMuted
                            )
                        }
                        Column {
                            Text(
                                text = "RoadSafe AI",
                                style = MaterialTheme.typography.headlineLarge,
                                color = Color.White
                            )
                            Text(
                                text = session?.let { "${it.name} · ${it.vehicleModel}" } ?: "Offline IoT Safety Monitor",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color(0xFFD0DCF0)
                            )
                        }
                    }
                }
            }
        }

        // Monitoring Controls Card
        item {
            TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = (if (isMonitoring) SafeEmerald else TelemetryCyan).copy(alpha = 0.16f),
                                modifier = Modifier.size(42.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = if (isMonitoring) SafeEmerald else TelemetryCyan
                                    )
                                }
                            }
                            Column {
                                Text(
                                    text = "Vehicle Monitoring",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isMonitoring) "Active — scanning simulated IMU & vibration" else "Stopped — press Start to stream telemetry",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateMuted
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onStartMonitoring,
                            enabled = !isMonitoring,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = SafeEmerald,
                                disabledContainerColor = SafeEmerald.copy(alpha = 0.25f)
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("start_monitoring_button")
                        ) {
                            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                            Spacer(Modifier.width(6.dp))
                            Text("Start", color = Color.White, fontWeight = FontWeight.Bold)
                        }
                        OutlinedButton(
                            onClick = onStopMonitoring,
                            enabled = isMonitoring,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, if (isMonitoring) EmergencyRed else NavyOutline),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("stop_monitoring_button")
                        ) {
                            Icon(
                                Icons.Filled.Stop,
                                contentDescription = null,
                                tint = if (isMonitoring) EmergencyRed else SlateMuted
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                "Stop",
                                color = if (isMonitoring) EmergencyRed else SlateMuted,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }

        // Network & Emergency Contact Status Strip
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                TelemetryCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenOfflineMode() }
                        .testTag("dashboard_network_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = if (networkStatus.isEffectivelyOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                            contentDescription = "Network status",
                            tint = if (networkStatus.isEffectivelyOnline) SafeEmerald else MinorAmber
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = if (networkStatus.isEffectivelyOnline) "Online" else "Offline Mode",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (pendingSyncCount > 0) "$pendingSyncCount pending sync" else "Queue synchronized",
                            style = MaterialTheme.typography.labelMedium,
                            color = if (pendingSyncCount > 0) MinorAmber else SlateMuted
                        )
                    }
                }

                TelemetryCard(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { onOpenContacts() }
                        .testTag("dashboard_contacts_card")
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Icon(
                            imageVector = Icons.Filled.ContactPhone,
                            contentDescription = "Emergency contacts status",
                            tint = if (configuredContacts == 2) TelemetryCyan else MinorAmber
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "$configuredContacts / 2 Contacts",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (configuredContacts == 2) "Dual alert ready" else "Configure contacts",
                            style = MaterialTheme.typography.labelMedium,
                            color = SlateMuted
                        )
                    }
                }
            }
        }

        // Accident Statistics & Distribution Card
        item {
            TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Detected Accidents",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${accidents.size} TOTAL",
                            style = MaterialTheme.typography.labelMedium,
                            color = TelemetryCyan,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    SeverityDistributionBar(
                        minor = minorCount,
                        moderate = moderateCount,
                        severe = severeCount
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StatTile("Minor", minorCount, MinorAmber, Modifier.weight(1f))
                        StatTile("Moderate", moderateCount, ModerateOrange, Modifier.weight(1f))
                        StatTile("Severe", severeCount, SevereCrimson, Modifier.weight(1f))
                    }
                }
            }
        }

        // Quick Academic Demo Scenarios
        item {
            TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "One-Tap Demo Scenarios",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "Runs real detection → RF-RFE + MLP inference → dual alert workflow.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = SlateMuted
                    )
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DemoButton("Normal", SafeEmerald, Modifier.weight(1f), "demo_btn_normal") {
                            onRunDemoScenario(SimulationScenario.NORMAL)
                        }
                        DemoButton("Minor", MinorAmber, Modifier.weight(1f), "demo_btn_minor") {
                            onRunDemoScenario(SimulationScenario.MINOR_ACCIDENT)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        DemoButton("Moderate", ModerateOrange, Modifier.weight(1f), "demo_btn_moderate") {
                            onRunDemoScenario(SimulationScenario.MODERATE_ACCIDENT)
                        }
                        DemoButton("Severe", SevereCrimson, Modifier.weight(1f), "demo_btn_severe") {
                            onRunDemoScenario(SimulationScenario.SEVERE_ACCIDENT)
                        }
                    }
                }
            }
        }

        // Recent Accident Card
        item {
            TelemetryCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .let { base ->
                        if (recentAccident != null) base.clickable { onOpenAccidentDetails(recentAccident.accidentId) }
                        else base
                    }
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Recent Incident",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (recentAccident != null) {
                            SeverityPill(recentAccident.severity)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (recentAccident == null) {
                        Text(
                            text = "No accidents recorded yet. Trigger a simulated accident above or open IoT Sensors to demonstrate detection.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                    } else {
                        val fmt = SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.US)
                        Text(
                            text = recentAccident.accidentId,
                            style = MaterialTheme.typography.labelMedium,
                            color = TelemetryCyan
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "${fmt.format(Date(recentAccident.timestamp))} · Impact ${String.format("%.1fG", recentAccident.impactIntensity)}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "ML Conf: ${String.format("%.1f%%", recentAccident.confidence * 100)} · ${recentAccident.syncStatus}",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMuted
                            )
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = "Open details",
                                tint = TelemetryCyan,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // Quick Module Links
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickLinkCard("Sensors", Icons.Filled.Sensors, TelemetryCyan, Modifier.weight(1f), onOpenSensors)
                QuickLinkCard("ML Model", Icons.Filled.Psychology, SafeEmerald, Modifier.weight(1f), onOpenMlLab)
                QuickLinkCard("Sync", Icons.Filled.Sync, MinorAmber, Modifier.weight(1f), onOpenOfflineMode)
            }
        }
    }
}

@Composable
private fun StatTile(label: String, count: Int, color: Color, modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = color.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium,
                color = color,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DemoButton(
    label: String,
    accent: Color,
    modifier: Modifier = Modifier,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(48.dp)
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = accent,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun QuickLinkCard(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    TelemetryCard(
        modifier = modifier.clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(22.dp))
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
        }
    }
}
