package com.nuller.shiftino

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.os.Bundle
import android.widget.Button
import android.widget.ProgressBar
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.nuller.shiftino.data.attendance.AppDatabase
import com.nuller.shiftino.data.attendance.Attendance
import com.nuller.shiftino.data.attendance.AttendanceRepository
import com.nuller.shiftino.data.attendance.SettingsRepository
import com.nuller.shiftino.util.JalaliDate
import com.nuller.shiftino.util.JalaliDateConverter
import com.nuller.shiftino.util.PersianFormatUtils
import com.nuller.shiftino.viewmodel.AttendanceViewModel
import com.nuller.shiftino.viewmodel.AttendanceViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class ManualAttendanceActivity : AppCompatActivity() {
    
    private lateinit var viewModel: AttendanceViewModel
    private lateinit var etDate: TextInputEditText
    private lateinit var etCheckInTime: TextInputEditText
    private lateinit var etCheckOutTime: TextInputEditText
    private lateinit var btnSave: MaterialButton
    private lateinit var progressBar: ProgressBar
    private lateinit var tvFormattedDate: android.widget.TextView
    private var attendanceId: Long? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_manual_attendance)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupDatabase()
        setupViewModel()
        setupUI()
        checkForEditMode()
    }

    private fun setupDatabase() {
        val database = AppDatabase.getDatabase(this)
        val settingsRepository = SettingsRepository(database.settingsDao())
        val repository = AttendanceRepository(database.attendanceDao(), settingsRepository)
        val factory = AttendanceViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AttendanceViewModel::class.java]
    }

    private fun setupViewModel() {
        // ViewModel is already initialized in setupDatabase
    }

    private fun setupUI() {
        val btnBack = findViewById<MaterialButton>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        etDate = findViewById(R.id.etDate)
        etCheckInTime = findViewById(R.id.etCheckInTime)
        etCheckOutTime = findViewById(R.id.etCheckOutTime)
        btnSave = findViewById(R.id.btnSave)
        progressBar = findViewById(R.id.progressBar)
        tvFormattedDate = findViewById(R.id.tvFormattedDate)

        // Set default date to today's Jalali date
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale("en")).format(Date())
        val jalaliDate = JalaliDateConverter.gregorianToJalali(currentDate)
        val jalaliDateString = String.format("%04d-%02d-%02d", jalaliDate.year, jalaliDate.month, jalaliDate.day)
        etDate.setText(PersianFormatUtils.toPersianDigits(jalaliDateString))
        updateFormattedDateDisplay()

        // Date picker
        findViewById<Button>(R.id.btnSelectDate).setOnClickListener {
            showDatePicker()
        }

        // Time pickers
        findViewById<Button>(R.id.btnSelectCheckInTime).setOnClickListener {
            showTimePicker(etCheckInTime)
        }

        findViewById<Button>(R.id.btnSelectCheckOutTime).setOnClickListener {
            showTimePicker(etCheckOutTime)
        }

        btnSave.setOnClickListener {
            saveAttendance()
        }
    }

    private fun checkForEditMode() {
        attendanceId = intent.getLongExtra("attendance_id", -1).takeIf { it != -1L }

        if (attendanceId != null) {
            lifecycleScope.launch {
                val attendance = viewModel.getAttendanceById(attendanceId!!)
                if (attendance != null) {
                    // Convert Gregorian to Jalali for display
                    val jalali = JalaliDateConverter.gregorianToJalali(attendance.date)
                    val jalaliDate = String.format("%04d-%02d-%02d", jalali.year, jalali.month, jalali.day)
                    // Convert date to Persian digits
                    etDate.setText(PersianFormatUtils.toPersianDigits(jalaliDate))
                    // Convert time to Persian digits
                    etCheckInTime.setText(PersianFormatUtils.toPersianDigits(attendance.checkInTime))
                    attendance.checkOutTime?.let {
                        etCheckOutTime.setText(PersianFormatUtils.toPersianDigits(it))
                    }
                    updateFormattedDateDisplay()
                    btnSave.text = "بروزرسانی"
                }
            }
        }
    }

    private fun updateFormattedDateDisplay() {
        val dateText = etDate.text.toString()
        if (dateText.isNotBlank()) {
            // Convert Persian digits to English for processing
            val dateEn = dateText.map { char ->
                when (char) {
                    '۰' -> '0'
                    '۱' -> '1'
                    '۲' -> '2'
                    '۳' -> '3'
                    '۴' -> '4'
                    '۵' -> '5'
                    '۶' -> '6'
                    '۷' -> '7'
                    '۸' -> '8'
                    '۹' -> '9'
                    else -> char
                }
            }.joinToString("")

            // Convert Jalali to Gregorian
            val dateParts = dateEn.split("-")
            if (dateParts.size == 3) {
                try {
                    val jalaliYear = dateParts[0].toInt()
                    val jalaliMonth = dateParts[1].toInt()
                    val jalaliDay = dateParts[2].toInt()
                    val jalali = JalaliDate(jalaliYear, jalaliMonth, jalaliDay)
                    val gregorian = JalaliDateConverter.jalaliToGregorian(jalali)
                    val gregorianDate = String.format("%04d-%02d-%02d", gregorian.year, gregorian.month, gregorian.day)
                    // Display formatted date with day of week
                    tvFormattedDate.text = PersianFormatUtils.formatJalaliDateWithDayOfWeek(gregorianDate)
                } catch (e: Exception) {
                    tvFormattedDate.text = ""
                }
            }
        }
    }

    private fun showDatePicker() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_jalali_date_picker, null)
        val numberPickerYear = dialogView.findViewById<android.widget.NumberPicker>(R.id.numberPickerYear)
        val numberPickerMonth = dialogView.findViewById<android.widget.NumberPicker>(R.id.numberPickerMonth)
        val numberPickerDay = dialogView.findViewById<android.widget.NumberPicker>(R.id.numberPickerDay)
        val tvSelectedDate = dialogView.findViewById<android.widget.TextView>(R.id.tvSelectedDate)

        // Set up year picker (1400-1410)
        numberPickerYear.minValue = 1400
        numberPickerYear.maxValue = 1410
        // Set to today's date
        val today = SimpleDateFormat("yyyy-MM-dd", Locale("en")).format(Date())
        val todayJalali = JalaliDateConverter.gregorianToJalali(today)
        numberPickerYear.value = todayJalali.year

        // Set up month picker with Persian names
        val months = listOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")
        numberPickerMonth.minValue = 0
        numberPickerMonth.maxValue = 11
        numberPickerMonth.displayedValues = months.toTypedArray()
        numberPickerMonth.value = todayJalali.month - 1

        // Set up day picker
        numberPickerDay.minValue = 1
        numberPickerDay.maxValue = 31
        numberPickerDay.value = todayJalali.day

        // Function to update preview
        fun updatePreview() {
            val year = numberPickerYear.value
            val month = numberPickerMonth.value + 1
            val day = numberPickerDay.value
            val monthName = months[numberPickerMonth.value]
            tvSelectedDate.text = "${PersianFormatUtils.toPersianDigits(day)} $monthName ${PersianFormatUtils.toPersianDigits(year)}"
        }

        // Add listeners to update preview
        numberPickerYear.setOnValueChangedListener { _, _, _ -> updatePreview() }
        numberPickerMonth.setOnValueChangedListener { _, _, _ -> updatePreview() }
        numberPickerDay.setOnValueChangedListener { _, _, _ -> updatePreview() }

        updatePreview()

        val dialog = android.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("تایید") { _, _ ->
                val selectedYear = numberPickerYear.value
                val selectedMonth = numberPickerMonth.value + 1
                val selectedDay = numberPickerDay.value

                // Display Jalali date in Persian digits
                val selectedDate = String.format("%04d-%02d-%02d", selectedYear, selectedMonth, selectedDay)
                etDate.setText(PersianFormatUtils.toPersianDigits(selectedDate))
                updateFormattedDateDisplay()
            }
            .setNegativeButton("انصراف", null)
            .create()

        dialog.show()
    }

    private fun showTimePicker(textField: TextInputEditText) {
        val dialogView = layoutInflater.inflate(R.layout.dialog_time_picker, null)
        val numberPickerHour = dialogView.findViewById<android.widget.NumberPicker>(R.id.numberPickerHour)
        val numberPickerMinute = dialogView.findViewById<android.widget.NumberPicker>(R.id.numberPickerMinute)
        val tvSelectedTime = dialogView.findViewById<android.widget.TextView>(R.id.tvSelectedTime)

        // Set up hour picker (0-23) with Persian digits
        numberPickerHour.minValue = 0
        numberPickerHour.maxValue = 23
        val hours = (0..23).map { PersianFormatUtils.toPersianDigits(String.format("%02d", it)) }
        numberPickerHour.displayedValues = hours.toTypedArray()
        // Set to current hour
        val calendar = Calendar.getInstance()
        numberPickerHour.value = calendar.get(Calendar.HOUR_OF_DAY)

        // Set up minute picker (0-59) with Persian digits
        numberPickerMinute.minValue = 0
        numberPickerMinute.maxValue = 59
        val minutes = (0..59).map { PersianFormatUtils.toPersianDigits(String.format("%02d", it)) }
        numberPickerMinute.displayedValues = minutes.toTypedArray()
        // Set to current minute
        numberPickerMinute.value = calendar.get(Calendar.MINUTE)

        // Function to update preview
        fun updatePreview() {
            val hour = numberPickerHour.value
            val minute = numberPickerMinute.value
            tvSelectedTime.text = "${hours[hour]}:${minutes[minute]}"
        }

        // Add listeners to update preview
        numberPickerHour.setOnValueChangedListener { _, _, _ -> updatePreview() }
        numberPickerMinute.setOnValueChangedListener { _, _, _ -> updatePreview() }

        updatePreview()

        val dialog = android.app.AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("تایید") { _, _ ->
                val selectedHour = numberPickerHour.value
                val selectedMinute = numberPickerMinute.value
                val time = String.format("%02d:%02d:00", selectedHour, selectedMinute)
                // Display in Persian digits
                textField.setText(PersianFormatUtils.toPersianDigits(time))
            }
            .setNegativeButton("انصراف", null)
            .create()

        dialog.show()
    }

    private fun saveAttendance() {
        val date = etDate.text.toString()
        val checkInTime = etCheckInTime.text.toString()
        val checkOutTime = etCheckOutTime.text.toString().takeIf { it.isNotBlank() }

        if (date.isBlank() || checkInTime.isBlank()) {
            Toast.makeText(this, "لطفا تاریخ و زمان ورود را وارد کنید", Toast.LENGTH_SHORT).show()
            return
        }

        // Convert Persian digits to English digits for processing
        fun toEnglishDigits(str: String): String {
            val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
            var result = str
            for (i in persianDigits.indices) {
                result = result.replace(persianDigits[i], ('0' + i))
            }
            return result
        }

        val dateEn = toEnglishDigits(date)
        val checkInTimeEn = toEnglishDigits(checkInTime)
        val checkOutTimeEn = checkOutTime?.let { toEnglishDigits(it) }

        // Convert Jalali date to Gregorian for database
        val dateParts = dateEn.split("-")
        if (dateParts.size == 3) {
            val jalaliYear = dateParts[0].toInt()
            val jalaliMonth = dateParts[1].toInt()
            val jalaliDay = dateParts[2].toInt()
            val jalali = JalaliDate(jalaliYear, jalaliMonth, jalaliDay)
            val gregorian = JalaliDateConverter.jalaliToGregorian(jalali)
            val gregorianDate = String.format("%04d-%02d-%02d", gregorian.year, gregorian.month, gregorian.day)

            progressBar.visibility = android.view.View.VISIBLE

            if (attendanceId != null) {
                viewModel.updateAttendance(attendanceId!!, gregorianDate, checkInTimeEn, checkOutTimeEn)
            } else {
                viewModel.addManualAttendance(gregorianDate, checkInTimeEn, checkOutTimeEn)
            }

            progressBar.visibility = android.view.View.GONE
            Toast.makeText(this, "ذخیره شد", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "فرمت تاریخ نامعتبر است", Toast.LENGTH_SHORT).show()
        }
    }
}
