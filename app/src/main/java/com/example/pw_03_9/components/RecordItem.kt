package com.example.pw_03_9.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pw_03_9.data.entity.BiogasRecord
import com.example.pw_03_9.data.isDeviation
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RecordItem(
    record: BiogasRecord,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
    val timeText = dateFormat.format(Date(record.time))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(record.reactorName, fontWeight = FontWeight.Bold)
            Text(timeText)
            InfoRow("Температура:", "${record.temperature} °C")
            InfoRow("pH:", "${record.ph}")
            InfoRow("Вихід газу:", "${record.gasFlow} м³/год")
            InfoRow("Метан:", "${record.methane} %")
            InfoRow("Стан:", if (isDeviation(record)) "Відхилення" else "Норма")
            Row {
                TextButton(onClick = onEdit) { Text("Редагувати") }
                TextButton(onClick = onDelete) { Text("Видалити") }
            }
        }
    }
}
