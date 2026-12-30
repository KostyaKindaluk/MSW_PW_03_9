package com.example.pw_03_9.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.pw_03_9.data.entity.BiogasRecord
import kotlinx.coroutines.flow.Flow

@Dao
abstract class RecordDao {
    @Query("SELECT * FROM records")
    abstract fun getRecords(): Flow<List<BiogasRecord>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertRecord(record: BiogasRecord)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertRecords(records: List<BiogasRecord>)

    @Update
    abstract suspend fun updateRecord(record: BiogasRecord)

    @Delete
    abstract suspend fun deleteRecord(record: BiogasRecord)

    @Query("DELETE FROM records")
    abstract suspend fun deleteAllRecords()

    @Transaction
    open suspend fun replaceRecords(records: List<BiogasRecord>) {
        deleteAllRecords()
        insertRecords(records)
    }
}
