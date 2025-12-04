package com.example.lab7.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.lab7.data.cloud.CloudStatus
import com.example.lab7.data.models.DeviceState
import com.example.lab7.presentation.SyncViewModel
import com.example.lab7.ui.components.*

@Composable
fun HomeScreen(viewModel: SyncViewModel) {

    val pending by viewModel.pendingSync.collectAsState()
    val latestReading by viewModel.latestReading.collectAsState()
    val cloudStatus by viewModel.cloudStatus.collectAsState()

    var deviceState by remember { mutableStateOf<DeviceState?>(null) }

    // Завантажити DeviceState
    LaunchedEffect(Unit) {
        viewModel.refreshPendingSync()
        viewModel.getDeviceState { state ->
            deviceState = state
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {

        // Заголовок
        Text(
            text = "Моніторинг батареї",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 16.dp)
        )

        // Статус підключення до хмари
        CloudStatusCard(
            status = cloudStatus,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Поточні дані сенсорів
        LatestReadingCard(
            reading = latestReading,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Стан пристроїв
        DeviceStateCard(
            state = deviceState,
            modifier = Modifier.fillMaxWidth()
        )
    }

    Column(
        Modifier.fillMaxWidth()
    ) {
        Text(
            text = when (cloudStatus) {
                CloudStatus.ONLINE -> "Режим: Online"
                CloudStatus.SYNCING -> "Режим: Синхронізація…"
                CloudStatus.OFFLINE -> "Режим: Offline"
            },
            color = when (cloudStatus) {
                CloudStatus.ONLINE -> Color(0xFF4CAF50)
                CloudStatus.SYNCING -> Color(0xFFFFC107)
                CloudStatus.OFFLINE -> Color(0xFFF44336)
            }
        )

        Spacer(Modifier.height(4.dp))

        Text("Очікує синхронізації: $pending")
    }
}