package com.nuller.shiftino.bottomsheet

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.SeekBar
import android.widget.TextView
import com.google.android.material.bottomsheet.BottomSheetDialogFragment
import com.google.android.material.button.MaterialButton
import com.nuller.shiftino.R
import com.nuller.shiftino.data.attendance.DailySettings
import com.nuller.shiftino.util.PersianFormatUtils

class DaySettingsBottomSheet(
    private val date: String,
    private val persianDate: String,
    private val initialSettings: DailySettings?,
    private val onSave: (Int, Boolean) -> Unit
) : BottomSheetDialogFragment() {

    private lateinit var hoursSeekBar: SeekBar
    private lateinit var tvSelectedHour: TextView
    private lateinit var checkWorkingDay: CheckBox
    private lateinit var btnSave: MaterialButton
    private lateinit var btnCancel: MaterialButton
    private var selectedHours = 7

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.bottom_sheet_day_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        setupUI(view)
        loadInitialSettings()
    }

    private fun setupUI(view: View) {
        val tvDialogTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val tvDateDisplay = view.findViewById<TextView>(R.id.tvDateDisplay)
        val tvDayOfWeek = view.findViewById<TextView>(R.id.tvDayOfWeek)
        hoursSeekBar = view.findViewById<SeekBar>(R.id.hoursSeekBar)!!
        tvSelectedHour = view.findViewById<TextView>(R.id.tvSelectedHour)!!
        checkWorkingDay = view.findViewById<CheckBox>(R.id.checkWorkingDay)!!
        btnSave = view.findViewById<MaterialButton>(R.id.btnSave)!!
        btnCancel = view.findViewById<MaterialButton>(R.id.btnCancel)!!

        // Parse persianDate to convert to Persian digits
        val parts = persianDate.split("/")
        if (parts.size == 3) {
            val persianDateWithDigits = "${PersianFormatUtils.toPersianDigits(parts[0].toInt())}/${PersianFormatUtils.toPersianDigits(parts[1].toInt())}/${PersianFormatUtils.toPersianDigits(parts[2].toInt())}"
            tvDateDisplay.text = persianDateWithDigits
        } else {
            tvDateDisplay.text = persianDate
        }

        tvDayOfWeek.text = PersianFormatUtils.dayNameFromGregorianDate(date)

        hoursSeekBar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                if (fromUser) {
                    selectedHours = progress
                    tvSelectedHour.text = PersianFormatUtils.toPersianDigits(progress)
                }
            }

            override fun onStartTrackingTouch(seekBar: SeekBar?) {}

            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        btnCancel.setOnClickListener {
            dismiss()
        }

        btnSave.setOnClickListener {
            onSave(selectedHours, checkWorkingDay.isChecked)
            dismiss()
        }
    }

    private fun loadInitialSettings() {
        if (initialSettings != null) {
            selectedHours = initialSettings.dailyWorkingHours
            hoursSeekBar.progress = selectedHours
            tvSelectedHour.text = PersianFormatUtils.toPersianDigits(selectedHours)
            checkWorkingDay.isChecked = initialSettings.isWorkingDay
        } else {
            // Default values
            selectedHours = 7
            hoursSeekBar.progress = selectedHours
            tvSelectedHour.text = PersianFormatUtils.toPersianDigits(selectedHours)
            checkWorkingDay.isChecked = PersianFormatUtils.isDefaultWorkingDay(date)
        }
    }
}
