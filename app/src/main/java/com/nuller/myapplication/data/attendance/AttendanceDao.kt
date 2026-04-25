package com.nuller.shiftino.data.attendance

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AttendanceDao {
    @Insert
    suspend fun insert(attendance: Attendance): Long

    @Update
    suspend fun update(attendance: Attendance)

    @Query("SELECT * FROM attendance ORDER BY date DESC, id DESC")
    fun getAllAttendance(): Flow<List<Attendance>>

    @Query("SELECT * FROM attendance ORDER BY date DESC, id DESC")
    suspend fun getAllAttendanceList(): List<Attendance>

    @Query("SELECT DISTINCT date FROM attendance ORDER BY date DESC")
    suspend fun getDistinctDates(): List<String>

    @Query("SELECT * FROM attendance WHERE date = :date ORDER BY id DESC")
    suspend fun getAttendanceByDateList(date: String): List<Attendance>

    @Query("SELECT * FROM attendance WHERE date = :date LIMIT 1")
    suspend fun getAttendanceByDate(date: String): Attendance?

    @Query("SELECT * FROM attendance WHERE checkOutTime IS NULL ORDER BY id DESC LIMIT 1")
    suspend fun getActiveAttendance(): Attendance?

    @Query("DELETE FROM attendance WHERE id = :id")
    suspend fun deleteById(id: Long)

    @Query("DELETE FROM attendance")
    suspend fun deleteAll()
}
