package com.example.pw_03_9.data.source

import android.content.Context
import com.example.pw_03_9.data.dao.RecordDao
import com.example.pw_03_9.data.entity.BiogasRecord
import kotlinx.coroutines.flow.Flow

class BiogasLocalDataSource(context: Context, private val recordDao: RecordDao) {
    private val prefs = context.getSharedPreferences("local_data", Context.MODE_PRIVATE)

    fun getRecords(): Flow<List<BiogasRecord>> {
        return recordDao.getRecords()
    }

    suspend fun replaceRecords(records: List<BiogasRecord>) {
        recordDao.replaceRecords(records)
        prefs.edit().putLong("last_sync", System.currentTimeMillis()).apply()
    }

    suspend fun insertRecord(record: BiogasRecord) {
        recordDao.insertRecord(record)
    }

    suspend fun updateRecord(record: BiogasRecord) {
        recordDao.updateRecord(record)
    }

    suspend fun deleteRecord(record: BiogasRecord) {
        recordDao.deleteRecord(record)
    }

    fun getLastSyncTime(): Long {
        return prefs.getLong("last_sync", 0L)
    }
}
