package com.example.lab7.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lab7.presentation.SyncViewModel
import com.example.lab7.data.models.SensorReading
import kotlin.math.sign

@Composable
fun StatsScreen(viewModel: SyncViewModel) {

    var selectedSensor by remember { mutableStateOf("temperature") }
    var selectedRange by remember { mutableStateOf("10m") }
    var data by remember { mutableStateOf(emptyList<SensorReading>()) }

    // Статистика
    var mean by remember { mutableStateOf(0f) }
    var median by remember { mutableStateOf(0f) }
    var trend by remember { mutableStateOf("—") }

    // Завантаження даних при зміні фільтрів
    LaunchedEffect(selectedSensor, selectedRange) {
        val now = System.currentTimeMillis()
        val rangeMs = when (selectedRange) {
            "10m" -> 10 * 60 * 1000L
            "1h" -> 60 * 60 * 1000L
            "24h" -> 24 * 60 * 60 * 1000L
            else -> 10 * 60 * 1000L
        }

        viewModel.getReadingsInRange(now - rangeMs, now) { list ->
            data = list
            calculateStats(list, selectedSensor) { avg, med, tr ->
                mean = avg
                median = med
                trend = tr
            }
        }
    }

    // UI
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        Text(
            text = "Статистика",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row {
            SensorButton("Температура", "temperature", selectedSensor) { selectedSensor = it }
            Spacer(modifier = Modifier.width(8.dp))
            SensorButton("Напруга", "voltage", selectedSensor) { selectedSensor = it }
            Spacer(modifier = Modifier.width(8.dp))
            SensorButton("Струм", "current", selectedSensor) { selectedSensor = it }
        }

        Spacer(modifier = Modifier.height(16.dp))

        Row {
            RangeButton("10 хв", "10m", selectedRange) { selectedRange = it }
            Spacer(modifier = Modifier.width(8.dp))
            RangeButton("1 год", "1h", selectedRange) { selectedRange = it }
            Spacer(modifier = Modifier.width(8.dp))
            RangeButton("24 год", "24h", selectedRange) { selectedRange = it }
        }

        Spacer(modifier = Modifier.height(20.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {

                Text("Кількість записів: ${data.size}")

                Spacer(modifier = Modifier.height(8.dp))

                Text("Середнє значення: $mean")

                Spacer(modifier = Modifier.height(8.dp))

                Text("Медіана: $median")

                Spacer(modifier = Modifier.height(8.dp))

                Text("Тренд: $trend")
            }
        }
    }
}