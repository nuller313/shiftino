package com.nuller.shiftino.data.attendance

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.Index

@Entity(
    tableName = "daily_settings",
    indices = [Index(value = ["date"], unique = true)]
)
data class DailySettings(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val date: String, // Format: yyyy-MM-dd (Gregorian)
    val dailyWorkingHours: Int = 7, // Default 7 hours
    val isWorkingDay: Boolean = true // Default is working day
)
