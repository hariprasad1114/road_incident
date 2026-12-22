package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.UserSession
import com.example.ui.components.AmbientNavyBackdrop
import com.example.ui.components.SimulatedSensorBadge
import com.example.ui.components.TelemetryCard
import com.example.ui.components.TopScreenHeader
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.SafeEmerald
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan
import com.example.ui.theme.TelemetryPurple

@Composable
fun SettingsScreen(
    session: UserSession?,
    countdownSeconds: Int,
    hapticEnabled: Boolean,
    autoSyncEnabled: Boolean,
    soundBannerEnabled: Boolean,
    onUpdateProfile: (String, String, String) -> Unit,
    onUpdateCountdown: (Int) -> Unit,
    onUpdateHaptic: (Boolean) -> Unit,
    onUpdateAutoSync: (Boolean) -> Unit,
    onUpdateSoundBanner: (Boolean) -> Unit,
    onOpenDualAlerts: () -> Unit,
    onOpenOfflineMode: () -> Unit,
    onOpenMlModel: () -> Unit,
    onLogout: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf(session?.name ?: "") }
    var vehicleModel by rememberSaveable { mutableStateOf(session?.vehicleModel ?: "") }
    var vehiclePlate by rememberSaveable { mutableStateOf(session?.vehiclePlate ?: "") }

    LaunchedEffect(session?.userId) {
        if (session != null) {
            name = session.name
            vehicleModel = session.vehicleModel
            vehiclePlate = session.vehiclePlate
        }
    }

    val initials = (session?.name ?: "RS").split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "RS" }

    val colors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = TelemetryCyan,
        unfocusedBorderColor = NavyOutline,
        focusedTextColor = Color.White,
        unfocusedTextColor = Color.White,
        focusedContainerColor = Color(0x88071020),
        unfocusedContainerColor = Color(0x66071020)
    )

    AmbientNavyBackdrop {
        Column(modifier = Modifier.fillMaxSize()) {
            TopScreenHeader(
                title = "Settings & Profile",
                subtitle = session?.email ?: "Driver preferences & system info"
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Glowing Driver Identity Card
                item {
                    TelemetryCard(
                        modifier = Modifier.fillMaxWidth(),
                        borderColor = TelemetryCyan.copy(alpha = 0.42f)
                    ) {
                        Row(
                            modifier = Modifier.padding(18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(62.dp)
                                    .clip(CircleShape)
                                    .background(Brush.linearGradient(listOf(TelemetryCyan, TelemetryPurple))),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(initials, style = MaterialTheme.typography.headlineMedium, color = Color(0xFF071020), fontWeight = FontWeight.Bold)
                            }
                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                Text(session?.name ?: "Driver", style = MaterialTheme.typography.titleLarge, color = Color.White)
                                Text(session?.email ?: "", style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
                                if (session?.isDemoAccount == true) {
                                    SimulatedSensorBadge(text = "DEMO ACCOUNT · LOCAL SQLITE")
                                }
                            }
                        }
                    }
                }

                // Editable Profile
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Vehicle & Driver Info", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Full Name") }, shape = RoundedCornerShape(12.dp), singleLine = true, colors = colors, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = vehicleModel, onValueChange = { vehicleModel = it }, label = { Text("Vehicle Model") }, shape = RoundedCornerShape(12.dp), singleLine = true, colors = colors, modifier = Modifier.fillMaxWidth())
                            OutlinedTextField(value = vehiclePlate, onValueChange = { vehiclePlate = it }, label = { Text("License Plate") }, shape = RoundedCornerShape(12.dp), singleLine = true, colors = colors, modifier = Modifier.fillMaxWidth())
                            Button(
                                onClick = { onUpdateProfile(name, vehicleModel, vehiclePlate) },
                                colors = ButtonDefaults.buttonColors(containerColor = TelemetryCyan),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("save_profile_button")
                            ) {
                                Text("Save Profile", color = Color(0xFF071020), fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Management Links
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            SettingsNavRow("Dual Emergency Contacts", "Manage Contact 1 & Contact 2 alerts", Icons.Filled.ContactPhone, EmergencyRed, "settings_contacts_row", onOpenDualAlerts)
                            SettingsNavRow("Offline Mode & Sync Queue", "Connectivity toggle & FastAPI URL", Icons.Filled.CloudSync, TelemetryCyan, "settings_offline_row", onOpenOfflineMode)
                            SettingsNavRow("ML Severity Model Info", "RF-RFE rankings & confusion matrix", Icons.Filled.Psychology, SafeEmerald, "settings_ml_row", onOpenMlModel)
                        }
                    }
                }

                // Monitoring & Alert Preferences
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Monitoring & Alert Preferences", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            Column {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Text("False-Alarm Countdown", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text("${countdownSeconds}s", style = MaterialTheme.typography.labelMedium, color = TelemetryCyan, fontWeight = FontWeight.Bold)
                                }
                                Slider(
                                    value = countdownSeconds.toFloat(),
                                    onValueChange = { onUpdateCountdown(it.toInt()) },
                                    valueRange = 3f..15f,
                                    steps = 11,
                                    colors = SliderDefaults.colors(thumbColor = TelemetryCyan, activeTrackColor = TelemetryCyan)
                                )
                            }
                            ToggleRow("Haptic Impact Vibration", "Vibrate on collision detection", hapticEnabled, onUpdateHaptic)
                            ToggleRow("Auto-Sync When Online", "Automatically flush SQLite queue", autoSyncEnabled, onUpdateAutoSync)
                            ToggleRow("Prominent Alert Banners", "Show confirmation snackbars & statuses", soundBannerEnabled, onUpdateSoundBanner)
                        }
                    }
                }

                // About Project
                item {
                    TelemetryCard(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Filled.Info, contentDescription = null, tint = TelemetryCyan)
                                Text("About RoadSafe AI", style = MaterialTheme.typography.titleLarge, color = Color.White)
                            }
                            Text(
                                text = "App-Based Hybrid RF-RFE and Deep Learning Model for Real-Time Road Accident Severity Prediction Using Offline IoT Sensors with Dual Emergency Alert.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Native Android (Kotlin + Jetpack Compose + Material 3) · Room/SQLite offline storage · On-device trained RF-RFE + Deep MLP.",
                                style = MaterialTheme.typography.labelSmall,
                                color = SlateMuted
                            )
                        }
                    }
                }

                item {
                    OutlinedButton(
                        onClick = onLogout,
                        border = BorderStroke(1.dp, EmergencyRed),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("logout_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = null, tint = EmergencyRed)
                        Spacer(Modifier.width(8.dp))
                        Text("Sign Out", color = EmergencyRed, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.height(18.dp))
                }
            }
        }
    }
}

@Composable
private fun SettingsNavRow(
    title: String,
    subtitle: String,
    icon: ImageVector,
    tint: Color,
    tag: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 12.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(10.dp),
            color = tint.copy(alpha = 0.14f),
            modifier = Modifier.size(38.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
        }
        Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = SlateMuted)
    }
}

@Composable
private fun ToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = SlateMuted)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = SafeEmerald)
        )
    }
}
