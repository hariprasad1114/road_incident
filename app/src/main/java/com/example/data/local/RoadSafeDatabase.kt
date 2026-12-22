package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        UserEntity::class,
        EmergencyContactEntity::class,
        AccidentEntity::class,
        EmergencyAlertEntity::class,
        SyncQueueEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class RoadSafeDatabase : RoomDatabase() {
    abstract fun roadSafeDao(): RoadSafeDao

    companion object {
        @Volatile
        private var INSTANCE: RoadSafeDatabase? = null

        fun getInstance(context: Context): RoadSafeDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RoadSafeDatabase::class.java,
                    "roadsafe_ai_local.db"
                ).build().also { INSTANCE = it }
            }
    }
}
