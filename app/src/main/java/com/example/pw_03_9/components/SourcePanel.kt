package com.example.pw_03_9.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pw_03_9.repository.DataSourceType

@Composable
fun SourcePanel(
    source: DataSourceType?,
    isLoading: Boolean,
    onLoad: () -> Unit,
    onUpdate: () -> Unit
) {
    Column {
        Text("Джерело даних: ${source?.title ?: "-"}")
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onLoad,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            ) {
                Text("Завантажити")
            }
            OutlinedButton(
                onClick = onUpdate,
                enabled = !isLoading,
                modifier = Modifier.weight(1f)
            ) {
                Text("З сервера")
            }
        }
        if (isLoading) {
            LinearProgressIndicator(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
            )
        }
    }
}
