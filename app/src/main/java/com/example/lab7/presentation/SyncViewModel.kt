package com.example.lab7.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab7.data.cloud.CloudConnectionManager
import com.example.lab7.data.cloud.CloudRepository
import com.example.lab7.data.local.repository.LocalRepository
import com.example.lab7.data.models.ControlRules
import com.example.lab7.data.models.DeviceState
import com.example.lab7.data.models.SensorReading
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.lab7.data.cloud.CloudStatus
import com.example.lab7.domain.simulator.BatterySimulator
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.asStateFlow


class SyncViewModel(
    private val local: LocalRepository,
    private val cloud: CloudRepository,
    private val connection: CloudConnectionManager
) : ViewModel() {
    private val simulator = BatterySimulator()
    // останній запис з Room
    private val _latestReading = MutableStateFlow<SensorReading?>(null)
    val latestReading = _latestReading.asStateFlow()

    // статус підключення
    val cloudStatus: StateFlow<CloudStatus>
        get() = connection.status

    init {
        viewModelScope.launch {
            local.lastReadingFlow().collect {
                _latestReading.value = it
            }
        }
    }

    fun startSimulator() {
        viewModelScope.launch {
            while (true) {

                val state = local.getDeviceState()

                val reading = simulator.generateReading(state)

                local.addSensorReading(reading)

                val rules = local.getRules()
                val updatedState = applyAutoRules(state, rules, reading)

                uploadReading(reading)

                local.updateDeviceState(updatedState)

                refreshPendingSync()
                delay(2000)
            }
        }
    }

    private fun applyAutoRules(
        state: DeviceState,
        rules: ControlRules,
        reading: SensorReading
    ): DeviceState {

        var coolingOn = state.coolingOn
        var coolingMode = state.coolingMode
        var chargerMode = state.chargerMode

        if (reading.temperature > rules.tempMax) {
            coolingOn = true
            coolingMode = 2
        }

        if (reading.voltage < rules.voltageMin) {
            chargerMode = 1
        }

        if (reading.current > rules.currentMax) {
            chargerMode = 1
        }

        return state.copy(
            coolingOn = coolingOn,
            coolingMode = coolingMode,
            chargerMode = chargerMode,
            updatedAt = System.currentTimeMillis()
        )
    }

    //      CLOUD - ROOM
    fun downloadAll() {
        viewModelScope.launch {
            try {
                connection.setSyncing()

                cloud.downloadMeasurementsIntoRoom(limit = 1000)
                cloud.downloadDeviceStateIntoRoom()
                cloud.downloadRulesIntoRoom()

                connection.setOnline()
            } catch (e: Exception) {
                e.printStackTrace()
                connection.setOffline()
            }
        }
        refreshPendingSync()
    }

    //       ROOM - CLOUD
    fun uploadReading(reading: SensorReading) {
        viewModelScope.launch {
            try {
                connection.setSyncing()

                cloud.uploadReading(reading)
                connection.setOnline()
            } catch (e: Exception) {
                e.printStackTrace()
                connection.setOffline()
            }
        }
        refreshPendingSync()
    }

    fun uploadDeviceState(state: DeviceState) {
        viewModelScope.launch {
            try {
                connection.setSyncing()

                cloud.uploadDeviceState(state)
                connection.setOnline()
            } catch (e: Exception) {
                e.printStackTrace()
                connection.setOffline()
            }
        }
        refreshPendingSync()
    }

    fun uploadRules(rules: ControlRules) {
        viewModelScope.launch {
            try {
                connection.setSyncing()

                cloud.uploadRules(rules)
                connection.setOnline()
            } catch (e: Exception) {
                e.printStackTrace()
                connection.setOffline()
            }
        }
        refreshPendingSync()
    }

    //   ДОДАТКОВІ КОРИСНІ МЕТОДИ

    fun loadLatestReading() {
        viewModelScope.launch {
            _latestReading.value = local.getLastReading()
        }
    }

    fun getRules(onLoaded: (ControlRules) -> Unit) {
        viewModelScope.launch {
            val rules = local.getRules()
            onLoaded(rules)
        }
    }

    fun getDeviceState(onLoaded: (DeviceState) -> Unit) {
        viewModelScope.launch {
            val state = local.getDeviceState()
            onLoaded(state)
        }
    }

    fun getReadingsInRange(from: Long, to: Long, onLoaded: (List<SensorReading>) -> Unit) {
        viewModelScope.launch {
            val data = local.getReadingsInRange(from, to)
            onLoaded(data)
        }
    }
    private val _pendingSync = MutableStateFlow(0)
    val pendingSync: StateFlow<Int> = _pendingSync

    fun refreshPendingSync() {
        viewModelScope.launch {
            val list = local.getUnsyncedReadings()
            _pendingSync.value = list.size
        }
    }

    fun setManualMode(enabled: Boolean) {
        viewModelScope.launch {
            val state = local.getDeviceState() ?: DeviceState()
            val newState = state.copy(
                manual = enabled,
                updatedAt = System.currentTimeMillis()
            )
            local.saveDeviceState(newState)
        }
    }

    fun setCooling(on: Boolean, mode: Int) {
        viewModelScope.launch {
            val state = local.getDeviceState() ?: DeviceState()
            val newState = state.copy(
                coolingOn = on,
                coolingMode = mode,
                updatedAt = System.currentTimeMillis()
            )
            local.saveDeviceState(newState)
        }
    }

    fun setChargerMode(mode: Int) {
        viewModelScope.launch {
            val state = local.getDeviceState() ?: DeviceState()
            val newState = state.copy(
                chargerMode = mode,
                updatedAt = System.currentTimeMillis()
            )
            local.saveDeviceState(newState)
        }
    }
}