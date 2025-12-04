package com.example.lab7.data.cloud

import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.tasks.await
import com.example.lab7.data.local.repository.LocalRepository
import com.example.lab7.data.models.SensorReading
import com.example.lab7.data.models.DeviceState
import com.example.lab7.data.models.ControlRules

class CloudRepository(
    private val local: LocalRepository,
    private val connection: CloudConnectionManager? = null,
    private val firestore: FirebaseFirestore = FirebaseFirestore.getInstance()
) {

    private val deviceId = "scooter_18"

    private val measurementsRef
        get() = firestore.collection("devices")
            .document(deviceId)
            .collection("measurements")

    private val stateRef
        get() = firestore.collection("devices")
            .document(deviceId)
            .collection("device_state")
            .document("state")

    private val rulesRef
        get() = firestore.collection("devices")
            .document(deviceId)
            .collection("rules")
            .document("default")

    // UPLOAD (Room - Firestore)

    suspend fun uploadReading(reading: SensorReading) {
        measurementsRef.add(reading.toMap()).await()
    }

    suspend fun uploadDeviceState(state: DeviceState) {
        stateRef.set(
            mapOf(
                "coolingOn" to state.coolingOn,
                "coolingMode" to state.coolingMode,
                "chargerMode" to state.chargerMode,
                "updatedAt" to state.updatedAt
            )
        ).await()
    }

    suspend fun uploadRules(rules: ControlRules) {
        rulesRef.set(
            mapOf(
                "tempMax" to rules.tempMax,
                "voltageMin" to rules.voltageMin,
                "currentMax" to rules.currentMax,
                "currentMaxDurationHours" to rules.currentMaxDurationHours
            )
        ).await()
    }

    // DOWNLOAD (Firestore - Room)

    suspend fun downloadMeasurementsIntoRoom(limit: Long = 500) {
        val snapshot = measurementsRef
            .orderBy("timestamp")
            .limit(limit)
            .get()
            .await()

        for (doc in snapshot.documents) {
            val reading = doc.toSensorReading() ?: continue
            local.addSensorReading(reading)
        }
    }

    suspend fun downloadDeviceStateIntoRoom() {
        val doc = stateRef.get().await()
        if (doc.exists()) {
            val state = DeviceState(
                coolingOn = doc.getBoolean("coolingOn") ?: false,
                coolingMode = (doc.getLong("coolingMode") ?: 1).toInt(),
                chargerMode = (doc.getLong("chargerMode") ?: 1).toInt(),
                updatedAt = doc.getLong("updatedAt") ?: 0L
            )
            local.updateDeviceState(state)
        }
    }

    suspend fun syncUnsyncedFromRoom() {
        val unsynced: List<SensorReading> = local.getUnsyncedReadings()
        if (unsynced.isEmpty()) return

        val batch = firestore.batch()

        unsynced.forEach { reading: SensorReading ->
            val docRef = measurementsRef.document()
            batch.set(docRef, reading.toMap())
        }
        batch.commit().await()
        local.markReadingsSynced(unsynced)
    }

    suspend fun downloadRulesIntoRoom() {
        val doc = rulesRef.get().await()
        if (doc.exists()) {
            val rules = ControlRules(
                tempMax = doc.getDouble("tempMax")?.toFloat() ?: 55f,
                voltageMin = doc.getDouble("voltageMin")?.toFloat() ?: 30f,
                currentMax = doc.getDouble("currentMax")?.toFloat() ?: 15f,
                currentMaxDurationHours = doc.getDouble("currentMaxDurationHours")?.toFloat() ?: 2f
            )
            local.updateRules(rules)
        }
    }
}