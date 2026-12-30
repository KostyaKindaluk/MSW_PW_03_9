package com.example.pw_03_9.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.pw_03_9.data.BiogasSummary

@Composable
fun SummaryPanel(summary: BiogasSummary?) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text("Загальні показники", fontWeight = FontWeight.Bold)
            if (summary == null) {
                Text("Даних немає")
            } else {
                InfoRow("Кількість записів:", "${summary.recordCount}")
                InfoRow("З відхиленням:", "${summary.deviationCount}")
                InfoRow("Середня температура:", String.format("%.1f °C", summary.avgTemperature))
                InfoRow("Середній pH:", String.format("%.2f", summary.avgPh))
                InfoRow("Середня потужність:", String.format("%.1f кВт", summary.avgPower))
            }
        }
    }
}
