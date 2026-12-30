package com.example.pw_03_9.data.source

import android.content.Context
import com.example.pw_03_9.data.entity.BiogasRecord
import com.google.gson.Gson
import java.io.IOException
import kotlinx.coroutines.delay

class BiogasRemoteDataSource(private val context: Context) {
    private val prefs = context.getSharedPreferences("server_data", Context.MODE_PRIVATE)
    private val gson = Gson()

    suspend fun getRecords(): List<BiogasRecord> {
        connect()
        return readServerRecords()
    }

    suspend fun addRecord(record: BiogasRecord): BiogasRecord {
        connect()
        val records = readServerRecords()
        val newId = (records.maxOfOrNull { it.id } ?: 0) + 1
        val savedRecord = record.copy(id = newId)
        writeServerRecords(records + savedRecord)
        return savedRecord
    }

    suspend fun updateRecord(record: BiogasRecord) {
        connect()
        writeServerRecords(readServerRecords().map { if (it.id == record.id) record else it })
    }

    suspend fun deleteRecord(record: BiogasRecord) {
        connect()
        writeServerRecords(readServerRecords().filter { it.id != record.id })
    }

    private suspend fun connect() {
        delay(1000)
        if (!isOnline(context)) {
            throw IOException("Немає з'єднання із сервером")
        }
    }

    private fun readServerRecords(): List<BiogasRecord> {
        val json = prefs.getString("records", null) ?: return getDefaultRecords()
        return gson.fromJson(json, Array<BiogasRecord>::class.java).toList()
    }

    private fun writeServerRecords(records: List<BiogasRecord>) {
        prefs.edit().putString("records", gson.toJson(records)).apply()
    }

    private fun getDefaultRecords(): List<BiogasRecord> {
        val now = System.currentTimeMillis()
        val hour = 3600000L
        return listOf(
            BiogasRecord(1, "Реактор 1", 37.2, 7.1, 120.0, 61.0, now - 4 * hour),
            BiogasRecord(2, "Реактор 2", 33.4, 6.9, 85.0, 54.0, now - 3 * hour),
            BiogasRecord(3, "Реактор 3", 38.5, 7.3, 140.0, 63.0, now - 2 * hour),
            BiogasRecord(4, "Реактор 1", 38.1, 6.5, 96.0, 57.0, now - hour)
        )
    }
}
