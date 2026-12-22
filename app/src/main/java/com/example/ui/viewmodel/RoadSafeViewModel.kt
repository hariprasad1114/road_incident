package com.example.ui.viewmodel

import android.app.Application
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AccidentEntity
import com.example.data.local.EmergencyAlertEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.RoadSafeDatabase
import com.example.data.local.SyncQueueEntity
import com.example.data.model.DetectionOutcome
import com.example.data.model.MlModelInfo
import com.example.data.model.NetworkStatus
import com.example.data.model.PendingDetection
import com.example.data.model.PredictionResult
import com.example.data.model.SensorReading
import com.example.data.model.SimulationScenario
import com.example.data.model.UserSession
import com.example.data.repository.RoadSafeRepository
import com.example.ml.AccidentDetector
import com.example.ml.SensorSimulator
import com.example.ml.SeverityPredictor
import com.example.network.NetworkMonitor
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppRoute {
    data object Splash : AppRoute
    data object Auth : AppRoute
    data object Dashboard : AppRoute
    data object Sensors : AppRoute
    data object MlPrediction : AppRoute
    data object History : AppRoute
    data object Settings : AppRoute
    data class AccidentDetails(val accidentId: String) : AppRoute
    data object DualAlerts : AppRoute
    data object OfflineMode : AppRoute
}

