package com.example.lab7.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.lab7.data.cloud.CloudStatus

@Composable
fun CloudStatusCard(status: CloudStatus, modifier: Modifier = Modifier) {

    val color = when (status) {
        CloudStatus.ONLINE -> Color(0xFF4CAF50)
        CloudStatus.SYNCING -> Color(0xFFFFC107)
        CloudStatus.OFFLINE -> Color(0xFFF44336)
    }

    Card(modifier = modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(color.copy(alpha = 0.15f))
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text("Статус хмари:")
            Text(
                text = status.name,
                color = color
            )
        }
    }
}