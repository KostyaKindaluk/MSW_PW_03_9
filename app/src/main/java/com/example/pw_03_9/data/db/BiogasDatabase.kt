package com.example.pw_03_9.data.db

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.pw_03_9.data.dao.RecordDao
import com.example.pw_03_9.data.entity.BiogasRecord

@Database(
    entities = [BiogasRecord::class],
    version = 1,
    exportSchema = false
)
abstract class BiogasDatabase : RoomDatabase() {

    abstract fun recordDao(): RecordDao

    companion object {
        @Volatile
        private var INSTANCE: BiogasDatabase? = null

        fun getDatabase(context: Context): BiogasDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    BiogasDatabase::class.java,
                    "biogas_database"
                ).build()
                INSTANCE = instance
                instance
            }
        }
    }
}
