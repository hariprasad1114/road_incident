package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Psychology
import androidx.compose.material.icons.outlined.Sensors
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.screens.AccidentDetectionDialog
import com.example.ui.screens.AccidentDetailsScreen
import com.example.ui.screens.AccidentHistoryScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DualAlertScreen
import com.example.ui.screens.MlPredictionScreen
import com.example.ui.screens.OfflineModeScreen
import com.example.ui.screens.SensorSimulationScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.theme.EmergencyRed
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyPrimary
import com.example.ui.theme.RoadSafeTheme
import com.example.ui.theme.SlateMuted
import com.example.ui.theme.TelemetryCyan
import com.example.ui.viewmodel.AppRoute
import com.example.ui.viewmodel.RoadSafeViewModel

private data class TopLevelTab(
    val route: AppRoute,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val tag: String
)

private val TopLevelTabs = listOf(
    TopLevelTab(AppRoute.Dashboard, "Dashboard", Icons.Filled.Dashboard, Icons.Outlined.Dashboard, "nav_dashboard"),
    TopLevelTab(AppRoute.Sensors, "Sensors", Icons.Filled.Sensors, Icons.Outlined.Sensors, "nav_sensors"),
    TopLevelTab(AppRoute.MlPrediction, "ML Lab", Icons.Filled.Psychology, Icons.Outlined.Psychology, "nav_ml"),
    TopLevelTab(AppRoute.History, "History", Icons.Filled.History, Icons.Outlined.History, "nav_history"),
    TopLevelTab(AppRoute.Settings, "Settings", Icons.Filled.Settings, Icons.Outlined.Settings, "nav_settings")
)

class MainActivity : ComponentActivity() {
    private val viewModel: RoadSafeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RoadSafeTheme(darkTheme = true) {
                RoadSafeApp(viewModel)
            }
        }
    }
}

