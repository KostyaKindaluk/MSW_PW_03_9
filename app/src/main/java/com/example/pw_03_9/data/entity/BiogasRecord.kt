package com.example.pw_03_9.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class BiogasRecord(
    @PrimaryKey val id: Int,
    val reactorName: String,
    val temperature: Double,
    val ph: Double,
    val gasFlow: Double,
    val methane: Double,
    val time: Long
)
