package com.nuller.shiftino.data.attendance

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import androidx.room.Delete
import kotlinx.coroutines.flow.Flow

@Dao
interface DailySettingsDao {
    @Insert
    suspend fun insert(dailySettings: DailySettings): Long

    @Update
    suspend fun update(dailySettings: DailySettings)

    @Delete
    suspend fun delete(dailySettings: DailySettings)

    @Query("SELECT * FROM daily_settings WHERE date = :date LIMIT 1")
    suspend fun getByDate(date: String): DailySettings?

    @Query("SELECT * FROM daily_settings WHERE date = :date LIMIT 1")
    fun getByDateFlow(date: String): Flow<DailySettings?>

    @Query("SELECT * FROM daily_settings WHERE date BETWEEN :startDate AND :endDate ORDER BY date")
    suspend fun getByDateRange(startDate: String, endDate: String): List<DailySettings>

    @Query("SELECT * FROM daily_settings WHERE date BETWEEN :startDate AND :endDate ORDER BY date")
    fun getByDateRangeFlow(startDate: String, endDate: String): Flow<List<DailySettings>>

    @Query("DELETE FROM daily_settings WHERE date = :date")
    suspend fun deleteByDate(date: String)

    @Query("DELETE FROM daily_settings")
    suspend fun deleteAll()
}