@Composable
private fun RoadSafeApp(viewModel: RoadSafeViewModel) {
    val route by viewModel.currentRoute.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val authError by viewModel.authError.collectAsStateWithLifecycle()
    val authLoading by viewModel.authLoading.collectAsStateWithLifecycle()
    val isMonitoring by viewModel.isMonitoring.collectAsStateWithLifecycle()
    val activeScenario by viewModel.activeScenario.collectAsStateWithLifecycle()
    val currentReading by viewModel.currentReading.collectAsStateWithLifecycle()
    val sensorHistory by viewModel.sensorHistory.collectAsStateWithLifecycle()
    val lastDetection by viewModel.lastDetection.collectAsStateWithLifecycle()
    val lastPrediction by viewModel.lastPrediction.collectAsStateWithLifecycle()
    val pendingDetection by viewModel.pendingDetection.collectAsStateWithLifecycle()
    val networkStatus by viewModel.networkStatus.collectAsStateWithLifecycle()
    val accidents by viewModel.accidents.collectAsStateWithLifecycle()
    val contacts by viewModel.contacts.collectAsStateWithLifecycle()
    val allAlerts by viewModel.allAlerts.collectAsStateWithLifecycle()
    val syncQueue by viewModel.syncQueue.collectAsStateWithLifecycle()
    val syncMessage by viewModel.syncMessage.collectAsStateWithLifecycle()
    val isSyncing by viewModel.isSyncing.collectAsStateWithLifecycle()
    val apiBaseUrl by viewModel.apiBaseUrl.collectAsStateWithLifecycle()
    val countdownSeconds by viewModel.countdownSeconds.collectAsStateWithLifecycle()
    val hapticEnabled by viewModel.hapticEnabled.collectAsStateWithLifecycle()
    val autoSyncEnabled by viewModel.autoSyncEnabled.collectAsStateWithLifecycle()
    val soundBannerEnabled by viewModel.soundBannerEnabled.collectAsStateWithLifecycle()
    val snackbarMessage by viewModel.snackbarMessage.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }
    val pendingSyncCount = remember(syncQueue) {
        syncQueue.count { it.syncStatus in listOf("PENDING", "FAILED") }
    }

    LaunchedEffect(snackbarMessage) {
        val msg = snackbarMessage ?: return@LaunchedEffect
        if (soundBannerEnabled) {
            snackbarHostState.showSnackbar(msg)
        }
        viewModel.clearSnackbar()
    }

    when (route) {
        AppRoute.Splash -> SplashScreen()
        AppRoute.Auth -> AuthScreen(
            isLoading = authLoading,
            errorMessage = authError,
            onClearError = viewModel::clearAuthError,
            onLogin = viewModel::login,
            onRegister = viewModel::register,
            onDemoLogin = viewModel::loginWithDemo
        )
        else -> {
            val showChrome = route in listOf(
                AppRoute.Dashboard,
                AppRoute.Sensors,
                AppRoute.MlPrediction,
                AppRoute.History,
                AppRoute.Settings
            )

            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useRail = maxWidth >= 700.dp

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = NavyPrimary,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showChrome && !useRail) {
                            Box(
                                modifier = Modifier
                                    .windowInsetsPadding(WindowInsets.navigationBars)
                                    .padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(26.dp),
                                    color = Color(0xEC0A1529),
                                    border = BorderStroke(
                                        1.dp,
                                        Brush.horizontalGradient(
                                            listOf(
                                                Color.White.copy(alpha = 0.16f),
                                                TelemetryCyan.copy(alpha = 0.25f),
                                                Color.White.copy(alpha = 0.12f)
                                            )
                                        )
                                    ),
                                    shadowElevation = 14.dp
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 8.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceEvenly,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        TopLevelTabs.forEach { tab ->
                                            val selected = route == tab.route
                                            val tint = if (selected) TelemetryCyan else SlateMuted
                                            Surface(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(54.dp)
                                                    .clip(RoundedCornerShape(20.dp))
                                                    .clickable { viewModel.selectTopLevelTab(tab.route) }
                                                    .testTag(tab.tag),
                                                shape = RoundedCornerShape(20.dp),
                                                color = if (selected) TelemetryCyan.copy(alpha = 0.16f) else Color.Transparent,
                                                border = if (selected) BorderStroke(1.dp, TelemetryCyan.copy(alpha = 0.35f)) else null
                                            ) {
                                                Column(
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.Center
                                                ) {
                                                    if (tab.route == AppRoute.History && pendingSyncCount > 0) {
                                                        BadgedBox(badge = {
                                                            Badge(containerColor = EmergencyRed) {
                                                                Text(pendingSyncCount.toString(), color = Color.White)
                                                            }
                                                        }) {
                                                            Icon(
                                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                                contentDescription = tab.label,
                                                                tint = tint
                                                            )
                                                        }
                                                    } else {
                                                        Icon(
                                                            imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                            contentDescription = tab.label,
                                                            tint = tint
                                                        )
                                                    }
                                                    Text(
                                                        text = tab.label,
                                                        style = MaterialTheme.typography.labelSmall,
                                                        color = tint
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        if (showChrome && useRail) {
                            NavigationRail(
                                containerColor = NavyDeep,
                                contentColor = Color.White,
                                modifier = Modifier.fillMaxHeight()
                            ) {
                                TopLevelTabs.forEach { tab ->
                                    val selected = route == tab.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { viewModel.selectTopLevelTab(tab.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                                contentDescription = tab.label
                                            )
                                        },
                                        label = { Text(tab.label) },
                                        colors = NavigationRailItemDefaults.colors(
                                            selectedIconColor = TelemetryCyan,
                                            selectedTextColor = TelemetryCyan,
                                            unselectedIconColor = SlateMuted,
                                            unselectedTextColor = SlateMuted,
                                            indicatorColor = TelemetryCyan.copy(alpha = 0.16f)
                                        ),
                                        modifier = Modifier.testTag(tab.tag)
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        ) {
                            when (val cur = route) {
                                AppRoute.Dashboard -> DashboardScreen(
                                    session = session,
                                    isMonitoring = isMonitoring,
                                    networkStatus = networkStatus,
                                    accidents = accidents,
                                    contacts = contacts,
                                    pendingSyncCount = pendingSyncCount,
                                    onStartMonitoring = viewModel::startMonitoring,
                                    onStopMonitoring = viewModel::stopMonitoring,
                                    onOpenSensors = { viewModel.selectTopLevelTab(AppRoute.Sensors) },
                                    onOpenMlLab = { viewModel.selectTopLevelTab(AppRoute.MlPrediction) },
                                    onOpenContacts = { viewModel.navigateTo(AppRoute.DualAlerts) },
                                    onOpenOfflineMode = { viewModel.navigateTo(AppRoute.OfflineMode) },
                                    onOpenAccidentDetails = { id -> viewModel.navigateTo(AppRoute.AccidentDetails(id)) },
                                    onRunDemoScenario = { scenario -> viewModel.selectScenario(scenario, triggerImmediately = true) }
                                )

                                AppRoute.Sensors -> SensorSimulationScreen(
                                    isMonitoring = isMonitoring,
                                    activeScenario = activeScenario,
                                    currentReading = currentReading,
                                    history = sensorHistory,
                                    lastDetection = lastDetection,
                                    onStartMonitoring = viewModel::startMonitoring,
                                    onStopMonitoring = viewModel::stopMonitoring,
                                    onSelectScenario = { scenario -> viewModel.selectScenario(scenario, triggerImmediately = true) },
                                    onRunManualReading = viewModel::runManualReading
                                )

                                AppRoute.MlPrediction -> MlPredictionScreen(
                                    modelInfo = viewModel.modelInfo,
                                    lastPrediction = lastPrediction
                                )

                                AppRoute.History -> AccidentHistoryScreen(
                                    accidents = accidents,
                                    onOpenDetails = { id -> viewModel.navigateTo(AppRoute.AccidentDetails(id)) },
                                    onClearAll = viewModel::clearHistory
                                )

                                AppRoute.Settings -> SettingsScreen(
                                    session = session,
                                    countdownSeconds = countdownSeconds,
                                    hapticEnabled = hapticEnabled,
                                    autoSyncEnabled = autoSyncEnabled,
                                    soundBannerEnabled = soundBannerEnabled,
                                    onUpdateProfile = viewModel::updateProfile,
                                    onUpdateCountdown = viewModel::updateCountdownSeconds,
                                    onUpdateHaptic = viewModel::updateHapticEnabled,
                                    onUpdateAutoSync = viewModel::updateAutoSyncEnabled,
                                    onUpdateSoundBanner = viewModel::updateSoundBannerEnabled,
                                    onOpenDualAlerts = { viewModel.navigateTo(AppRoute.DualAlerts) },
                                    onOpenOfflineMode = { viewModel.navigateTo(AppRoute.OfflineMode) },
                                    onOpenMlModel = { viewModel.selectTopLevelTab(AppRoute.MlPrediction) },
                                    onLogout = viewModel::logout
                                )

                                is AppRoute.AccidentDetails -> {
                                    val accident = accidents.firstOrNull { it.accidentId == cur.accidentId }
                                    val alertsForAccident by viewModel.observeAlertsFor(cur.accidentId)
                                        .collectAsStateWithLifecycle(initialValue = emptyList())
                                    AccidentDetailsScreen(
                                        accident = accident,
                                        alerts = alertsForAccident,
                                        onBack = { viewModel.navigateBack() },
                                        onDelete = viewModel::deleteAccident,
                                        onSmsDraftOpened = viewModel::markSmsDraftOpened
                                    )
                                }

                                AppRoute.DualAlerts -> DualAlertScreen(
                                    contacts = contacts,
                                    alerts = allAlerts,
                                    onBack = { viewModel.navigateBack() },
                                    onSaveContact = viewModel::saveEmergencyContact
                                )

                                AppRoute.OfflineMode -> OfflineModeScreen(
                                    networkStatus = networkStatus,
                                    syncQueue = syncQueue,
                                    apiBaseUrl = apiBaseUrl,
                                    isSyncing = isSyncing,
                                    syncMessage = syncMessage,
                                    onBack = { viewModel.navigateBack() },
                                    onToggleSimulatedOffline = viewModel::setSimulatedOffline,
                                    onSyncNow = { viewModel.triggerSync(autoTriggered = false) },
                                    onSaveApiUrl = viewModel::saveApiBaseUrl
                                )

                                AppRoute.Splash, AppRoute.Auth -> Unit
                            }
                        }
                    }
                }
            }
        }
    }

    pendingDetection?.let { pending ->
        AccidentDetectionDialog(
            pending = pending,
            onCancelFalseAlarm = { viewModel.cancelPendingDetection(showMessage = true) },
            onConfirmNow = viewModel::confirmPendingAccident
        )
    }
}
