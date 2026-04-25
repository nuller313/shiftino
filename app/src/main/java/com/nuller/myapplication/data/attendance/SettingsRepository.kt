package com.nuller.shiftino.data.attendance

import kotlinx.coroutines.flow.Flow

class SettingsRepository(private val settingsDao: SettingsDao) {
    
    suspend fun insert(settings: Settings): Long {
        return settingsDao.insert(settings)
    }

    suspend fun update(settings: Settings) {
        settingsDao.update(settings)
    }

    suspend fun getSettings(): Settings? {
        return settingsDao.getSettings()
    }

    fun getSettingsFlow(): Flow<Settings?> {
        return settingsDao.getSettingsFlow()
    }

    suspend fun ensureDefaultSettings(): Settings {
        val existingSettings = getSettings()
        return if (existingSettings != null) {
            existingSettings
        } else {
            val defaultSettings = Settings(dailyWorkingHours = 7, workDays = "1,2,3,4,5,6")
            insert(defaultSettings)
            defaultSettings
        }
    }

    fun parseWorkDays(workDaysString: String): List<Int> {
        return workDaysString.split(",").mapNotNull { it.trim().toIntOrNull() }
    }

    fun formatWorkDays(workDays: List<Int>): String {
        return workDays.joinToString(",")
    }

    fun isWorkDay(date: String, workDays: List<Int>): Boolean {
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale("en"))
        val parsedDate = sdf.parse(date)
        val calendar = java.util.Calendar.getInstance()
        calendar.time = parsedDate
        // Calendar.DAY_OF_WEEK: Sunday=1, Monday=2, ..., Saturday=7
        // Convert to UI system: Saturday=1, Sunday=2, ..., Friday=7
        val calendarDayOfWeek = calendar.get(java.util.Calendar.DAY_OF_WEEK)
        val dayOfWeek = if (calendarDayOfWeek == 7) 1 else calendarDayOfWeek + 1
        return dayOfWeek in workDays
    }
}
