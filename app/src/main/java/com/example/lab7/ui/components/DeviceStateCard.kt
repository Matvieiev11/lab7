package com.example.lab7.ui.components

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.*
import androidx.compose.ui.unit.dp
import com.example.lab7.data.models.DeviceState

@Composable
fun DeviceStateCard(state: DeviceState?, modifier: Modifier = Modifier) {

    Card(modifier = modifier) {
        Column(modifier = Modifier.padding(16.dp)) {

            Text("Стан пристроїв", style = MaterialTheme.typography.titleMedium)

            if (state == null) {
                Text("Завантаження…")
            } else {
                Spacer(modifier = Modifier.height(8.dp))
                Text("Охолодження: ${if (state.coolingOn) "Увімкнено" else "Вимкнено"}")
                Text("Режим охолодження: ${state.coolingMode}")
                Text("Режим зарядки: ${state.chargerMode}")
            }
        }
    }
}