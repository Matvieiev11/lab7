package com.example.lab7.domain.simulator

import com.example.lab7.data.models.SensorReading
import com.example.lab7.data.models.DeviceState
import kotlin.random.Random

class BatterySimulator {

    private var stateOfCharge = 70f

    // Попередні значення
    private var lastTemperature = 25f

    fun generateReading(deviceState: DeviceState): SensorReading {

        // Генерація струму залежно від режиму зарядки
        val current = when(deviceState.chargerMode) {
            1 -> Random.nextFloat() * 5f
            2 -> 5f + Random.nextFloat() * 5f
            3 -> 10f + Random.nextFloat() * 10f
            else -> 0f
        }

        // Зміна SoC
        stateOfCharge += (current / 20f)
        stateOfCharge = stateOfCharge.coerceIn(0f, 100f)

        // Напруга залежить від SoC
        var voltage = 24f + (stateOfCharge / 100f) * 24f
        voltage += Random.nextFloat() * 0.5f

        // Температура
        var temperature = lastTemperature

        // підігрівається коли великий струм
        temperature += current * 0.1f

        // охолодження з активним охолодженням
        if (deviceState.coolingOn) {
            temperature -= when(deviceState.coolingMode) {
                1 -> 0.4f
                2 -> 0.8f
                else -> 0.2f
            }
        }

        // невеликий шум
        temperature += Random.nextFloat() * 0.3f - 0.15f

        temperature = temperature.coerceIn(15f, 60f)
        lastTemperature = temperature

        return SensorReading(
            timestamp = System.currentTimeMillis(),
            temperature = temperature,
            voltage = voltage,
            current = current,
            source = "generator",
            synced = false
        )
    }
}