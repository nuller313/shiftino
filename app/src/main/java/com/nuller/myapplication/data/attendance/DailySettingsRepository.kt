package com.nuller.shiftino.data.attendance

import kotlinx.coroutines.flow.Flow

class DailySettingsRepository(private val dailySettingsDao: DailySettingsDao) {
    
    suspend fun insert(dailySettings: DailySettings): Long {
        return dailySettingsDao.insert(dailySettings)
    }

    suspend fun update(dailySettings: DailySettings) {
        dailySettingsDao.update(dailySettings)
    }

    suspend fun delete(dailySettings: DailySettings) {
        dailySettingsDao.delete(dailySettings)
    }

    suspend fun getByDate(date: String): DailySettings? {
        return dailySettingsDao.getByDate(date)
    }

    fun getByDateFlow(date: String): Flow<DailySettings?> {
        return dailySettingsDao.getByDateFlow(date)
    }

    suspend fun getByDateRange(startDate: String, endDate: String): List<DailySettings> {
        return dailySettingsDao.getByDateRange(startDate, endDate)
    }

    fun getByDateRangeFlow(startDate: String, endDate: String): Flow<List<DailySettings>> {
        return dailySettingsDao.getByDateRangeFlow(startDate, endDate)
    }

    suspend fun deleteByDate(date: String) {
        dailySettingsDao.deleteByDate(date)
    }

    suspend fun deleteAll() {
        dailySettingsDao.deleteAll()
    }

    suspend fun saveOrUpdate(date: String, dailyWorkingHours: Int, isWorkingDay: Boolean) {
        val existing = getByDate(date)
        if (existing != null) {
            update(existing.copy(
                dailyWorkingHours = dailyWorkingHours,
                isWorkingDay = isWorkingDay
            ))
        } else {
            insert(DailySettings(
                date = date,
                dailyWorkingHours = dailyWorkingHours,
                isWorkingDay = isWorkingDay
            ))
        }
    }
}
