package com.nuller.shiftino.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nuller.shiftino.data.attendance.Attendance
import com.nuller.shiftino.data.attendance.AttendanceRepository
import com.nuller.shiftino.data.attendance.DailySummary
import com.nuller.shiftino.util.JalaliDateConverter
import com.nuller.shiftino.util.PersianFormatUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AttendanceViewModel(private val repository: AttendanceRepository) : ViewModel() {
    
    val allAttendance: kotlinx.coroutines.flow.Flow<List<Attendance>> = repository.getAllAttendance()
    
    private val _todayAttendance = MutableLiveData<List<Attendance>>()
    val todayAttendance: LiveData<List<Attendance>> = _todayAttendance
    
    private val _currentStatus = MutableLiveData<String>()
    val currentStatus: LiveData<String> = _currentStatus
    
    private val _lastCheckTime = MutableLiveData<String>()
    val lastCheckTime: LiveData<String> = _lastCheckTime
    
    private val _workingTime = MutableLiveData<String>()
    val workingTime: LiveData<String> = _workingTime
    
    private val _totalDailyHours = MutableLiveData<String>()
    val totalDailyHours: LiveData<String> = _totalDailyHours
    
    private val _dailySummaries = MutableLiveData<List<DailySummary>>()
    val dailySummaries: LiveData<List<DailySummary>> = _dailySummaries
    
    private val _currentMonthYear = MutableLiveData<String>()
    val currentMonthYear: LiveData<String> = _currentMonthYear
    
    private val _monthlyTotalHours = MutableLiveData<String>()
    val monthlyTotalHours: LiveData<String> = _monthlyTotalHours

    private val _monthlyOvertime = MutableLiveData<String>()
    val monthlyOvertime: LiveData<String> = _monthlyOvertime

    private val _isCheckInEnabled = MutableLiveData<Boolean>()
    val isCheckInEnabled: LiveData<Boolean> = _isCheckInEnabled
    
    private val _isCheckOutEnabled = MutableLiveData<Boolean>()
    val isCheckOutEnabled: LiveData<Boolean> = _isCheckOutEnabled
    
    private var currentCalendar = Calendar.getInstance()

    init {
        _totalDailyHours.value = "مجموع امروز: ۰ساعت و ۰دقیقه"
        _workingTime.value = "۰ساعت ۰دقیقه"
        checkCurrentStatus()
        startWorkingTimeUpdater()
        viewModelScope.launch {
            goToCurrentMonth()
            loadTodayAttendance()
        }
    }

    private suspend fun loadTodayAttendance() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale("en"))
        val currentDate = sdf.format(Date())
        
        val allAttendanceList = repository.getAllAttendanceList()
        val todayList = allAttendanceList.filter { it.date == currentDate }
        _todayAttendance.value = todayList
    }

    private suspend fun loadDailySummaries() {
        val jalaliMonth = JalaliDateConverter.gregorianToJalali(
            currentCalendar.get(Calendar.YEAR),
            currentCalendar.get(Calendar.MONTH) + 1,
            currentCalendar.get(Calendar.DAY_OF_MONTH)
        )
        _currentMonthYear.value =
            "${PersianFormatUtils.jalaliMonthName(jalaliMonth.month)} ${PersianFormatUtils.toPersianDigits(jalaliMonth.year)}"

        val summaries = repository.getDailySummariesByMonth(
            currentCalendar.get(Calendar.YEAR),
            currentCalendar.get(Calendar.MONTH) + 1
        )
        _dailySummaries.value = summaries
        calculateMonthlyTotalHours(summaries)
    }
    
    fun nextMonth() {
        viewModelScope.launch {
            currentCalendar.add(Calendar.MONTH, 1)
            loadDailySummaries()
        }
    }
    
    fun previousMonth() {
        viewModelScope.launch {
            currentCalendar.add(Calendar.MONTH, -1)
            loadDailySummaries()
        }
    }
    
    fun goToCurrentMonth() {
        viewModelScope.launch {
            currentCalendar = Calendar.getInstance()
            loadDailySummaries()
        }
    }
    
    private fun calculateMonthlyTotalHours(summaries: List<DailySummary>) {
        var totalMinutes = 0L
        var totalOvertimeMinutes = 0L

        summaries.forEach { summary ->
            val parts = summary.totalDuration.split(":")
            val hoursStr = if (parts.size >= 1) parts[0].trim() else "0"
            val minutesStr = if (parts.size >= 2) parts[1].trim() else "0"
            val hours = hoursStr.toLongOrNull() ?: 0
            val minutes = minutesStr.toLongOrNull() ?: 0
            totalMinutes += hours * 60 + minutes

            // Calculate overtime
            if (summary.overtimeDuration.isNotEmpty()) {
                val otParts = summary.overtimeDuration.split(":")
                val otHoursStr = if (otParts.size >= 1) otParts[0].trim() else "0"
                val otMinutesStr = if (otParts.size >= 2) otParts[1].trim() else "0"
                val otHours = otHoursStr.toLongOrNull() ?: 0
                val otMinutes = otMinutesStr.toLongOrNull() ?: 0
                totalOvertimeMinutes += otHours * 60 + otMinutes
            }
        }

        val hours = totalMinutes / 60
        val minutes = totalMinutes % 60
        _monthlyTotalHours.value =
            "مجموع ماه: ${PersianFormatUtils.toPersianDigits(hours)}ساعت و ${PersianFormatUtils.toPersianDigits(minutes)}دقیقه"

        val otHours = totalOvertimeMinutes / 60
        val otMinutes = totalOvertimeMinutes % 60
        _monthlyOvertime.value =
            "اضافه‌کاری ماه: ${PersianFormatUtils.toPersianDigits(otHours)}ساعت و ${PersianFormatUtils.toPersianDigits(otMinutes)}دقیقه"
    }

    private fun checkCurrentStatus() {
        viewModelScope.launch {
            val activeAttendance = repository.getActiveAttendance()
            if (activeAttendance != null) {
                _currentStatus.value = "در حال کار"
                _lastCheckTime.value = "ورود: ${PersianFormatUtils.toPersianDigits(activeAttendance.checkInTime)}"
                _isCheckInEnabled.value = false
                _isCheckOutEnabled.value = true
                updateWorkingTime(activeAttendance.checkInTime)
            } else {
                _currentStatus.value = "خارج از کار"
                _lastCheckTime.value = ""
                _workingTime.value = "۰ساعت ۰دقیقه"
                _isCheckInEnabled.value = true
                _isCheckOutEnabled.value = false
            }
            calculateTotalDailyHours()
        }
    }

    private fun startWorkingTimeUpdater() {
        viewModelScope.launch {
            while (true) {
                delay(1000) // Update every second
                val activeAttendance = repository.getActiveAttendance()
                if (activeAttendance != null) {
                    updateWorkingTime(activeAttendance.checkInTime)
                }
            }
        }
    }

    private fun updateWorkingTime(checkInTime: String) {
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("fa", "IR"))
        val currentTime = timeFormat.format(Date())
        
        try {
            val checkIn = timeFormat.parse(checkInTime)
            val current = timeFormat.parse(currentTime)
            var diff = current.time - checkIn.time
            
            // Check if current time is less than check-in time (overnight shift)
            if (current.time < checkIn.time) {
                diff += (24 * 60 * 60 * 1000) // Add 24 hours
            }
            
            val hours = diff / (1000 * 60 * 60)
            val minutes = (diff % (1000 * 60 * 60)) / (1000 * 60)
            val seconds = (diff % (1000 * 60)) / 1000
            
            _workingTime.value =
                "${PersianFormatUtils.toPersianDigits(hours)}ساعت ${PersianFormatUtils.toPersianDigits(minutes)}دقیقه ${PersianFormatUtils.toPersianDigits(seconds)}ثانیه"
        } catch (e: Exception) {
            _workingTime.value = "۰ساعت ۰دقیقه"
        }
    }

    private suspend fun calculateTotalDailyHours() {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale("en"))
        val currentDate = sdf.format(Date())
        
        val allAttendanceList = repository.getAllAttendanceList()
        val todayAttendance = allAttendanceList.filter { it.date == currentDate }
        
        var totalMinutes = 0L
        val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("fa", "IR"))
        
        todayAttendance.forEach { attendance ->
            if (attendance.checkOutTime != null) {
                try {
                    val checkIn = timeFormat.parse(attendance.checkInTime)
                    val checkOut = timeFormat.parse(attendance.checkOutTime)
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
        _totalDailyHours.value =
            "مجموع امروز: ${PersianFormatUtils.toPersianDigits(hours)}ساعت و ${PersianFormatUtils.toPersianDigits(minutes)}دقیقه"
    }

    fun checkIn() {
        viewModelScope.launch {
            val sdf = SimpleDateFormat("yyyy-MM-dd", Locale("en"))
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("fa", "IR"))
            val currentDate = sdf.format(Date())
            val currentTime = timeFormat.format(Date())
            
            val activeAttendance = repository.getActiveAttendance()
            if (activeAttendance == null) {
                val attendance = Attendance(
                    date = currentDate,
                    checkInTime = currentTime
                )
                repository.insert(attendance)
                _currentStatus.value = "در حال کار"
                _lastCheckTime.value = "ورود: ${PersianFormatUtils.toPersianDigits(currentTime)}"
                _isCheckInEnabled.value = false
                _isCheckOutEnabled.value = true
                updateWorkingTime(currentTime)
                calculateTotalDailyHours()
                goToCurrentMonth()
                loadTodayAttendance()
            }
        }
    }

    fun checkOut() {
        viewModelScope.launch {
            val activeAttendance = repository.getActiveAttendance()
            if (activeAttendance != null) {
                val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("fa", "IR"))
                val currentTime = timeFormat.format(Date())
                
                val checkIn = timeFormat.parse(activeAttendance.checkInTime)
                val checkOut = timeFormat.parse(currentTime)
                
                var diff = checkOut.time - checkIn.time
                
                // Check if check-out is on the next day (overnight shift)
                // If check-out time is less than check-in time, add 24 hours
                if (checkOut.time < checkIn.time) {
                    diff += (24 * 60 * 60 * 1000) // Add 24 hours
                }
                
                val hours = diff / (1000 * 60 * 60)
                val minutes = (diff % (1000 * 60 * 60)) / (1000 * 60)
                val duration =
                    "${PersianFormatUtils.toPersianDigits(hours)}ساعت و ${PersianFormatUtils.toPersianDigits(minutes)}دقیقه"
                
                val updatedAttendance = activeAttendance.copy(
                    checkOutTime = currentTime,
                    totalDuration = duration
                )
                repository.update(updatedAttendance)
                
                _currentStatus.value = "خارج از کار"
                _lastCheckTime.value = "خروج: ${PersianFormatUtils.toPersianDigits(currentTime)}"
                _workingTime.value = "۰ساعت ۰دقیقه"
                _isCheckInEnabled.value = true
                _isCheckOutEnabled.value = false
                calculateTotalDailyHours()
                goToCurrentMonth()
                loadTodayAttendance()
            }
        }
    }

    fun deleteAllRecords() {
        viewModelScope.launch {
            repository.deleteAll()
            checkCurrentStatus()
            goToCurrentMonth()
            loadTodayAttendance()
        }
    }

    fun deleteAttendance(id: Long) {
        viewModelScope.launch {
            repository.deleteById(id)
            checkCurrentStatus()
            calculateTotalDailyHours()
            goToCurrentMonth()
            loadTodayAttendance()
        }
    }

    fun addManualAttendance(date: String, checkInTime: String, checkOutTime: String?) {
        viewModelScope.launch {
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("fa", "IR"))
            
            val duration = if (checkOutTime != null) {
                try {
                    val checkIn = timeFormat.parse(checkInTime)
                    val checkOut = timeFormat.parse(checkOutTime)
                    var diff = checkOut.time - checkIn.time
                    
                    if (checkOut.time < checkIn.time) {
                        diff += (24 * 60 * 60 * 1000)
                    }
                    
                    val hours = diff / (1000 * 60 * 60)
                    val minutes = (diff % (1000 * 60 * 60)) / (1000 * 60)
                    "${PersianFormatUtils.toPersianDigits(hours)}ساعت و ${PersianFormatUtils.toPersianDigits(minutes)}دقیقه"
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
            
            val attendance = Attendance(
                date = date,
                checkInTime = checkInTime,
                checkOutTime = checkOutTime,
                totalDuration = duration
            )
            repository.insert(attendance)
            checkCurrentStatus()
            calculateTotalDailyHours()
            goToCurrentMonth()
            loadTodayAttendance()
        }
    }

    fun updateAttendance(id: Long, date: String, checkInTime: String, checkOutTime: String?) {
        viewModelScope.launch {
            val timeFormat = SimpleDateFormat("HH:mm:ss", Locale("fa", "IR"))
            
            val duration = if (checkOutTime != null) {
                try {
                    val checkIn = timeFormat.parse(checkInTime)
                    val checkOut = timeFormat.parse(checkOutTime)
                    var diff = checkOut.time - checkIn.time
                    
                    if (checkOut.time < checkIn.time) {
                        diff += (24 * 60 * 60 * 1000)
                    }
                    
                    val hours = diff / (1000 * 60 * 60)
                    val minutes = (diff % (1000 * 60 * 60)) / (1000 * 60)
                    "${PersianFormatUtils.toPersianDigits(hours)}ساعت و ${PersianFormatUtils.toPersianDigits(minutes)}دقیقه"
                } catch (e: Exception) {
                    null
                }
            } else {
                null
            }
            
            val attendance = Attendance(
                id = id,
                date = date,
                checkInTime = checkInTime,
                checkOutTime = checkOutTime,
                totalDuration = duration
            )
            repository.update(attendance)
            checkCurrentStatus()
            calculateTotalDailyHours()
            goToCurrentMonth()
            loadTodayAttendance()
        }
    }

    suspend fun getAttendanceById(id: Long): Attendance? {
        return repository.getAllAttendanceList().find { it.id == id }
    }
}
