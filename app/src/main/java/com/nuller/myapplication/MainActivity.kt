package com.nuller.shiftino

import android.os.Bundle
import android.content.Intent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.button.MaterialButton
import com.nuller.shiftino.adapter.AttendanceAdapter
import com.nuller.shiftino.data.attendance.AppDatabase
import com.nuller.shiftino.data.attendance.AttendanceRepository
import com.nuller.shiftino.util.JalaliDateConverter
import com.nuller.shiftino.util.PersianFormatUtils
import com.nuller.shiftino.viewmodel.AttendanceViewModel
import com.nuller.shiftino.viewmodel.AttendanceViewModelFactory
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class MainActivity : AppCompatActivity() {
    
    private lateinit var viewModel: AttendanceViewModel
    private lateinit var adapter: AttendanceAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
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

    override fun onResume() {
        super.onResume()
        updateCurrentDateHeader()
    }

    private fun setupDatabase() {
        val database = AppDatabase.getDatabase(this)
        val settingsRepository = com.nuller.shiftino.data.attendance.SettingsRepository(database.settingsDao())
        val repository = AttendanceRepository(database.attendanceDao(), settingsRepository)
        val factory = AttendanceViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AttendanceViewModel::class.java]
    }

    private fun setupViewModel() {
        adapter = AttendanceAdapter()
        adapter.onDeleteClick = { id ->
            viewModel.deleteAttendance(id)
        }
        adapter.onEditClick = { id ->
            val intent = Intent(this, ManualAttendanceActivity::class.java)
            intent.putExtra("attendance_id", id)
            startActivity(intent)
        }
    }

    private fun setupUI() {
        val rvAttendance = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvAttendance)
        rvAttendance.layoutManager = LinearLayoutManager(this)
        rvAttendance.adapter = adapter
        updateCurrentDateHeader()

        val btnCheckIn = findViewById<MaterialButton>(R.id.btnCheckIn)
        val btnCheckOut = findViewById<MaterialButton>(R.id.btnCheckOut)
        val btnClearAll = findViewById<MaterialButton>(R.id.btnClearAll)
        val btnDailySummary = findViewById<MaterialButton>(R.id.btnDailySummary)
        val btnSettings = findViewById<MaterialButton>(R.id.btnSettings)
        val btnManualEntry = findViewById<MaterialButton>(R.id.btnManualEntry)

        btnCheckIn.setOnClickListener {
            viewModel.checkIn()
        }

        btnCheckOut.setOnClickListener {
            viewModel.checkOut()
        }

        btnClearAll.setOnClickListener {
            showClearAllDialog()
        }

        btnDailySummary.setOnClickListener {
            val intent = android.content.Intent(this, DailySummaryActivity::class.java)
            startActivity(intent)
        }

        btnSettings.setOnClickListener {
            val intent = android.content.Intent(this, SettingsActivity::class.java)
            startActivity(intent)
        }

        btnManualEntry.setOnClickListener {
            val intent = android.content.Intent(this, ManualAttendanceActivity::class.java)
            startActivity(intent)
        }
    }

    private fun updateCurrentDateHeader() {
        val currentDate = SimpleDateFormat("yyyy-MM-dd", Locale("en")).format(Date())
        val jalaliDate = JalaliDateConverter.gregorianToJalali(currentDate).toDisplayString()

        val weekDayName = PersianFormatUtils.dayNameFromGregorianDate(currentDate)

        findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvCurrentDate).text =
            "$weekDayName، ${PersianFormatUtils.toPersianDigits(jalaliDate)}"

        val jalaliMonth = JalaliDateConverter.gregorianToJalali(currentDate)
        val monthName = PersianFormatUtils.jalaliMonthName(jalaliMonth.month)
        findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvCurrentMonth).text =
            PersianFormatUtils.toPersianDigits(monthName)
    }

    private fun observeData() {
        viewModel.todayAttendance.observe(this) { attendanceList ->
            adapter.submitList(attendanceList)
        }

        viewModel.currentStatus.observe(this) { status ->
            findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvCurrentStatus).text = status
        }

        viewModel.lastCheckTime.observe(this) { time ->
            findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvLastCheckTime).text = time
        }

        viewModel.workingTime.observe(this) { time ->
            findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvWorkingTime).text = time
        }

        viewModel.totalDailyHours.observe(this) { time ->
            findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvTotalDailyHours).text = time
        }

        viewModel.isCheckInEnabled.observe(this) { enabled ->
            findViewById<MaterialButton>(R.id.btnCheckIn).isEnabled = enabled
            findViewById<MaterialButton>(R.id.btnCheckIn).alpha = if (enabled) 1.0f else 0.5f
        }

        viewModel.isCheckOutEnabled.observe(this) { enabled ->
            findViewById<MaterialButton>(R.id.btnCheckOut).isEnabled = enabled
            findViewById<MaterialButton>(R.id.btnCheckOut).alpha = if (enabled) 1.0f else 0.5f
        }
    }

    private fun showClearAllDialog() {
        com.google.android.material.dialog.MaterialAlertDialogBuilder(this)
            .setTitle("پاک کردن همه")
            .setMessage("آیا مطمئن هستید که می‌خواهید تمام سوابق را پاک کنید؟")
            .setPositiveButton("بله") { _, _ ->
                viewModel.deleteAllRecords()
            }
            .setNegativeButton("خیر", null)
            .show()
    }
}