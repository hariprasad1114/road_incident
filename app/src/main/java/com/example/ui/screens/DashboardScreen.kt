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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.ui.graphics.vector.ImageVector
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
import com.example.ui.components.AmbientNavyBackdrop
import com.example.ui.components.PulsingBeacon
import com.example.ui.components.SeverityDonutChart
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

    AmbientNavyBackdrop(topGlowColor = if (isMonitoring) SafeEmerald else TelemetryCyan) {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Cinematic Hero Command Banner
            item {
                Surface(
                    shape = RoundedCornerShape(26.dp),
                    border = BorderStroke(
                        1.dp,
                        Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.24f), TelemetryCyan.copy(alpha = 0.35f), EmergencyRed.copy(alpha = 0.25f))
                        )
                    ),
                    shadowElevation = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(194.dp)
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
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
                                        listOf(NavyDeep.copy(alpha = 0.96f), NavyDeep.copy(alpha = 0.62f), NavyDeep.copy(alpha = 0.22f))
                                    )
                                )
                                .padding(20.dp)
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
                                    SimulatedSensorBadge(text = "ACADEMIC DEMO")
                                    StatusPill(
                                        label = if (isMonitoring) "ACTIVE" else "STANDBY",
                                        color = if (isMonitoring) SafeEmerald else SlateMuted,
                                        pulsing = isMonitoring
                                    )
                                }
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "SAFETY COCKPIT",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = TelemetryCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = "RoadSafe AI",
                                        style = MaterialTheme.typography.displayLarge,
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = session?.let { "${it.name} · ${it.vehicleModel}" } ?: "Offline IoT Safety Monitor",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = Color(0xFFD5E1F3)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Monitoring Cockpit Control Card
            item {
                val stateColor = if (isMonitoring) SafeEmerald else TelemetryCyan
                TelemetryCard(
                    modifier = Modifier.fillMaxWidth(),
                    borderColor = stateColor.copy(alpha = 0.45f)
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = stateColor.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, stateColor.copy(alpha = 0.55f)),
                                modifier = Modifier.size(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.Shield,
                                        contentDescription = null,
                                        tint = stateColor,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Text(
                                        text = if (isMonitoring) "Monitoring Live" else "Monitoring Standby",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = Color.White
                                    )
                                    if (isMonitoring) PulsingBeacon(color = SafeEmerald, size = 7.dp)
                                }
                                Text(
                                    text = if (isMonitoring) "Scanning simulated IMU, vibration & jerk stream" else "Tap Start to stream live IoT telemetry",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = SlateMuted
                                )
                            }
                        }
                        Spacer(Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Button(
                                onClick = onStartMonitoring,
                                enabled = !isMonitoring,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = SafeEmerald,
                                    disabledContainerColor = SafeEmerald.copy(alpha = 0.22f)
                                ),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .testTag("start_monitoring_button")
                            ) {
                                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.White)
                                Spacer(Modifier.width(6.dp))
                                Text("Start", color = Color.White, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = onStopMonitoring,
                                enabled = isMonitoring,
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, if (isMonitoring) EmergencyRed else NavyOutline),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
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

            // Network & Contacts Status Glass Tiles
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    val netColor = if (networkStatus.isEffectivelyOnline) SafeEmerald else MinorAmber
                    TelemetryCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenOfflineMode() }
                            .testTag("dashboard_network_card"),
                        borderColor = netColor.copy(alpha = 0.38f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = netColor.copy(alpha = 0.14f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (networkStatus.isEffectivelyOnline) Icons.Filled.CloudDone else Icons.Filled.CloudOff,
                                        contentDescription = "Network status",
                                        tint = netColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (networkStatus.isEffectivelyOnline) "Online" else "Offline Mode",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (pendingSyncCount > 0) "$pendingSyncCount pending sync" else "Queue synced",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (pendingSyncCount > 0) MinorAmber else SlateMuted
                            )
                        }
                    }

                    val contactColor = if (configuredContacts == 2) TelemetryCyan else MinorAmber
                    TelemetryCard(
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onOpenContacts() }
                            .testTag("dashboard_contacts_card"),
                        borderColor = contactColor.copy(alpha = 0.38f)
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = contactColor.copy(alpha = 0.14f),
                                modifier = Modifier.size(36.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Filled.ContactPhone,
                                        contentDescription = "Emergency contacts",
                                        tint = contactColor,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                            Text(
                                text = "$configuredContacts / 2 Contacts",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (configuredContacts == 2) "Dual alert armed" else "Tap to configure",
                                style = MaterialTheme.typography.labelMedium,
                                color = SlateMuted
                            )
                        }
                    }
                }
            }

            // Donut Analytics + Breakdown Card
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Text(
                            text = "Severity Analytics",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                        Text(
                            text = "Distribution across locally logged incidents",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            SeverityDonutChart(
                                minor = minorCount,
                                moderate = moderateCount,
                                severe = severeCount,
                                modifier = Modifier.size(124.dp)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                LegendRow("Minor Impact", minorCount, MinorAmber)
                                LegendRow("Moderate Impact", moderateCount, ModerateOrange)
                                LegendRow("Severe Crash", severeCount, SevereCrimson)
                            }
                        }
                    }
                }
            }

            // Quick Demo Scenario Grid
            item {
                TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.FlashOn, contentDescription = null, tint = TelemetryCyan, modifier = Modifier.size(20.dp))
                            Text(
                                text = "One-Tap Demo Scenarios",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "Triggers full pipeline: Detect → RF-RFE + MLP → Dual Alerts.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = SlateMuted
                        )
                        Spacer(Modifier.height(14.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ScenarioTile("Normal", "No Alert", Icons.Filled.CheckCircle, SafeEmerald, Modifier.weight(1f), "demo_btn_normal") {
                                onRunDemoScenario(SimulationScenario.NORMAL)
                            }
                            ScenarioTile("Minor", "~3.4G", Icons.Filled.Warning, MinorAmber, Modifier.weight(1f), "demo_btn_minor") {
                                onRunDemoScenario(SimulationScenario.MINOR_ACCIDENT)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            ScenarioTile("Moderate", "~6.5G", Icons.Filled.Warning, ModerateOrange, Modifier.weight(1f), "demo_btn_moderate") {
                                onRunDemoScenario(SimulationScenario.MODERATE_ACCIDENT)
                            }
                            ScenarioTile("Severe", "~11.2G", Icons.Filled.Warning, SevereCrimson, Modifier.weight(1f), "demo_btn_severe") {
                                onRunDemoScenario(SimulationScenario.SEVERE_ACCIDENT)
                            }
                        }
                    }
                }
            }

            // Recent Incident Card
            item {
                TelemetryCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { if (recentAccident != null) it.clickable { onOpenAccidentDetails(recentAccident.accidentId) } else it }
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Recent Incident",
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            if (recentAccident != null) {
                                SeverityPill(recentAccident.severity)
                            }
                        }
                        Spacer(Modifier.height(10.dp))
                        if (recentAccident == null) {
                            Text(
                                text = "All clear — no accidents logged yet. Trigger a demo scenario above to test detection, severity inference, and alerts.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = SlateMuted
                            )
                        } else {
                            val fmt = SimpleDateFormat("dd MMM yyyy · hh:mm a", Locale.US)
                            Text(recentAccident.accidentId, style = MaterialTheme.typography.labelMedium, color = TelemetryCyan, fontWeight = FontWeight.Bold)
                            Spacer(Modifier.height(4.dp))
                            Text(
                                text = "${fmt.format(Date(recentAccident.timestamp))} · Peak ${String.format("%.1fG", recentAccident.impactIntensity)}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(Modifier.height(10.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Conf ${String.format("%.1f%%", recentAccident.confidence * 100)} · ${recentAccident.syncStatus}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = SlateMuted
                                )
                                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = "Open details", tint = TelemetryCyan, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            // Quick Module Dock
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    QuickModuleChip("Sensors", Icons.Filled.Sensors, TelemetryCyan, Modifier.weight(1f), onOpenSensors)
                    QuickModuleChip("ML Lab", Icons.Filled.Psychology, SafeEmerald, Modifier.weight(1f), onOpenMlLab)
                    QuickModuleChip("Offline", Icons.Filled.Sync, MinorAmber, Modifier.weight(1f), onOpenOfflineMode)
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun LegendRow(label: String, count: Int, color: Color) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Box(Modifier.size(10.dp).clip(CircleShape).background(color))
            Text(label, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFD0DCF0))
        }
        Text(
            text = count.toString(),
            style = MaterialTheme.typography.titleMedium,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun ScenarioTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    accent: Color,
    modifier: Modifier = Modifier,
    tag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(66.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(tag),
        shape = RoundedCornerShape(14.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.55f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(20.dp))
            Column {
                Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White, fontWeight = FontWeight.Bold)
                Text(subtitle, style = MaterialTheme.typography.labelSmall, color = accent)
            }
        }
    }
}

@Composable
private fun QuickModuleChip(
    label: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    TelemetryCard(
        modifier = modifier.clickable(onClick = onClick),
        cornerRadius = 16.dp
    ) {
        Column(
            modifier = Modifier.padding(vertical = 14.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = label, tint = color, modifier = Modifier.size(18.dp))
            }
            Text(label, style = MaterialTheme.typography.labelLarge, color = Color.White)
        }
    }
}
