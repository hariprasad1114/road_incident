package com.example.data.repository

import android.content.Context
import com.example.data.local.AccidentEntity
import com.example.data.local.EmergencyAlertEntity
import com.example.data.local.EmergencyContactEntity
import com.example.data.local.RoadSafeDao
import com.example.data.local.SyncQueueEntity
import com.example.data.local.UserEntity
import com.example.data.model.DetectionOutcome
import com.example.data.model.PredictionResult
import com.example.data.model.UserSession
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import java.security.MessageDigest
import java.security.SecureRandom
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import java.util.concurrent.TimeUnit

class RoadSafeRepository(
    context: Context,
    private val dao: RoadSafeDao
) {
    private val prefs = context.getSharedPreferences("roadsafe_prefs", Context.MODE_PRIVATE)
    private val httpClient = OkHttpClient.Builder()
        .connectTimeout(4, TimeUnit.SECONDS)
        .readTimeout(4, TimeUnit.SECONDS)
        .build()

    val allAccidents: Flow<List<AccidentEntity>> = dao.observeAllAccidents()
    val allAlerts: Flow<List<EmergencyAlertEntity>> = dao.observeAllAlerts()
    val syncQueue: Flow<List<SyncQueueEntity>> = dao.observeSyncQueue()

    fun observeContacts(userId: Long): Flow<List<EmergencyContactEntity>> =
        dao.observeContacts(userId)

    fun observeAlertsForAccident(accidentId: String): Flow<List<EmergencyAlertEntity>> =
        dao.observeAlertsForAccident(accidentId)

    fun getSavedUserId(): Long = prefs.getLong(KEY_ACTIVE_USER_ID, -1L)
    fun getApiBaseUrl(): String = prefs.getString(KEY_API_BASE_URL, "") ?: ""
    fun setApiBaseUrl(url: String) = prefs.edit().putString(KEY_API_BASE_URL, url.trim()).apply()
    fun getCountdownSeconds(): Int = prefs.getInt(KEY_COUNTDOWN_SECONDS, 6).coerceIn(3, 15)
    fun setCountdownSeconds(sec: Int) = prefs.edit().putInt(KEY_COUNTDOWN_SECONDS, sec.coerceIn(3, 15)).apply()
    fun isHapticEnabled(): Boolean = prefs.getBoolean(KEY_HAPTIC_ENABLED, true)
    fun setHapticEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_HAPTIC_ENABLED, enabled).apply()
    fun isAutoSyncEnabled(): Boolean = prefs.getBoolean(KEY_AUTO_SYNC_ENABLED, true)
    fun setAutoSyncEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_AUTO_SYNC_ENABLED, enabled).apply()
    fun isSoundBannerEnabled(): Boolean = prefs.getBoolean(KEY_SOUND_BANNER, true)
    fun setSoundBannerEnabled(enabled: Boolean) = prefs.edit().putBoolean(KEY_SOUND_BANNER, enabled).apply()

    suspend fun ensureDemoAccountExists(): UserEntity = withContext(Dispatchers.IO) {
        val existing = dao.getUserByEmail(DEMO_EMAIL)
        if (existing != null) {
            seedDefaultContactsIfMissing(existing.userId)
            return@withContext existing
        }
        val salt = generateSalt()
        val hash = hashPassword("demo1234", salt)
        val user = UserEntity(
            name = "Aarav Mehta (Demo)",
            email = DEMO_EMAIL,
            passwordHash = hash,
            salt = salt,
            vehicleModel = "RoadSafe EV Sedan",
            vehiclePlate = "KA-01-RS-2026",
            isDemo = true
        )
        val id = dao.insertUser(user)
        seedDefaultContactsIfMissing(id)
        user.copy(userId = id)
    }

    private suspend fun seedDefaultContactsIfMissing(userId: Long) {
        val existing = dao.getContacts(userId)
        if (existing.none { it.slotNumber == 1 }) {
            dao.upsertContact(
                EmergencyContactEntity(
                    userId = userId,
                    slotNumber = 1,
                    contactName = "Priya Mehta",
                    phoneNumber = "+919876543210",
                    relationship = "Family"
                )
            )
        }
        if (existing.none { it.slotNumber == 2 }) {
            dao.upsertContact(
                EmergencyContactEntity(
                    userId = userId,
                    slotNumber = 2,
                    contactName = "City Trauma Desk",
                    phoneNumber = "+911080001080",
                    relationship = "Emergency Services"
                )
            )
        }
    }

    suspend fun restoreSession(): UserSession? = withContext(Dispatchers.IO) {
        ensureDemoAccountExists()
        val savedId = getSavedUserId()
        if (savedId <= 0L) return@withContext null
        val user = dao.getUserById(savedId) ?: return@withContext null
        user.toSession()
    }

    suspend fun loginDemo(): UserSession = withContext(Dispatchers.IO) {
        val user = ensureDemoAccountExists()
        prefs.edit().putLong(KEY_ACTIVE_USER_ID, user.userId).apply()
        user.toSession()
    }

    suspend fun login(email: String, password: String): Result<UserSession> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase(Locale.US)
        val user = dao.getUserByEmail(cleanEmail)
            ?: return@withContext Result.failure(IllegalArgumentException("No account found for $cleanEmail."))
        val candidateHash = hashPassword(password, user.salt)
        if (candidateHash != user.passwordHash) {
            return@withContext Result.failure(IllegalArgumentException("Incorrect password. Please try again."))
        }
        seedDefaultContactsIfMissing(user.userId)
        prefs.edit().putLong(KEY_ACTIVE_USER_ID, user.userId).apply()
        Result.success(user.toSession())
    }

    suspend fun register(
        name: String,
        email: String,
        password: String,
        vehicleModel: String,
        vehiclePlate: String
    ): Result<UserSession> = withContext(Dispatchers.IO) {
        val cleanEmail = email.trim().lowercase(Locale.US)
        if (dao.getUserByEmail(cleanEmail) != null) {
            return@withContext Result.failure(IllegalArgumentException("An account with this email already exists."))
        }
        val salt = generateSalt()
        val user = UserEntity(
            name = name.trim(),
            email = cleanEmail,
            passwordHash = hashPassword(password, salt),
            salt = salt,
            vehicleModel = vehicleModel.trim().ifEmpty { "Standard Passenger Vehicle" },
            vehiclePlate = vehiclePlate.trim().uppercase(Locale.US).ifEmpty { "N/A" },
            isDemo = false
        )
        val id = dao.insertUser(user)
        seedDefaultContactsIfMissing(id)
        prefs.edit().putLong(KEY_ACTIVE_USER_ID, id).apply()
        Result.success(user.copy(userId = id).toSession())
    }

    suspend fun updateProfile(
        userId: Long,
        name: String,
        vehicleModel: String,
        vehiclePlate: String
    ): Result<UserSession> = withContext(Dispatchers.IO) {
        val user = dao.getUserById(userId)
            ?: return@withContext Result.failure(IllegalStateException("User not found."))
        val updated = user.copy(
            name = name.trim().ifEmpty { user.name },
            vehicleModel = vehicleModel.trim().ifEmpty { user.vehicleModel },
            vehiclePlate = vehiclePlate.trim().uppercase(Locale.US).ifEmpty { user.vehiclePlate }
        )
        dao.updateUser(updated)
        Result.success(updated.toSession())
    }

    fun logout() {
        prefs.edit().remove(KEY_ACTIVE_USER_ID).apply()
    }

    suspend fun saveContact(
        userId: Long,
        slotNumber: Int,
        name: String,
        phone: String,
        relationship: String
    ) = withContext(Dispatchers.IO) {
        val existing = dao.getContacts(userId).firstOrNull { it.slotNumber == slotNumber }
        dao.upsertContact(
            EmergencyContactEntity(
                contactId = existing?.contactId ?: 0L,
                userId = userId,
                slotNumber = slotNumber,
                contactName = name.trim(),
                phoneNumber = phone.trim(),
                relationship = relationship.trim()
            )
        )
    }

    suspend fun recordConfirmedAccidentAndDispatchAlerts(
        userId: Long,
        detection: DetectionOutcome,
        prediction: PredictionResult,
        isOnline: Boolean
    ): AccidentEntity = withContext(Dispatchers.IO) {
        val timestamp = detection.detectedAtMs
        val datePart = SimpleDateFormat("yyyyMMdd", Locale.US).format(Date(timestamp))
        val suffix = UUID.randomUUID().toString().substring(0, 4).uppercase(Locale.US)
        val accidentId = "RSA-$datePart-$suffix"
        val formattedTime = SimpleDateFormat("dd MMM yyyy, hh:mm:ss a", Locale.US).format(Date(timestamp))
        val r = detection.reading

        val locationLabel = "12.9716° N, 77.5946° E (Simulated GPS)"
        val syncStatus = if (isOnline && getApiBaseUrl().isBlank()) "SYNCED_LOCAL" else "PENDING"

        val contacts = dao.getContacts(userId).sortedBy { it.slotNumber }
        val alertSummary = if (isOnline) "SIMULATED_SENT" else "SIMULATED_QUEUED"

        val accident = AccidentEntity(
            accidentId = accidentId,
            timestamp = timestamp,
            accelerationX = r.accelX,
            accelerationY = r.accelY,
            accelerationZ = r.accelZ,
            vibration = r.vibration,
            impactIntensity = r.impactIntensity,
            jerkRate = r.jerkRate,
            speedKmh = r.speedKmh,
            severity = prediction.severity.label,
            confidence = prediction.confidence,
            probMinor = prediction.probMinor,
            probModerate = prediction.probModerate,
            probSevere = prediction.probSevere,
            alertStatus = alertSummary,
            syncStatus = syncStatus,
            isSimulated = true,
            locationLabel = locationLabel,
            movementStatus = r.movementStatus,
            triggerReason = detection.triggerReason
        )
        dao.insertAccident(accident)

        // Dispatch Dual Emergency Alerts (separately tracked for Contact 1 and Contact 2)
        val slots = listOf(1, 2)
        for (slot in slots) {
            val contact = contacts.firstOrNull { it.slotNumber == slot }
                ?: EmergencyContactEntity(
                    contactId = 0L,
                    userId = userId,
                    slotNumber = slot,
                    contactName = "Emergency Contact $slot",
                    phoneNumber = "Not Configured",
                    relationship = "Unspecified"
                )
            val msg = buildEmergencyMessage(accidentId, prediction, formattedTime, locationLabel, r.impactIntensity)
            val status = when {
                contact.phoneNumber == "Not Configured" -> "NOT_CONFIGURED"
                isOnline -> "SIMULATED_SENT"
                else -> "SIMULATED_QUEUED"
            }
            dao.insertAlert(
                EmergencyAlertEntity(
                    accidentId = accidentId,
                    contactId = contact.contactId,
                    contactSlot = slot,
                    contactName = contact.contactName,
                    phoneNumber = contact.phoneNumber,
                    relationship = contact.relationship,
                    deliveryStatus = status,
                    isSimulated = true,
                    messageBody = msg,
                    sentTimestamp = System.currentTimeMillis()
                )
            )
        }

        // Enqueue in SQLite SyncQueue (unique constraint prevents duplicate sync records)
        dao.enqueueSyncIgnoreDuplicate(
            SyncQueueEntity(
                accidentId = accidentId,
                syncStatus = syncStatus,
                attempts = if (syncStatus == "SYNCED_LOCAL") 1 else 0,
                lastAttemptAt = if (syncStatus == "SYNCED_LOCAL") System.currentTimeMillis() else null,
                errorMessage = if (syncStatus == "PENDING") {
                    if (!isOnline) "Saved offline — waiting for internet" else "Awaiting remote API sync"
                } else null
            )
        )

        // If online and a real FastAPI backend URL is configured, push right away
        if (isOnline && getApiBaseUrl().isNotBlank()) {
            syncSingleRecordToApi(accident)
        }
        dao.getAccidentById(accidentId) ?: accident
    }

    suspend fun markAlertSmsDraftOpened(alertId: Long, accidentId: String) = withContext(Dispatchers.IO) {
        dao.updateAlertStatus(alertId, "SMS_DRAFT_OPENED", isSimulated = false)
        val alerts = dao.getAlertsForAccident(accidentId)
        val anyDraft = alerts.any { it.deliveryStatus == "SMS_DRAFT_OPENED" }
        val allSent = alerts.all { it.deliveryStatus in listOf("SIMULATED_SENT", "SMS_DRAFT_OPENED") }
        val summary = when {
            anyDraft -> "SMS_HANDOFF"
            allSent -> "SIMULATED_SENT"
            else -> "SIMULATED_QUEUED"
        }
        dao.updateAccidentAlertStatus(accidentId, summary)
    }

    suspend fun deleteAccident(accidentId: String) = withContext(Dispatchers.IO) {
        dao.deleteAccidentById(accidentId)
    }

    suspend fun clearAllAccidents() = withContext(Dispatchers.IO) {
        dao.clearAllAccidents()
    }

    suspend fun syncPendingQueue(isOnline: Boolean): SyncSummary = withContext(Dispatchers.IO) {
        if (!isOnline) {
            return@withContext SyncSummary(0, 0, "Network offline — records remain queued safely in SQLite.")
        }
        val pending = dao.getPendingSyncItems()
        if (pending.isEmpty()) {
            return@withContext SyncSummary(0, 0, "All accident records are already synchronized.")
        }

        val apiUrl = getApiBaseUrl()
        var syncedCount = 0
        var failedCount = 0
        var lastError: String? = null

        for (item in pending) {
            val accident = dao.getAccidentById(item.accidentId) ?: continue
            if (apiUrl.isBlank()) {
                // Local prototype sync mode (transparently labeled)
                val now = System.currentTimeMillis()
                dao.updateSyncItem(item.accidentId, "SYNCED_LOCAL", now, null)
                dao.updateAccidentSyncStatus(item.accidentId, "SYNCED_LOCAL")
                // Promote any offline queued simulated alerts
                val alerts = dao.getAlertsForAccident(item.accidentId)
                alerts.filter { it.deliveryStatus == "SIMULATED_QUEUED" }.forEach { alert ->
                    dao.updateAlertStatus(alert.alertId, "SIMULATED_SENT", isSimulated = true)
                }
                if (alerts.any { it.deliveryStatus == "SIMULATED_QUEUED" }) {
                    dao.updateAccidentAlertStatus(item.accidentId, "SIMULATED_SENT")
                }
                syncedCount++
            } else {
                val ok = syncSingleRecordToApi(accident)
                if (ok.first) syncedCount++ else {
                    failedCount++
                    lastError = ok.second
                }
            }
        }

        val msg = when {
            failedCount == 0 && apiUrl.isBlank() ->
                "Synced $syncedCount record(s) (Local Demo Sync — no external FastAPI URL set)."
            failedCount == 0 ->
                "Synced $syncedCount record(s) to $apiUrl."
            else ->
                "Synced $syncedCount, failed $failedCount. Error: ${lastError ?: "Connection failed"}"
        }
        SyncSummary(syncedCount, failedCount, msg)
    }

    private suspend fun syncSingleRecordToApi(accident: AccidentEntity): Pair<Boolean, String?> {
        val base = getApiBaseUrl().trimEnd('/')
        if (base.isEmpty()) return false to "No API URL configured"
        val now = System.currentTimeMillis()
        return runCatching {
            val payload = JSONObject().apply {
                put("accident_id", accident.accidentId)
                put("timestamp", accident.timestamp)
                put("acceleration_x", accident.accelerationX)
                put("acceleration_y", accident.accelerationY)
                put("acceleration_z", accident.accelerationZ)
                put("vibration", accident.vibration)
                put("impact_intensity", accident.impactIntensity)
                put("severity", accident.severity)
                put("confidence", accident.confidence)
                put("alert_status", accident.alertStatus)
                put("is_simulated", accident.isSimulated)
            }
            val request = Request.Builder()
                .url("$base/api/accidents")
                .post(payload.toString().toRequestBody("application/json".toMediaType()))
                .build()
            httpClient.newCall(request).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
            }
            dao.updateSyncItem(accident.accidentId, "SYNCED_API", now, null)
            dao.updateAccidentSyncStatus(accident.accidentId, "SYNCED_API")
            true to null
        }.getOrElse { err ->
            val message = err.message ?: "Unreachable backend"
            dao.updateSyncItem(accident.accidentId, "FAILED", now, message)
            dao.updateAccidentSyncStatus(accident.accidentId, "FAILED")
            false to message
        }
    }

    private fun buildEmergencyMessage(
        accidentId: String,
        prediction: PredictionResult,
        formattedTime: String,
        location: String,
        impactG: Double
    ): String = buildString {
        appendLine("ROADSAFE AI — EMERGENCY ALERT [SIMULATED DEMO]")
        appendLine("Severity: ${prediction.severity.label.uppercase(Locale.US)} (${String.format("%.1f%%", prediction.confidence * 100)} conf.)")
        appendLine("Impact: ${String.format("%.1fG", impactG)}")
        appendLine("Time: $formattedTime")
        appendLine("Location: $location")
        appendLine("Incident ID: $accidentId")
        append("Please check on the driver immediately.")
    }

    private fun generateSalt(): String {
        val bytes = ByteArray(16)
        SecureRandom().nextBytes(bytes)
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun hashPassword(password: String, salt: String): String {
        val digest = MessageDigest.getInstance("SHA-256")
        val bytes = digest.digest("$salt:$password".toByteArray(Charsets.UTF_8))
        return bytes.joinToString("") { "%02x".format(it) }
    }

    private fun UserEntity.toSession() = UserSession(
        userId = userId,
        name = name,
        email = email,
        vehicleModel = vehicleModel,
        vehiclePlate = vehiclePlate,
        isDemoAccount = isDemo
    )

    data class SyncSummary(
        val synced: Int,
        val failed: Int,
        val message: String
    )

    companion object {
        const val DEMO_EMAIL = "demo@roadsafe.ai"
        private const val KEY_ACTIVE_USER_ID = "active_user_id"
        private const val KEY_API_BASE_URL = "api_base_url"
        private const val KEY_COUNTDOWN_SECONDS = "countdown_seconds"
        private const val KEY_HAPTIC_ENABLED = "haptic_enabled"
        private const val KEY_AUTO_SYNC_ENABLED = "auto_sync_enabled"
        private const val KEY_SOUND_BANNER = "sound_banner"
    }
}
