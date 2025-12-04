package com.example.lab7.domain.simulator

import com.example.lab7.data.models.ControlRules
import com.example.lab7.data.models.SensorReading
import com.example.lab7.domain.controller.DeviceController
import kotlinx.coroutines.delay

class SensorGenerator(
    private val simulator: BatterySimulator,
    private val controller: DeviceController,
    private val rules: ControlRules,
    private val onNewReading: suspend (SensorReading) -> Unit
) {

    var isRunning = false

    suspend fun start(intervalMillis: Long = 2000L) {
        isRunning = true

        while (isRunning) {

            val currentState = controller.getState()
            val reading = simulator.generateReading(currentState)

            // Застосувати правила
            controller.applyAutoRules(reading, rules)

            // Передати новий вимір у Room
            onNewReading(reading)

            delay(intervalMillis)
        }
    }

    fun stop() {
        isRunning = false
    }
}