package com.example.lab7.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.lab7.data.local.dao.*
import com.example.lab7.data.models.*

@Database(
    entities = [
        SensorReading::class,
        DeviceState::class,
        ControlRules::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun sensorReadingDao(): SensorReadingDao
    abstract fun deviceStateDao(): DeviceStateDao
    abstract fun controlRulesDao(): ControlRulesDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "lab7_db"
                ).build().also { INSTANCE = it }
            }
        }
    }
}