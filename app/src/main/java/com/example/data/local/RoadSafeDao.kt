package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface RoadSafeDao {

    // Users
    @Query("SELECT * FROM users WHERE LOWER(email) = LOWER(:email) LIMIT 1")
    suspend fun getUserByEmail(email: String): UserEntity?

    @Query("SELECT * FROM users WHERE user_id = :userId LIMIT 1")
    suspend fun getUserById(userId: Long): UserEntity?

    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertUser(user: UserEntity): Long

    @Update
    suspend fun updateUser(user: UserEntity)

    // Emergency Contacts
    @Query("SELECT * FROM emergency_contacts WHERE user_id = :userId ORDER BY slot_number ASC")
    fun observeContacts(userId: Long): Flow<List<EmergencyContactEntity>>

    @Query("SELECT * FROM emergency_contacts WHERE user_id = :userId ORDER BY slot_number ASC")
    suspend fun getContacts(userId: Long): List<EmergencyContactEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertContact(contact: EmergencyContactEntity): Long

    // Accidents
    @Query("SELECT * FROM accidents ORDER BY timestamp DESC")
    fun observeAllAccidents(): Flow<List<AccidentEntity>>

    @Query("SELECT * FROM accidents WHERE accident_id = :accidentId LIMIT 1")
    suspend fun getAccidentById(accidentId: String): AccidentEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAccident(accident: AccidentEntity)

    @Query("UPDATE accidents SET sync_status = :status WHERE accident_id = :accidentId")
    suspend fun updateAccidentSyncStatus(accidentId: String, status: String)

    @Query("UPDATE accidents SET alert_status = :status WHERE accident_id = :accidentId")
    suspend fun updateAccidentAlertStatus(accidentId: String, status: String)

    @Query("DELETE FROM accidents WHERE accident_id = :accidentId")
    suspend fun deleteAccidentById(accidentId: String)

    @Query("DELETE FROM accidents")
    suspend fun clearAllAccidents()

    // Emergency Alerts
    @Query("SELECT * FROM emergency_alerts ORDER BY sent_timestamp DESC")
    fun observeAllAlerts(): Flow<List<EmergencyAlertEntity>>

    @Query("SELECT * FROM emergency_alerts WHERE accident_id = :accidentId ORDER BY contact_slot ASC")
    fun observeAlertsForAccident(accidentId: String): Flow<List<EmergencyAlertEntity>>

    @Query("SELECT * FROM emergency_alerts WHERE accident_id = :accidentId ORDER BY contact_slot ASC")
    suspend fun getAlertsForAccident(accidentId: String): List<EmergencyAlertEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAlert(alert: EmergencyAlertEntity): Long

    @Query("UPDATE emergency_alerts SET delivery_status = :status, is_simulated = :isSimulated WHERE alert_id = :alertId")
    suspend fun updateAlertStatus(alertId: Long, status: String, isSimulated: Boolean)

    // Sync Queue (unique accident_id prevents duplicate sync records)
    @Query("SELECT * FROM sync_queue ORDER BY sync_id DESC")
    fun observeSyncQueue(): Flow<List<SyncQueueEntity>>

    @Query("SELECT * FROM sync_queue WHERE sync_status IN ('PENDING', 'FAILED') ORDER BY sync_id ASC")
    suspend fun getPendingSyncItems(): List<SyncQueueEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun enqueueSyncIgnoreDuplicate(item: SyncQueueEntity): Long

    @Query("UPDATE sync_queue SET sync_status = :status, attempts = attempts + 1, last_attempt_at = :timestamp, error_message = :error WHERE accident_id = :accidentId")
    suspend fun updateSyncItem(accidentId: String, status: String, timestamp: Long, error: String?)
}
