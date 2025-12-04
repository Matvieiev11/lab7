package com.example.lab7.ui

import com.example.lab7.data.models.SensorReading
import kotlin.math.sign

fun calculateStats(
    data: List<SensorReading>,
    sensor: String,
    onCalculated: (mean: Float, median: Float, trend: String) -> Unit
) {
    if (data.isEmpty()) {
        onCalculated(0f, 0f, "немає даних")
        return
    }

    val values = data.map {
        when (sensor) {
            "temperature" -> it.temperature
            "voltage" -> it.voltage
            "current" -> it.current
            else -> it.temperature
        }
    }.sorted()

    // Середнє
    val mean = values.sum() / values.size

    // Медіана
    val median = if (values.size % 2 == 0)
        (values[values.size / 2] + values[values.size / 2 - 1]) / 2f
    else
        values[values.size / 2]

    // Порівнюємо перші 10% та останні 10% даних
    val windowSize = maxOf((values.size * 0.1f).toInt(), 1)

    val startAvg = values.take(windowSize).average().toFloat()
    val endAvg = values.takeLast(windowSize).average().toFloat()

    val delta = endAvg - startAvg

    val trend = when {
        delta > 0.5f -> "зростає ↑"
        delta < -0.5f -> "спадає ↓"
        else -> "стабільно →"
    }

    onCalculated(mean, median, trend)
}
