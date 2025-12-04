package com.example.lab7.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import com.example.lab7.data.models.SensorReading

@Composable
fun LatestReadingCard(reading: SensorReading?, modifier: Modifier = Modifier) {

    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("Останні дані", style = MaterialTheme.typography.titleMedium)

            if (reading == null) {
                Text("Немає даних")
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Температура: ${reading.temperature} °C")
                Text("Напруга: ${reading.voltage} V")
                Text("Струм: ${reading.current} A")
            }
        }
    }
}