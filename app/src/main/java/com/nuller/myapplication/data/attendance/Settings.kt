package com.nuller.shiftino.data.attendance

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "settings")
data class Settings(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val dailyWorkingHours: Int = 7, // Default 7 hours
    val workDays: String = "1,2,3,4,5,6" // Default Saturday to Thursday (comma-separated day numbers)
)
