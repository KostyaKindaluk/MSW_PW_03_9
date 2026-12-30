package com.example.pw_03_9.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.pw_03_9.components.ErrorMessage
import com.example.pw_03_9.components.FilterSortBar
import com.example.pw_03_9.components.InputField
import com.example.pw_03_9.components.RecordFields
import com.example.pw_03_9.components.RecordItem
import com.example.pw_03_9.components.ScreenTitle
import com.example.pw_03_9.components.SectionTitle
import com.example.pw_03_9.components.SourcePanel
import com.example.pw_03_9.components.SummaryPanel
import com.example.pw_03_9.data.entity.BiogasRecord
import com.example.pw_03_9.viewmodel.BiogasViewModel

@Composable
fun BiogasScreen(viewModel: BiogasViewModel, modifier: Modifier = Modifier) {
    val message by viewModel.message.collectAsState()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isLargeScreen = maxWidth > 600.dp

        if (isLargeScreen) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp)
            ) {
                ScreenTitle("Журнал біогазової установки")
                message?.let { ErrorMessage(it) }

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        InfoPanel(viewModel)
                    }
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(rememberScrollState())
                    ) {
                        RecordsPanel(viewModel)
                    }
                }
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp)
            ) {
                ScreenTitle("Журнал біогазової установки")
                message?.let { ErrorMessage(it) }
                InfoPanel(viewModel)
                Spacer(modifier = Modifier.height(16.dp))
                RecordsPanel(viewModel)
            }
        }
    }
}

@Composable
private fun InfoPanel(viewModel: BiogasViewModel) {
    val source by viewModel.source.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()
    val summary by viewModel.summary.collectAsState()
    val editingRecord by viewModel.editingRecord.collectAsState()

    SourcePanel(
        source = source,
        isLoading = isLoading,
        onLoad = { viewModel.loadRecords(false) },
        onUpdate = { viewModel.loadRecords(true) }
    )
    SummaryPanel(summary)
    RecordForm(editingRecord, isLoading, viewModel)
}

@Composable
private fun RecordForm(editing: BiogasRecord?, isLoading: Boolean, viewModel: BiogasViewModel) {
    var name by remember(editing) { mutableStateOf(editing?.reactorName ?: "") }
    var temperature by remember(editing) { mutableStateOf(editing?.temperature?.toString() ?: "") }
    var ph by remember(editing) { mutableStateOf(editing?.ph?.toString() ?: "") }
    var gasFlow by remember(editing) { mutableStateOf(editing?.gasFlow?.toString() ?: "") }
    var methane by remember(editing) { mutableStateOf(editing?.methane?.toString() ?: "") }

    SectionTitle(if (editing == null) "Новий запис" else "Редагування запису")
    InputField(value = name, onValueChange = { name = it }, label = "Назва реактора", isNumber = false)
    RecordFields(
        temperature, { temperature = it },
        ph, { ph = it },
        gasFlow, { gasFlow = it },
        methane, { methane = it }
    )

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Button(
            onClick = {
                viewModel.saveRecord(name, temperature, ph, gasFlow, methane) {
                    name = ""
                    temperature = ""
                    ph = ""
                    gasFlow = ""
                    methane = ""
                }
            },
            enabled = !isLoading,
            modifier = Modifier.weight(1f)
        ) {
            Text(if (editing == null) "Додати запис" else "Зберегти зміни")
        }
        if (editing != null) {
            OutlinedButton(
                onClick = { viewModel.cancelEdit() },
                modifier = Modifier.weight(1f)
            ) {
                Text("Скасувати")
            }
        }
    }
}

@Composable
private fun RecordsPanel(viewModel: BiogasViewModel) {
    val records by viewModel.records.collectAsState()
    val search by viewModel.search.collectAsState()
    val onlyDeviations by viewModel.onlyDeviations.collectAsState()
    val sortType by viewModel.sortType.collectAsState()
    val sortAscending by viewModel.sortAscending.collectAsState()

    SectionTitle("Записи")
    InputField(
        value = search,
        onValueChange = { viewModel.onSearchChange(it) },
        label = "Пошук за назвою реактора",
        isNumber = false
    )
    FilterSortBar(
        onlyDeviations = onlyDeviations,
        onOnlyDeviationsChange = { viewModel.onOnlyDeviationsChange(it) },
        sortType = sortType,
        onSortTypeChange = { viewModel.onSortTypeChange(it) },
        ascending = sortAscending,
        onDirectionChange = { viewModel.onSortDirectionChange() }
    )

    if (records.isEmpty()) {
        Text("Записів не знайдено", modifier = Modifier.padding(vertical = 8.dp))
    } else {
        for (record in records) {
            RecordItem(
                record = record,
                onEdit = { viewModel.startEdit(record) },
                onDelete = { viewModel.deleteRecord(record) }
            )
        }
    }
}
