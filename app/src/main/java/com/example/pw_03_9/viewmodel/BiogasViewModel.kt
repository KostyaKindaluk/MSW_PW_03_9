package com.example.pw_03_9.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pw_03_9.data.BiogasSummary
import com.example.pw_03_9.data.SortType
import com.example.pw_03_9.data.checkRecord
import com.example.pw_03_9.data.entity.BiogasRecord
import com.example.pw_03_9.data.toNumber
import com.example.pw_03_9.repository.BiogasRepository
import com.example.pw_03_9.repository.DataSourceType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class BiogasViewModel(private val repository: BiogasRepository) : ViewModel() {
    private val _search = MutableStateFlow("")
    val search: StateFlow<String> = _search.asStateFlow()

    private val _onlyDeviations = MutableStateFlow(false)
    val onlyDeviations: StateFlow<Boolean> = _onlyDeviations.asStateFlow()

    private val _sortType = MutableStateFlow(SortType.TIME)
    val sortType: StateFlow<SortType> = _sortType.asStateFlow()

    private val _sortAscending = MutableStateFlow(false)
    val sortAscending: StateFlow<Boolean> = _sortAscending.asStateFlow()

    val records: StateFlow<List<BiogasRecord>> = combine(
        repository.records, _search, _onlyDeviations, _sortType, _sortAscending
    ) { records, search, onlyDeviations, sortType, ascending ->
        repository.filterAndSort(records, search, onlyDeviations, sortType, ascending)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val summary: StateFlow<BiogasSummary?> = repository.records
        .map { repository.getSummary(it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _source = MutableStateFlow<DataSourceType?>(null)
    val source: StateFlow<DataSourceType?> = _source.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _editingRecord = MutableStateFlow<BiogasRecord?>(null)
    val editingRecord: StateFlow<BiogasRecord?> = _editingRecord.asStateFlow()

    private val _message = MutableStateFlow<String?>(null)
    val message: StateFlow<String?> = _message.asStateFlow()

    init {
        loadRecords(false)
    }

    fun loadRecords(forceUpdate: Boolean) {
        if (_isLoading.value) return
        _isLoading.value = true
        _message.value = null
        viewModelScope.launch {
            val result = repository.loadRecords(forceUpdate)
            _source.value = result.source
            _message.value = result.error
            _isLoading.value = false
        }
    }

    fun onSearchChange(text: String) {
        _search.value = text
    }

    fun onOnlyDeviationsChange(value: Boolean) {
        _onlyDeviations.value = value
    }

    fun onSortTypeChange(type: SortType) {
        _sortType.value = type
    }

    fun onSortDirectionChange() {
        _sortAscending.value = !_sortAscending.value
    }

    fun startEdit(record: BiogasRecord) {
        _editingRecord.value = record
    }

    fun cancelEdit() {
        _editingRecord.value = null
    }

    fun saveRecord(
        name: String, temperature: String, ph: String, gasFlow: String, methane: String,
        onSaved: () -> Unit
    ) {
        if (_isLoading.value) return
        _message.value = checkRecord(name, temperature, ph, gasFlow, methane)
        if (_message.value != null) return

        val editing = _editingRecord.value
        val record = BiogasRecord(
            id = editing?.id ?: 0,
            reactorName = name.trim(),
            temperature = toNumber(temperature),
            ph = toNumber(ph),
            gasFlow = toNumber(gasFlow),
            methane = toNumber(methane),
            time = editing?.time ?: System.currentTimeMillis()
        )
        _isLoading.value = true
        viewModelScope.launch {
            val error = if (editing == null) {
                repository.addRecord(record)
            } else {
                repository.updateRecord(record)
            }
            _message.value = error
            _isLoading.value = false
            if (error == null) {
                _editingRecord.value = null
                onSaved()
            }
        }
    }

    fun deleteRecord(record: BiogasRecord) {
        if (_isLoading.value) return
        _isLoading.value = true
        _message.value = null
        viewModelScope.launch {
            val error = repository.deleteRecord(record)
            _message.value = error
            _isLoading.value = false
            if (error == null && _editingRecord.value?.id == record.id) {
                _editingRecord.value = null
            }
        }
    }
}
