package com.example.lab7.data.models

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.google.firebase.firestore.IgnoreExtraProperties

@Entity(tableName = "sensor_readings")
data class SensorReading(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val timestamp: Long,
    val temperature: Float,
    val voltage: Float,
    val current: Float,
    val source: String,
    val synced: Boolean = false
)
