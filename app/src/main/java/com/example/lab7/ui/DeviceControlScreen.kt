package com.example.lab7.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.lab7.data.models.ControlRules
import com.example.lab7.data.models.DeviceState
import com.example.lab7.presentation.SyncViewModel
import com.example.lab7.ui.components.EditableNumericField

@Composable
fun DeviceControlScreen(
    viewModel: SyncViewModel
) {
    var deviceState by remember { mutableStateOf<DeviceState?>(null) }
    var rules by remember { mutableStateOf<ControlRules?>(null) }

    LaunchedEffect(Unit) {
        viewModel.getDeviceState { deviceState = it }
        viewModel.getRules { rules = it }
    }

    if (deviceState == null || rules == null) {
        Text("Завантаження...")
        return
    }

    val state = deviceState!!
    val r = rules!!

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp)
    ) {

        Text("Керування пристроями", style = MaterialTheme.typography.headlineSmall)

        Spacer(modifier = Modifier.height(20.dp))

        // РУЧНИЙ/АВТО режим
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Ручний режим")
            Spacer(Modifier.width(16.dp))
            Switch(
                checked = state.manual,
                onCheckedChange = { newValue ->
                    val updated = state.copy(manual = newValue)
                    deviceState = updated

                    viewModel.setManualMode(newValue)
                }
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // ОХОЛОДЖЕННЯ
        Text("Охолодження", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(8.dp))

        Row {
            Button(
                enabled = state.manual,
                onClick = {
                    val newOn = !state.coolingOn
                    val updated = state.copy(coolingOn = newOn)
                    deviceState = updated

                    viewModel.setCooling(newOn, state.coolingMode)
                }
            ) {
                Text(if (state.coolingOn) "Вимкнути" else "Увімкнути")
            }
        }

        Spacer(Modifier.height(8.dp))

        Row {
            listOf(1, 2).forEach { mode ->
                Button(
                    enabled = state.manual,
                    onClick = {
                        val updated = state.copy(coolingMode = mode, coolingOn = true)
                        deviceState = updated

                        viewModel.setCooling(true, mode)
                    },
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("Режим $mode")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ЗАРЯДКА
        Text("Режим зарядки", style = MaterialTheme.typography.titleMedium)

        Spacer(Modifier.height(8.dp))

        Row {
            (1..3).forEach { mode ->
                Button(
                    enabled = state.manual,
                    onClick = {
                        val updated = state.copy(chargerMode = mode)
                        deviceState = updated

                        viewModel.setChargerMode(mode)
                    },
                    modifier = Modifier.padding(end = 8.dp)
                ) {
                    Text("Режим $mode")
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // ПРАВИЛА
        Text("Порогові значення", style = MaterialTheme.typography.headlineSmall)

        Spacer(Modifier.height(16.dp))

        EditableNumericField(
            label = "Макс температура",
            value = r.tempMax,
            onChanged = {
                val updated = r.copy(tempMax = it)
                rules = updated
                viewModel.uploadRules(updated)
            }
        )

        EditableNumericField(
            label = "Мін напруга",
            value = r.voltageMin,
            onChanged = {
                val updated = r.copy(voltageMin = it)
                rules = updated
                viewModel.uploadRules(updated)
            }
        )

        EditableNumericField(
            label = "Макс струм",
            value = r.currentMax,
            onChanged = {
                val updated = r.copy(currentMax = it)
                rules = updated
                viewModel.uploadRules(updated)
            }
        )

        EditableNumericField(
            label = "Тривалість при макс струмі (год)",
            value = r.currentMaxDurationHours,
            onChanged = {
                val updated = r.copy(currentMaxDurationHours = it)
                rules = updated
                viewModel.uploadRules(updated)
            }
        )
    }
}

