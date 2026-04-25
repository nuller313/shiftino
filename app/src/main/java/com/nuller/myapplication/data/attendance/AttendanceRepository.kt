package com.nuller.shiftino.data.attendance

import kotlinx.coroutines.flow.Flow

data class DailySummary(
    val date: String,
    val totalDuration: String,
    val overtimeDuration: String = "",
    val records: List<Attendance>
)

class AttendanceRepository(
    private val attendanceDao: AttendanceDao,
    private val settingsRepository: SettingsRepository
) {
    
    suspend fun insert(attendance: Attendance): Long {
        return attendanceDao.insert(attendance)
    }

    suspend fun update(attendance: Attendance) {
        attendanceDao.update(attendance)
    }

    fun getAllAttendance(): Flow<List<Attendance>> {
        return attendanceDao.getAllAttendance()
    }

    suspend fun getAllAttendanceList(): List<Attendance> {
        return attendanceDao.getAllAttendanceList()
    }

    suspend fun getAttendanceByDate(date: String): Attendance? {
        return attendanceDao.getAttendanceByDate(date)
    }

    suspend fun getAttendanceByDateList(date: String): List<Attendance> {
        return attendanceDao.getAttendanceByDateList(date)
    }

    suspend fun getActiveAttendance(): Attendance? {
        return attendanceDao.getActiveAttendance()
    }

    suspend fun getDailySummaries(): List<DailySummary> {
        val dates = attendanceDao.getDistinctDates()
        val summaries = mutableListOf<DailySummary>()
        val settings = settingsRepository.ensureDefaultSettings()
        val workDays = settingsRepository.parseWorkDays(settings.workDays)
        val dailyWorkingHours = settings.dailyWorkingHours
        
        for (date in dates) {
            val records = attendanceDao.getAttendanceByDateList(date)
            var totalMinutes = 0L
            
            val timeFormat = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale("fa", "IR"))
            records.forEach { record ->
                if (record.checkOutTime != null) {
                    try {
                        val checkIn = timeFormat.parse(record.checkInTime)
                        val checkOut = timeFormat.parse(record.checkOutTime)
                        var diff = checkOut.time - checkIn.time
                        
                        // Check if check-out is on the next day (overnight shift)
                        if (checkOut.time < checkIn.time) {
                            diff += (24 * 60 * 60 * 1000) // Add 24 hours
                        }
                        
                        totalMinutes += diff / (1000 * 60)
                    } catch (e: Exception) {
                        // Skip invalid records
                    }
                }
            }
            
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60
            val totalDuration = String.format("%02d:%02d", hours, minutes)
            
            // Calculate overtime
            val isWorkDay = settingsRepository.isWorkDay(date, workDays)
            val overtimeMinutes = if (isWorkDay) {
                // On work days, overtime is hours beyond daily working hours
                val workingMinutes = dailyWorkingHours * 60
                maxOf(0L, totalMinutes - workingMinutes)
            } else {
                // On non-work days, all hours are overtime
                totalMinutes
            }
            
            val overtimeDuration = if (overtimeMinutes > 0) {
                val otHours = overtimeMinutes / 60
                val otMinutes = overtimeMinutes % 60
                String.format("%02d:%02d", otHours, otMinutes)
            } else {
                ""
            }
            
            summaries.add(DailySummary(date, totalDuration, overtimeDuration, records))
        }
        
        return summaries
    }

    suspend fun getDailySummariesByMonth(year: Int, month: Int): List<DailySummary> {
        val dates = attendanceDao.getDistinctDates()
        val summaries = mutableListOf<DailySummary>()
        val settings = settingsRepository.ensureDefaultSettings()
        val workDays = settingsRepository.parseWorkDays(settings.workDays)
        val dailyWorkingHours = settings.dailyWorkingHours
        
        val sdf = java.text.SimpleDateFormat("yyyy-MM-dd", java.util.Locale("en"))
        
        for (date in dates) {
            val parsedDate = sdf.parse(date)
            val calendar = java.util.Calendar.getInstance()
            calendar.time = parsedDate
            
            if (calendar.get(java.util.Calendar.YEAR) == year && 
                calendar.get(java.util.Calendar.MONTH) + 1 == month) {
                
                val records = attendanceDao.getAttendanceByDateList(date)
                var totalMinutes = 0L
                
                val timeFormat = java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale("fa", "IR"))
                
                records.forEach { record ->
                    if (record.checkOutTime != null) {
                        try {
                            val checkIn = timeFormat.parse(record.checkInTime)
                            val checkOut = timeFormat.parse(record.checkOutTime)
                            var diff = checkOut.time - checkIn.time
                            
                            // Check if check-out is on the next day (overnight shift)
                            // If check-out time is less than check-in time, it's overnight
                            if (checkOut.time < checkIn.time) {
                                diff += (24 * 60 * 60 * 1000) // Add 24 hours
                            }
                            
                            totalMinutes += diff / (1000 * 60)
                        } catch (e: Exception) {
                            // Skip invalid records
                        }
                    }
                }
                
                val hours = totalMinutes / 60
                val minutes = totalMinutes % 60
                val totalDuration = String.format("%02d:%02d", hours, minutes)
                
                // Calculate overtime
                val isWorkDay = settingsRepository.isWorkDay(date, workDays)
                val overtimeMinutes = if (isWorkDay) {
                    // On work days, overtime is hours beyond daily working hours
                    val workingMinutes = dailyWorkingHours * 60
                    maxOf(0L, totalMinutes - workingMinutes)
                } else {
                    // On non-work days, all hours are overtime
                    totalMinutes
                }
                
                val overtimeDuration = if (overtimeMinutes > 0) {
                    val otHours = overtimeMinutes / 60
                    val otMinutes = overtimeMinutes % 60
                    String.format("%02d:%02d", otHours, otMinutes)
                } else {
                    ""
                }
                
                summaries.add(DailySummary(date, totalDuration, overtimeDuration, records))
            }
        }
        
        return summaries
    }

    suspend fun deleteById(id: Long) {
        attendanceDao.deleteById(id)
    }

    suspend fun deleteAll() {
        attendanceDao.deleteAll()
    }
}
