package com.example.lab7.data.cloud

import com.google.firebase.firestore.DocumentSnapshot
import com.example.lab7.data.models.*

fun SensorReading.toMap(): Map<String, Any> {
    return mapOf(
        "timestamp" to timestamp,
        "temperature" to temperature,
        "voltage" to voltage,
        "current" to current,
        "source" to source
    )
}

fun DocumentSnapshot.toSensorReading(): SensorReading? {
    val timestamp = getLong("timestamp") ?: return null
    val temperature = getDouble("temperature")?.toFloat() ?: return null
    val voltage = getDouble("voltage")?.toFloat() ?: return null
    val current = getDouble("current")?.toFloat() ?: return null
    val source = getString("source") ?: "remote"

    return SensorReading(
        id = 0,
        timestamp = timestamp,
        temperature = temperature,
        voltage = voltage,
        current = current,
        source = source
    )
}