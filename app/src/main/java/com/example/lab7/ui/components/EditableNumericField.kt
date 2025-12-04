package com.example.lab7.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun EditableNumericField(
    label: String,
    value: Float,
    onChanged: (Float) -> Unit
) {
    var text by remember { mutableStateOf(value.toString()) }

    Column(modifier = Modifier.padding(bottom = 12.dp)) {
        Text(label)
        OutlinedTextField(
            value = text,
            onValueChange = {
                text = it
                it.toFloatOrNull()?.let(onChanged)
            },
            modifier = Modifier
                .fillMaxWidth()
        )
    }
}