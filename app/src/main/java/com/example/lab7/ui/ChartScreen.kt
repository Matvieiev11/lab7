package com.example.lab7.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lab7.presentation.SyncViewModel
import com.example.lab7.ui.components.ChartView
import com.example.lab7.data.models.SensorReading
import kotlinx.coroutines.delay

@Composable
fun ChartScreen(viewModel: SyncViewModel) {

    // State
    var selectedSensor by remember { mutableStateOf("temperature") }
    var selectedRange by remember { mutableStateOf("10m") }
    var chartData by remember { mutableStateOf(emptyList<SensorReading>()) }


    LaunchedEffect(selectedSensor, selectedRange) {
        while (true) {
            val now = System.currentTimeMillis()

            val rangeMs = when (selectedRange) {
                "10m" -> 10 * 60 * 1000L
                "1h" -> 60 * 60 * 1000L
                "24h" -> 24 * 60 * 60 * 1000L
                else -> 10 * 60 * 1000L
            }

            viewModel.getReadingsInRange(
                from = now - rangeMs,
                to = now
            ) { data ->
                chartData = data
            }

            delay(2000)
        }
    }

    // UI
    Column(modifier = Modifier
        .fillMaxSize()
        .padding(16.dp)
    ) {

        Text(
            "Графік сенсорів",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Sensor selector (T/U/I)
        Row {
            SensorButton("Температура", "temperature", selectedSensor) {
                selectedSensor = it
            }
            Spacer(modifier = Modifier.width(8.dp))
            SensorButton("Напруга", "voltage", selectedSensor) {
                selectedSensor = it
            }
            Spacer(modifier = Modifier.width(8.dp))
            SensorButton("Струм", "current", selectedSensor) {
                selectedSensor = it
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Time range selector
        Row {
            RangeButton("10 хв", "10m", selectedRange) { selectedRange = it }
            Spacer(modifier = Modifier.width(8.dp))
            RangeButton("1 год", "1h", selectedRange) { selectedRange = it }
            Spacer(modifier = Modifier.width(8.dp))
            RangeButton("24 год", "24h", selectedRange) { selectedRange = it }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Chart
        ChartView(
            readings = chartData,
            sensorType = selectedSensor,
            modifier = Modifier.fillMaxWidth().weight(1f)
        )
    }
}

@Composable
fun SensorButton(text: String, key: String, selected: String, onSelected: (String) -> Unit) {
    Button(
        onClick = { onSelected(key) },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
        )
    ) {
        Text(text)
    }
}

@Composable
fun RangeButton(text: String, key: String, selected: String, onSelected: (String) -> Unit) {
    Button(
        onClick = { onSelected(key) },
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected == key) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary
        )
    ) {
        Text(text)
    }
}