package com.example.lab7.ui.components

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import com.example.lab7.data.models.SensorReading
import com.github.mikephil.charting.charts.LineChart
import com.github.mikephil.charting.data.Entry
import com.github.mikephil.charting.data.LineData
import com.github.mikephil.charting.data.LineDataSet

@Composable
fun ChartView(
    readings: List<SensorReading>,
    sensorType: String,
    modifier: Modifier = Modifier
) {

    AndroidView(
        modifier = modifier,
        factory = { context ->
            LineChart(context).apply {
                description.isEnabled = false
                setTouchEnabled(true)
                setPinchZoom(true)
            }
        },
        update = { chart ->

            val entries = readings.mapIndexed { index, reading ->
                val value = when (sensorType) {
                    "temperature" -> reading.temperature
                    "voltage" -> reading.voltage
                    "current" -> reading.current
                    else -> reading.temperature
                }

                Entry(index.toFloat(), value)
            }

            val dataSet = LineDataSet(entries, sensorType).apply {
                color = Color.BLUE
                valueTextColor = Color.BLACK
                mode = LineDataSet.Mode.CUBIC_BEZIER
                lineWidth = 2f
                setDrawCircles(false)
            }

            chart.data = LineData(dataSet)
            chart.invalidate()
        }
    )
}