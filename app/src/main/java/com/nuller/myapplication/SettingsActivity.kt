package com.nuller.shiftino

import android.os.Bundle
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.GridLayoutManager
import com.google.android.material.button.MaterialButton
import com.nuller.shiftino.adapter.CalendarAdapter
import com.nuller.shiftino.bottomsheet.DaySettingsBottomSheet
import com.nuller.shiftino.data.attendance.AppDatabase
import com.nuller.shiftino.data.attendance.DailySettings
import com.nuller.shiftino.data.attendance.DailySettingsRepository
import com.nuller.shiftino.data.attendance.SettingsRepository
import com.nuller.shiftino.util.JalaliDate
import com.nuller.shiftino.util.JalaliDateConverter
import com.nuller.shiftino.util.PersianFormatUtils
import com.nuller.shiftino.viewmodel.SettingsViewModel
import com.nuller.shiftino.viewmodel.SettingsViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SettingsActivity : AppCompatActivity() {
    
    private lateinit var viewModel: SettingsViewModel
    private lateinit var btnSave: MaterialButton
    private lateinit var progressBar: ProgressBar

    // Calendar related
    private lateinit var dailySettingsRepository: DailySettingsRepository
    private lateinit var calendarAdapter: CalendarAdapter
    private lateinit var tvMonthYear: TextView
    private lateinit var btnPrevMonth: MaterialButton
    private lateinit var btnNextMonth: MaterialButton
    private var currentJalaliYear: Int = 0
    private var currentJalaliMonth: Int = 0
    private val persianMonthNames = arrayOf("فروردین", "اردیبهشت", "خرداد", "تیر", "مرداد", "شهریور", "مهر", "آبان", "آذر", "دی", "بهمن", "اسفند")

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupDatabase()
        setupViewModel()
        setupUI()
        observeData()
    }

    private fun setupDatabase() {
        val database = AppDatabase.getDatabase(this)
        val settingsRepository = SettingsRepository(database.settingsDao())
        dailySettingsRepository = DailySettingsRepository(database.dailySettingsDao())
        val factory = SettingsViewModelFactory(settingsRepository)
        viewModel = ViewModelProvider(this, factory)[SettingsViewModel::class.java]
    }

    private fun setupViewModel() {
        // ViewModel is already initialized in setupDatabase
    }

    private fun setupUI() {
        val btnBack = findViewById<MaterialButton>(R.id.btnBack)
        btnBack.setOnClickListener {
            finish()
        }

        btnSave = findViewById(R.id.btnSave)
        progressBar = findViewById(R.id.progressBar)

        // Calendar UI
        tvMonthYear = findViewById(R.id.tvMonthYear)
        btnPrevMonth = findViewById(R.id.btnPrevMonth)
        btnNextMonth = findViewById(R.id.btnNextMonth)
        val calendarRecyclerView = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.calendarRecyclerView)

        // Initialize calendar with current month
        val currentJalali = JalaliDateConverter.gregorianToJalali(
            SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())
        )
        currentJalaliYear = currentJalali.year
        currentJalaliMonth = currentJalali.month

        // Setup calendar adapter
        calendarAdapter = CalendarAdapter { dayNumber, dailySettings ->
            showDaySettingsBottomSheet(dayNumber, dailySettings)
        }
        calendarRecyclerView.layoutManager = GridLayoutManager(this, 7)
        calendarRecyclerView.adapter = calendarAdapter
        calendarAdapter.setYear(currentJalaliYear)

        // Set up month navigation
        btnPrevMonth.setOnClickListener {
            navigateMonth(-1)
        }
        btnNextMonth.setOnClickListener {
            navigateMonth(1)
        }

        btnSave.setOnClickListener {
            viewModel.saveSettings(emptyList())
        }

        // Load calendar data
        loadCalendarData()
    }

    private fun observeData() {
        lifecycleScope.launch {
            viewModel.uiState.collect { state ->
                progressBar.visibility = if (state.isLoading) {
                    android.view.View.VISIBLE
                } else {
                    android.view.View.GONE
                }

                if (state.isSaved) {
                    Toast.makeText(this@SettingsActivity, "تنظیمات ذخیره شد", Toast.LENGTH_SHORT).show()
                    viewModel.resetSaveState()
                }
            }
        }
    }

    private fun navigateMonth(direction: Int) {
        currentJalaliMonth += direction
        if (currentJalaliMonth > 12) {
            currentJalaliMonth = 1
            currentJalaliYear++
        } else if (currentJalaliMonth < 1) {
            currentJalaliMonth = 12
            currentJalaliYear--
        }
        calendarAdapter.setYear(currentJalaliYear)
        loadCalendarData()
    }

    private fun loadCalendarData() {
        // Update month/year display
        val monthName = persianMonthNames[currentJalaliMonth - 1]
        tvMonthYear.text = "${PersianFormatUtils.toPersianDigits(currentJalaliYear)} $monthName"

        // Update calendar adapter with current month
        calendarAdapter.setMonth(currentJalaliMonth)

        // Load daily settings for the current month
        lifecycleScope.launch {
            val daysInMonth = JalaliDateConverter.getDaysInJalaliMonth(currentJalaliYear, currentJalaliMonth)

            val dailySettingsList = mutableListOf<DailySettings?>()
            for (day in 1..daysInMonth) {
                val jalaliDate = JalaliDate(currentJalaliYear, currentJalaliMonth, day)
                val gregorianDate = JalaliDateConverter.jalaliToGregorian(jalaliDate)
                val dateString = String.format("%04d-%02d-%02d", gregorianDate.year, gregorianDate.month, gregorianDate.day)
                val settings = dailySettingsRepository.getByDate(dateString)
                dailySettingsList.add(settings)
            }

            calendarAdapter.setDailySettings(dailySettingsList)
        }
    }

    private fun showDaySettingsBottomSheet(dayNumber: Int, existingSettings: DailySettings?) {
        val jalaliDate = JalaliDate(currentJalaliYear, currentJalaliMonth, dayNumber)
        val gregorianDate = JalaliDateConverter.jalaliToGregorian(jalaliDate)
        val dateString = String.format("%04d-%02d-%02d", gregorianDate.year, gregorianDate.month, gregorianDate.day)
        val persianDateString = jalaliDate.toDisplayString("/")

        val bottomSheet = DaySettingsBottomSheet(
            dateString,
            persianDateString,
            existingSettings
        ) { hours, isWorkingDay ->
            lifecycleScope.launch {
                dailySettingsRepository.saveOrUpdate(dateString, hours, isWorkingDay)
                loadCalendarData()
                Toast.makeText(this@SettingsActivity, "تنظیمات روز ذخیره شد", Toast.LENGTH_SHORT).show()
            }
        }
        bottomSheet.show(supportFragmentManager, "DaySettingsBottomSheet")
    }

}
