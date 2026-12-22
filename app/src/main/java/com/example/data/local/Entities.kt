package com.example.data.local

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "users",
    indices = [Index(value = ["email"], unique = true)]
)
data class UserEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "user_id") val userId: Long = 0L,
    val name: String,
    val email: String,
    @ColumnInfo(name = "password_hash") val passwordHash: String,
    val salt: String,
    @ColumnInfo(name = "vehicle_model") val vehicleModel: String = "Connected Sedan (Demo)",
    @ColumnInfo(name = "vehicle_plate") val vehiclePlate: String = "RS-2026-AI",
    @ColumnInfo(name = "is_demo") val isDemo: Boolean = false,
    @ColumnInfo(name = "created_at") val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "emergency_contacts",
    foreignKeys = [
        ForeignKey(
            entity = UserEntity::class,
            parentColumns = ["user_id"],
            childColumns = ["user_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["user_id", "slot_number"], unique = true)]
)
data class EmergencyContactEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "contact_id") val contactId: Long = 0L,
    @ColumnInfo(name = "user_id") val userId: Long,
    @ColumnInfo(name = "slot_number") val slotNumber: Int,
    @ColumnInfo(name = "contact_name") val contactName: String,
    @ColumnInfo(name = "phone_number") val phoneNumber: String,
    val relationship: String
)

@Entity(tableName = "accidents")
data class AccidentEntity(
    @PrimaryKey
    @ColumnInfo(name = "accident_id") val accidentId: String,
    val timestamp: Long,
    @ColumnInfo(name = "acceleration_x") val accelerationX: Double,
    @ColumnInfo(name = "acceleration_y") val accelerationY: Double,
    @ColumnInfo(name = "acceleration_z") val accelerationZ: Double,
    val vibration: Double,
    @ColumnInfo(name = "impact_intensity") val impactIntensity: Double,
    @ColumnInfo(name = "jerk_rate") val jerkRate: Double,
    @ColumnInfo(name = "speed_kmh") val speedKmh: Double,
    val severity: String,
    val confidence: Double,
    @ColumnInfo(name = "prob_minor") val probMinor: Double,
    @ColumnInfo(name = "prob_moderate") val probModerate: Double,
    @ColumnInfo(name = "prob_severe") val probSevere: Double,
    @ColumnInfo(name = "alert_status") val alertStatus: String,
    @ColumnInfo(name = "sync_status") val syncStatus: String,
    @ColumnInfo(name = "is_simulated") val isSimulated: Boolean = true,
    @ColumnInfo(name = "location_label") val locationLabel: String,
    @ColumnInfo(name = "movement_status") val movementStatus: String,
    @ColumnInfo(name = "trigger_reason") val triggerReason: String
)

@Entity(
    tableName = "emergency_alerts",
    foreignKeys = [
        ForeignKey(
            entity = AccidentEntity::class,
            parentColumns = ["accident_id"],
            childColumns = ["accident_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accident_id"])]
)
data class EmergencyAlertEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "alert_id") val alertId: Long = 0L,
    @ColumnInfo(name = "accident_id") val accidentId: String,
    @ColumnInfo(name = "contact_id") val contactId: Long,
    @ColumnInfo(name = "contact_slot") val contactSlot: Int,
    @ColumnInfo(name = "contact_name") val contactName: String,
    @ColumnInfo(name = "phone_number") val phoneNumber: String,
    val relationship: String,
    @ColumnInfo(name = "delivery_status") val deliveryStatus: String,
    @ColumnInfo(name = "is_simulated") val isSimulated: Boolean = true,
    @ColumnInfo(name = "message_body") val messageBody: String,
    @ColumnInfo(name = "sent_timestamp") val sentTimestamp: Long
)

@Entity(
    tableName = "sync_queue",
    foreignKeys = [
        ForeignKey(
            entity = AccidentEntity::class,
            parentColumns = ["accident_id"],
            childColumns = ["accident_id"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["accident_id"], unique = true)]
)
data class SyncQueueEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "sync_id") val syncId: Long = 0L,
    @ColumnInfo(name = "accident_id") val accidentId: String,
    @ColumnInfo(name = "sync_status") val syncStatus: String, // PENDING, SYNCING, SYNCED, FAILED
    val attempts: Int = 0,
    @ColumnInfo(name = "last_attempt_at") val lastAttemptAt: Long? = null,
    @ColumnInfo(name = "error_message") val errorMessage: String? = null
)
