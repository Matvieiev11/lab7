package com.example.lab7.domain.controller

import com.example.lab7.data.models.ControlRules
import com.example.lab7.data.models.DeviceState
import com.example.lab7.data.models.SensorReading

class DeviceController {

    private var currentState = DeviceState()

    fun getState(): DeviceState = currentState

    fun applyManualCommand(
        coolingOn: Boolean? = null,
        coolingMode: Int? = null,
        chargerMode: Int? = null
    ) {
        currentState = currentState.copy(
            coolingOn = coolingOn ?: currentState.coolingOn,
            coolingMode = coolingMode ?: currentState.coolingMode,
            chargerMode = chargerMode ?: currentState.chargerMode,
            updatedAt = System.currentTimeMillis()
        )
    }

    fun applyAutoRules(reading: SensorReading, rules: ControlRules) {
        // Якщо ручний режим увімкнено — НЕ застосовувати автоматику
        if (currentState.manual) {
            return
        }

        var newState = currentState

        if (reading.temperature > rules.tempMax) {
            newState = newState.copy(
                coolingOn = true,
                coolingMode = 2
            )
        }

        if (reading.voltage < rules.voltageMin) {
            newState = newState.copy(
                chargerMode = 2
            )
        }

        if (reading.current > rules.currentMax) {
            newState = newState.copy(
                chargerMode = 2
            )
        }

        currentState = newState.copy(updatedAt = System.currentTimeMillis())
    }
}