@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class RoadSafeViewModel(application: Application) : AndroidViewModel(application) {

    private val database = RoadSafeDatabase.getInstance(application)
    private val repository = RoadSafeRepository(application, database.roadSafeDao())
    private val predictor = SeverityPredictor(application)
    private val detector = AccidentDetector(cooldownMs = 8_000L)
    private val simulator = SensorSimulator()
    private val networkMonitor = NetworkMonitor(application)

    val modelInfo: MlModelInfo = predictor.modelInfo

    private val _currentRoute = MutableStateFlow<AppRoute>(AppRoute.Splash)
    val currentRoute: StateFlow<AppRoute> = _currentRoute.asStateFlow()

    private val _backStack = mutableListOf<AppRoute>()

    private val _session = MutableStateFlow<UserSession?>(null)
    val session: StateFlow<UserSession?> = _session.asStateFlow()

    private val _authError = MutableStateFlow<String?>(null)
    val authError: StateFlow<String?> = _authError.asStateFlow()

    private val _authLoading = MutableStateFlow(false)
    val authLoading: StateFlow<Boolean> = _authLoading.asStateFlow()

    // Live monitoring & sensor simulation state
    private val _isMonitoring = MutableStateFlow(false)
    val isMonitoring: StateFlow<Boolean> = _isMonitoring.asStateFlow()

    private val _activeScenario = MutableStateFlow(SimulationScenario.NORMAL)
    val activeScenario: StateFlow<SimulationScenario> = _activeScenario.asStateFlow()

    private val _currentReading = MutableStateFlow(simulator.oneShotScenario(SimulationScenario.NORMAL))
    val currentReading: StateFlow<SensorReading> = _currentReading.asStateFlow()

    private val _sensorHistory = MutableStateFlow<List<SensorReading>>(
        List(28) { simulator.nextReading(SimulationScenario.NORMAL) }
    )
    val sensorHistory: StateFlow<List<SensorReading>> = _sensorHistory.asStateFlow()

    private val _lastDetection = MutableStateFlow<DetectionOutcome?>(null)
    val lastDetection: StateFlow<DetectionOutcome?> = _lastDetection.asStateFlow()

    private val _lastPrediction = MutableStateFlow<PredictionResult?>(
        predictor.predict(simulator.oneShotScenario(SimulationScenario.MODERATE_ACCIDENT))
    )
    val lastPrediction: StateFlow<PredictionResult?> = _lastPrediction.asStateFlow()

    private val _pendingDetection = MutableStateFlow<PendingDetection?>(null)
    val pendingDetection: StateFlow<PendingDetection?> = _pendingDetection.asStateFlow()

    // Network & Offline demo state
    private val _simulatedOffline = MutableStateFlow(false)
    private val _hasSystemNetwork = MutableStateFlow(true)
    val networkStatus: StateFlow<NetworkStatus> = combine(_hasSystemNetwork, _simulatedOffline) { sys, sim ->
        NetworkStatus(hasSystemNetwork = sys, simulatedOffline = sim)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), NetworkStatus(true, false))

    private val _syncMessage = MutableStateFlow<String?>(null)
    val syncMessage: StateFlow<String?> = _syncMessage.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    // Preferences
    private val _apiBaseUrl = MutableStateFlow(repository.getApiBaseUrl())
    val apiBaseUrl: StateFlow<String> = _apiBaseUrl.asStateFlow()

    private val _countdownSeconds = MutableStateFlow(repository.getCountdownSeconds())
    val countdownSeconds: StateFlow<Int> = _countdownSeconds.asStateFlow()

    private val _hapticEnabled = MutableStateFlow(repository.isHapticEnabled())
    val hapticEnabled: StateFlow<Boolean> = _hapticEnabled.asStateFlow()

    private val _autoSyncEnabled = MutableStateFlow(repository.isAutoSyncEnabled())
    val autoSyncEnabled: StateFlow<Boolean> = _autoSyncEnabled.asStateFlow()

    private val _soundBannerEnabled = MutableStateFlow(repository.isSoundBannerEnabled())
    val soundBannerEnabled: StateFlow<Boolean> = _soundBannerEnabled.asStateFlow()

    // Room Flows
    val accidents: StateFlow<List<AccidentEntity>> = repository.allAccidents
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allAlerts: StateFlow<List<EmergencyAlertEntity>> = repository.allAlerts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val syncQueue: StateFlow<List<SyncQueueEntity>> = repository.syncQueue
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val contacts: StateFlow<List<EmergencyContactEntity>> = _session
        .flatMapLatest { s ->
            if (s == null) flowOf(emptyList()) else repository.observeContacts(s.userId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var monitoringJob: Job? = null
    private var countdownJob: Job? = null
    private var lastAutoOnline: Boolean? = null

    init {
        viewModelScope.launch {
            repository.ensureDemoAccountExists()
            val restored = repository.restoreSession()
            _session.value = restored
            delay(1750L)
            _currentRoute.value = if (restored != null) AppRoute.Dashboard else AppRoute.Auth
        }

        viewModelScope.launch {
            networkMonitor.observeSystemConnectivity().collect { online ->
                _hasSystemNetwork.value = online
            }
        }

        viewModelScope.launch {
            networkStatus.collect { status ->
                val wasOnline = lastAutoOnline
                lastAutoOnline = status.isEffectivelyOnline
                if (wasOnline == false && status.isEffectivelyOnline && _autoSyncEnabled.value) {
                    triggerSync(autoTriggered = true)
                }
            }
        }
    }

    // Navigation
    fun navigateTo(route: AppRoute, clearStack: Boolean = false) {
        if (route == _currentRoute.value) return
        if (clearStack) {
            _backStack.clear()
        } else {
            val cur = _currentRoute.value
            if (cur !is AppRoute.Splash && cur !is AppRoute.Auth) {
                _backStack.add(cur)
                if (_backStack.size > 16) _backStack.removeAt(0)
            }
        }
        _currentRoute.value = route
    }

    fun selectTopLevelTab(route: AppRoute) {
        _backStack.clear()
        _currentRoute.value = route
    }

    fun navigateBack(): Boolean {
        return if (_backStack.isNotEmpty()) {
            _currentRoute.value = _backStack.removeAt(_backStack.lastIndex)
            true
        } else if (_currentRoute.value != AppRoute.Dashboard && _session.value != null) {
            _currentRoute.value = AppRoute.Dashboard
            true
        } else {
            false
        }
    }

    // Auth
    fun clearAuthError() {
        _authError.value = null
    }

    fun loginWithDemo() {
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            val user = repository.loginDemo()
            _session.value = user
            _authLoading.value = false
            navigateTo(AppRoute.Dashboard, clearStack = true)
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || !email.contains("@")) {
            _authError.value = "Enter a valid email address."
            return
        }
        if (password.length < 6) {
            _authError.value = "Password must be at least 6 characters."
            return
        }
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.login(email, password)
                .onSuccess { user ->
                    _session.value = user
                    navigateTo(AppRoute.Dashboard, clearStack = true)
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Login failed."
                }
            _authLoading.value = false
        }
    }

    fun register(
        name: String,
        email: String,
        password: String,
        vehicleModel: String,
        vehiclePlate: String
    ) {
        when {
            name.trim().length < 2 -> {
                _authError.value = "Enter your full name."
                return
            }
            email.isBlank() || !email.contains("@") -> {
                _authError.value = "Enter a valid email address."
                return
            }
            password.length < 6 -> {
                _authError.value = "Password must be at least 6 characters."
                return
            }
        }
        viewModelScope.launch {
            _authLoading.value = true
            _authError.value = null
            repository.register(name, email, password, vehicleModel, vehiclePlate)
                .onSuccess { user ->
                    _session.value = user
                    navigateTo(AppRoute.Dashboard, clearStack = true)
                }
                .onFailure { err ->
                    _authError.value = err.message ?: "Registration failed."
                }
            _authLoading.value = false
        }
    }

    fun updateProfile(name: String, vehicleModel: String, vehiclePlate: String) {
        val current = _session.value ?: return
        viewModelScope.launch {
            repository.updateProfile(current.userId, name, vehicleModel, vehiclePlate)
                .onSuccess {
                    _session.value = it
                    _snackbarMessage.value = "Profile updated."
                }
        }
    }

    fun logout() {
        stopMonitoring()
        cancelPendingDetection(showMessage = false)
        repository.logout()
        _session.value = null
        navigateTo(AppRoute.Auth, clearStack = true)
    }

    // Monitoring & Simulation
    fun startMonitoring() {
        if (_isMonitoring.value) return
        _isMonitoring.value = true
        _snackbarMessage.value = "IoT monitoring active (simulated stream)."
        monitoringJob?.cancel()
        monitoringJob = viewModelScope.launch {
            while (_isMonitoring.value) {
                val reading = simulator.nextReading(_activeScenario.value)
                appendReading(reading)
                // Only run continuous detection — never inject random unrequested crashes
                if (_activeScenario.value.isAccidentDemo && _pendingDetection.value == null) {
                    val outcome = detector.evaluate(reading)
                    _lastDetection.value = outcome
                    if (outcome.isAccidentDetected) {
                        onPotentialAccidentDetected(outcome)
                    }
                } else if (!_activeScenario.value.isAccidentDemo) {
                    _lastDetection.value = detector.evaluate(reading, bypassCooldown = true)
                }
                delay(650L)
            }
        }
    }

    fun stopMonitoring() {
        _isMonitoring.value = false
        monitoringJob?.cancel()
        monitoringJob = null
    }

    fun selectScenario(scenario: SimulationScenario, triggerImmediately: Boolean = true) {
        _activeScenario.value = scenario
        val sample = simulator.oneShotScenario(scenario)
        appendReading(sample)

        if (!triggerImmediately) return

        // Reset cooldown for explicit user-triggered demo buttons so faculty can test back-to-back scenarios
        detector.resetCooldown()
        val outcome = detector.evaluate(sample, bypassCooldown = true)
        _lastDetection.value = outcome

        // Always update ML prediction preview for transparency on accident scenarios
        if (outcome.isAccidentDetected) {
            onPotentialAccidentDetected(outcome)
        } else {
            _snackbarMessage.value = "${scenario.title}: No accident detected."
        }
    }

    fun runManualReading(
        accelX: Double,
        accelY: Double,
        accelZ: Double,
        vibration: Double,
        impactG: Double,
        jerkRate: Double,
        speedKmh: Double
    ) {
        val manual = SensorReading(
            timestampMs = System.currentTimeMillis(),
            accelX = accelX,
            accelY = accelY,
            accelZ = accelZ,
            vibration = vibration,
            impactIntensity = impactG,
            jerkRate = jerkRate,
            speedKmh = speedKmh,
            movementStatus = if (impactG >= 2.8) "Manual Impact Input" else "Manual Test Input",
            isSimulated = true,
            scenario = _activeScenario.value
        )
        appendReading(manual)
        val prediction = predictor.predict(manual)
        _lastPrediction.value = prediction

        val outcome = detector.evaluate(manual, bypassCooldown = true)
        _lastDetection.value = outcome
        if (outcome.isAccidentDetected) {
            onPotentialAccidentDetected(outcome, precomputedPrediction = prediction)
        } else {
            _snackbarMessage.value = "Manual test below accident threshold. ML preview updated (${prediction.severity.label})."
        }
    }

    private fun appendReading(reading: SensorReading) {
        _currentReading.value = reading
        _sensorHistory.value = (_sensorHistory.value + reading).takeLast(32)
    }

    private fun onPotentialAccidentDetected(
        outcome: DetectionOutcome,
        precomputedPrediction: PredictionResult? = null
    ) {
        val prediction = precomputedPrediction ?: predictor.predict(outcome.reading)
        _lastPrediction.value = prediction
        triggerHaptic()

        val total = _countdownSeconds.value
        _pendingDetection.value = PendingDetection(
            detection = outcome,
            prediction = prediction,
            secondsRemaining = total,
            totalSeconds = total
        )

        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = total
            while (remaining > 0 && _pendingDetection.value != null) {
                delay(1000L)
                remaining--
                val cur = _pendingDetection.value ?: break
                _pendingDetection.value = cur.copy(secondsRemaining = remaining)
            }
            if (_pendingDetection.value != null && remaining == 0) {
                confirmPendingAccident()
            }
        }
    }

    fun cancelPendingDetection(showMessage: Boolean = true) {
        countdownJob?.cancel()
        countdownJob = null
        _pendingDetection.value = null
        _activeScenario.value = SimulationScenario.NORMAL
        if (showMessage) {
            _snackbarMessage.value = "False alarm cancelled. Returning to Normal Driving."
        }
    }

    fun confirmPendingAccident() {
        val pending = _pendingDetection.value ?: return
        val user = _session.value ?: return
        countdownJob?.cancel()
        countdownJob = null
        _pendingDetection.value = null
        _activeScenario.value = SimulationScenario.NORMAL

        viewModelScope.launch {
            val saved = repository.recordConfirmedAccidentAndDispatchAlerts(
                userId = user.userId,
                detection = pending.detection,
                prediction = pending.prediction,
                isOnline = networkStatus.value.isEffectivelyOnline
            )
            _snackbarMessage.value = if (networkStatus.value.isEffectivelyOnline) {
                "${saved.severity} accident logged & dual simulated alerts sent."
            } else {
                "Saved offline in SQLite. Queued for sync & dual alerts."
            }
            navigateTo(AppRoute.AccidentDetails(saved.accidentId))
        }
    }

    // Contacts & Alerts
    fun saveEmergencyContact(slot: Int, name: String, phone: String, relationship: String) {
        val user = _session.value ?: return
        if (name.isBlank() || phone.trim().length < 7) {
            _snackbarMessage.value = "Enter a valid contact name and phone number."
            return
        }
        viewModelScope.launch {
            repository.saveContact(user.userId, slot, name, phone, relationship.ifBlank { "Emergency Contact" })
            _snackbarMessage.value = "Emergency Contact $slot saved."
        }
    }

    fun observeAlertsFor(accidentId: String) = repository.observeAlertsForAccident(accidentId)

    fun markSmsDraftOpened(alertId: Long, accidentId: String) {
        viewModelScope.launch {
            repository.markAlertSmsDraftOpened(alertId, accidentId)
            _snackbarMessage.value = "SMS app opened with pre-filled emergency message."
        }
    }

    // History
    fun deleteAccident(accidentId: String) {
        viewModelScope.launch {
            repository.deleteAccident(accidentId)
            _snackbarMessage.value = "Accident record deleted."
            if (_currentRoute.value is AppRoute.AccidentDetails) {
                navigateBack()
            }
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAllAccidents()
            _snackbarMessage.value = "Accident history cleared."
        }
    }

    // Offline & Sync
    fun setSimulatedOffline(offline: Boolean) {
        _simulatedOffline.value = offline
        _snackbarMessage.value = if (offline) {
            "Offline Demo Mode enabled — new accidents will queue locally."
        } else {
            "Network restored in demo."
        }
    }

    fun triggerSync(autoTriggered: Boolean = false) {
        if (_isSyncing.value) return
        viewModelScope.launch {
            _isSyncing.value = true
            val result = repository.syncPendingQueue(networkStatus.value.isEffectivelyOnline)
            _syncMessage.value = result.message
            if (!autoTriggered || result.synced > 0 || result.failed > 0) {
                _snackbarMessage.value = result.message
            }
            _isSyncing.value = false
        }
    }

    fun saveApiBaseUrl(url: String) {
        repository.setApiBaseUrl(url)
        _apiBaseUrl.value = url.trim()
        _snackbarMessage.value = if (url.isBlank()) {
            "Using standalone local demo sync mode."
        } else {
            "Backend URL saved: ${url.trim()}"
        }
    }

    // Preferences
    fun updateCountdownSeconds(sec: Int) {
        repository.setCountdownSeconds(sec)
        _countdownSeconds.value = sec
    }

    fun updateHapticEnabled(enabled: Boolean) {
        repository.setHapticEnabled(enabled)
        _hapticEnabled.value = enabled
    }

    fun updateAutoSyncEnabled(enabled: Boolean) {
        repository.setAutoSyncEnabled(enabled)
        _autoSyncEnabled.value = enabled
    }

    fun updateSoundBannerEnabled(enabled: Boolean) {
        repository.setSoundBannerEnabled(enabled)
        _soundBannerEnabled.value = enabled
    }

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }

    private fun triggerHaptic() {
        if (!_hapticEnabled.value) return
        runCatching {
            val ctx = getApplication<Application>()
            val vibrator = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                (ctx.getSystemService(VibratorManager::class.java))?.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                ctx.getSystemService(Vibrator::class.java)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                vibrator?.vibrate(VibrationEffect.createWaveform(longArrayOf(0, 220, 120, 260), -1))
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(300)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        monitoringJob?.cancel()
        countdownJob?.cancel()
    }
}
