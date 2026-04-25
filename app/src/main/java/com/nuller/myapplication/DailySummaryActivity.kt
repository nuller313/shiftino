package com.nuller.shiftino

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.nuller.shiftino.adapter.DailySummaryAdapter
import com.nuller.shiftino.data.attendance.AppDatabase
import com.nuller.shiftino.data.attendance.AttendanceRepository
import com.nuller.shiftino.viewmodel.AttendanceViewModel
import com.nuller.shiftino.viewmodel.AttendanceViewModelFactory
import kotlinx.coroutines.launch

class DailySummaryActivity : AppCompatActivity() {
    
    private lateinit var viewModel: AttendanceViewModel
    private lateinit var dailySummaryAdapter: DailySummaryAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_daily_summary)
        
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
        val settingsRepository = com.nuller.shiftino.data.attendance.SettingsRepository(database.settingsDao())
        val repository = AttendanceRepository(database.attendanceDao(), settingsRepository)
        val factory = AttendanceViewModelFactory(repository)
        viewModel = ViewModelProvider(this, factory)[AttendanceViewModel::class.java]
    }

    private fun setupViewModel() {
        dailySummaryAdapter = DailySummaryAdapter()
        dailySummaryAdapter.onEditRecord = { id ->
            val intent = Intent(this, ManualAttendanceActivity::class.java)
            intent.putExtra("attendance_id", id)
            startActivity(intent)
        }
        dailySummaryAdapter.onDeleteRecord = { id ->
            viewModel.deleteAttendance(id)
        }
    }

    private fun setupUI() {
        val rvDailySummaries = findViewById<androidx.recyclerview.widget.RecyclerView>(R.id.rvDailySummaries)
        rvDailySummaries.layoutManager = LinearLayoutManager(this)
        rvDailySummaries.adapter = dailySummaryAdapter
        
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnBack).setOnClickListener {
            finish()
        }
        
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnPreviousMonth).setOnClickListener {
            viewModel.previousMonth()
        }
        
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnNextMonth).setOnClickListener {
            viewModel.nextMonth()
        }
        
        findViewById<com.google.android.material.button.MaterialButton>(R.id.btnCurrentMonth).setOnClickListener {
            viewModel.goToCurrentMonth()
        }
    }

    private fun observeData() {
        viewModel.dailySummaries.observe(this) { summaries ->
            dailySummaryAdapter.submitList(summaries)
        }

        viewModel.currentMonthYear.observe(this) { monthYear ->
            findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvCurrentMonthYear).text = monthYear
        }

        viewModel.monthlyTotalHours.observe(this) { totalHours ->
            findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvMonthlyTotalHours).text = totalHours
        }

        viewModel.monthlyOvertime.observe(this) { overtime ->
            findViewById<com.google.android.material.textview.MaterialTextView>(R.id.tvMonthlyOvertime).text = overtime
        }
    }
}
