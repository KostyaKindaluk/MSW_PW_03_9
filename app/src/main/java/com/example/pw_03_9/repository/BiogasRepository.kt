package com.example.pw_03_9.repository

import com.example.pw_03_9.data.BiogasSummary
import com.example.pw_03_9.data.SortType
import com.example.pw_03_9.data.calculatePower
import com.example.pw_03_9.data.entity.BiogasRecord
import com.example.pw_03_9.data.isDeviation
import com.example.pw_03_9.data.source.BiogasLocalDataSource
import com.example.pw_03_9.data.source.BiogasRemoteDataSource
import java.io.IOException
import kotlinx.coroutines.flow.Flow

const val CACHE_TIME = 60000L

enum class DataSourceType(val title: String) {
    REMOTE("сервер"),
    CACHE("кеш (дані актуальні)"),
    LOCAL("локальна база")
}

data class LoadResult(
    val source: DataSourceType,
    val error: String?
)

class BiogasRepository(
    private val localDataSource: BiogasLocalDataSource,
    private val remoteDataSource: BiogasRemoteDataSource
) {
    val records: Flow<List<BiogasRecord>> = localDataSource.getRecords()

    suspend fun loadRecords(forceUpdate: Boolean): LoadResult {
        val cacheAge = System.currentTimeMillis() - localDataSource.getLastSyncTime()
        if (!forceUpdate && cacheAge < CACHE_TIME) {
            return LoadResult(DataSourceType.CACHE, null)
        }
        return try {
            val remoteRecords = remoteDataSource.getRecords()
            localDataSource.replaceRecords(remoteRecords)
            LoadResult(DataSourceType.REMOTE, null)
        } catch (e: IOException) {
            LoadResult(DataSourceType.LOCAL, "${e.message}. Показано збережені дані")
        } catch (e: Exception) {
            LoadResult(DataSourceType.LOCAL, "Помилка завантаження: ${e.message}")
        }
    }

    suspend fun addRecord(record: BiogasRecord): String? {
        return try {
            val savedRecord = remoteDataSource.addRecord(record)
            localDataSource.insertRecord(savedRecord)
            null
        } catch (e: Exception) {
            "Не вдалося додати запис: ${e.message}"
        }
    }

    suspend fun updateRecord(record: BiogasRecord): String? {
        return try {
            remoteDataSource.updateRecord(record)
            localDataSource.updateRecord(record)
            null
        } catch (e: Exception) {
            "Не вдалося оновити запис: ${e.message}"
        }
    }

    suspend fun deleteRecord(record: BiogasRecord): String? {
        return try {
            remoteDataSource.deleteRecord(record)
            localDataSource.deleteRecord(record)
            null
        } catch (e: Exception) {
            "Не вдалося видалити запис: ${e.message}"
        }
    }

    fun getSummary(records: List<BiogasRecord>): BiogasSummary? {
        if (records.isEmpty()) {
            return null
        }
        return BiogasSummary(
            recordCount = records.size,
            deviationCount = records.count { isDeviation(it) },
            avgTemperature = records.map { it.temperature }.average(),
            avgPh = records.map { it.ph }.average(),
            avgPower = records.map { calculatePower(it.gasFlow, it.methane) }.average()
        )
    }

    fun filterAndSort(
        records: List<BiogasRecord>,
        search: String,
        onlyDeviations: Boolean,
        sortType: SortType,
        ascending: Boolean
    ): List<BiogasRecord> {
        val filtered = records.filter {
            it.reactorName.contains(search.trim(), ignoreCase = true) &&
                (!onlyDeviations || isDeviation(it))
        }

        val sorted = when (sortType) {
            SortType.TIME -> filtered.sortedBy { it.time }
            SortType.TEMPERATURE -> filtered.sortedBy { it.temperature }
            SortType.GAS_FLOW -> filtered.sortedBy { it.gasFlow }
        }

        return if (ascending) sorted else sorted.reversed()
    }
}
