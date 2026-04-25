package com.nuller.shiftino.data.attendance

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "attendance")
data class Attendance(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String,
    val checkInTime: String,
    val checkOutTime: String? = null,
    val totalDuration: String? = null
)
