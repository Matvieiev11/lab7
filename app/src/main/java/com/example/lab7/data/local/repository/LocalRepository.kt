package com.example.lab7.data.local.repository

import com.example.lab7.data.local.AppDatabase
import com.example.lab7.data.local.dao.DeviceStateDao
import com.example.lab7.data.models.*

class LocalRepository(
    private val db: AppDatabase
) {

    private val sensorDao = db.sensorReadingDao()
    private val stateDao = db.deviceStateDao()
    private val rulesDao = db.controlRulesDao()

    fun getDeviceStateFlow() = stateDao.getDeviceStateFlow()

    fun lastReadingFlow() = sensorDao.getLastReadingFlow()

    // SENSOR READINGS
    suspend fun saveDeviceState(state: DeviceState) {
        stateDao.insertState(state)
    }
    suspend fun addSensorReading(reading: SensorReading) {
        sensorDao.insertReading(reading)
    }

    suspend fun getReadingsInRange(from: Long, to: Long): List<SensorReading> {
        return sensorDao.getReadingsInRange(from, to)
    }

    suspend fun getLastReading(): SensorReading? {
        return sensorDao.getLastReading()
    }

    // DEVICE STATE

    suspend fun getDeviceState(): DeviceState {
        return stateDao.getState() ?: DeviceState().also {
            stateDao.insertOrUpdate(it)
        }
    }

    suspend fun updateDeviceState(state: DeviceState) {
        stateDao.insertOrUpdate(state)
    }

    // CONTROL RULES

    suspend fun getRules(): ControlRules {
        return rulesDao.getRules() ?: ControlRules().also {
            rulesDao.insertOrUpdate(it)
        }
    }
    suspend fun updateRules(rules: ControlRules) {
        rulesDao.insertOrUpdate(rules)
    }

    suspend fun getUnsyncedReadings() = db.sensorReadingDao().getUnsynced()

    suspend fun markReadingsSynced(list: List<SensorReading>) {
        val ids = list.map { it.id }
        db.sensorReadingDao().markAsSynced(ids)
    }
}