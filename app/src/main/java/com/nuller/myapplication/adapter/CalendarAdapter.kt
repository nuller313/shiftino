package com.nuller.shiftino.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.nuller.shiftino.R
import com.nuller.shiftino.data.attendance.DailySettings
import com.nuller.shiftino.util.JalaliDate
import com.nuller.shiftino.util.JalaliDateConverter
import com.nuller.shiftino.util.PersianFormatUtils
import com.google.android.material.card.MaterialCardView

class CalendarAdapter(
    private val onDayClick: (Int, DailySettings?) -> Unit
) : RecyclerView.Adapter<CalendarAdapter.DayViewHolder>() {

    private var daysInMonth: Int = 31
    private var startDayOfWeek: Int = 0
    private var dailySettingsList: List<DailySettings?> = listOf()
    private var currentYear: Int = 0
    private var currentMonth: Int = 0

    fun setMonth(month: Int) {
        currentMonth = month
        daysInMonth = JalaliDateConverter.getDaysInJalaliMonth(currentYear, month)
        calculateStartDayOfWeek()
        notifyDataSetChanged()
    }

    fun setYear(year: Int) {
        currentYear = year
        calculateStartDayOfWeek()
        notifyDataSetChanged()
    }

    fun setDailySettings(settings: List<DailySettings?>) {
        dailySettingsList = settings
        notifyDataSetChanged()
    }

    private fun calculateStartDayOfWeek() {
        if (currentYear > 0 && currentMonth > 0) {
            val firstDay = JalaliDate(currentYear, currentMonth, 1)
            startDayOfWeek = firstDay.getDayOfWeek()
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_calendar_day, parent, false)
        return DayViewHolder(view)
    }

    override fun onBindViewHolder(holder: DayViewHolder, position: Int) {
        if (position < startDayOfWeek) {
            // Empty cell for alignment
            holder.bindEmpty()
        } else {
            val dayNumber = position - startDayOfWeek + 1
            val dailySettings = if (dayNumber - 1 < dailySettingsList.size) dailySettingsList[dayNumber - 1] else null
            holder.bind(dayNumber, dailySettings)
        }
    }

    override fun getItemCount(): Int = startDayOfWeek + daysInMonth

    inner class DayViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val cardView: MaterialCardView = itemView.findViewById(R.id.cardView)
        private val tvDayNumber: TextView = itemView.findViewById(R.id.tvDayNumber)
        private val indicatorWorkingDay: View = itemView.findViewById(R.id.indicatorWorkingDay)

        fun bind(dayNumber: Int, dailySettings: DailySettings?) {
            tvDayNumber.text = PersianFormatUtils.toPersianDigits(dayNumber)
            cardView.visibility = View.VISIBLE

            // Update indicator based on working day status
            if (dailySettings != null) {
                indicatorWorkingDay.visibility = if (dailySettings.isWorkingDay) View.VISIBLE else View.GONE
                // Highlight card if custom settings exist
                cardView.strokeColor = if (dailySettings.isWorkingDay) 0xFFFF6B00.toInt() else 0xFF404040.toInt()
            } else {
                val jalaliDate = JalaliDate(currentYear, currentMonth, dayNumber)
                val gregorianDate = JalaliDateConverter.jalaliToGregorian(jalaliDate)
                val dateString = String.format(
                    "%04d-%02d-%02d",
                    gregorianDate.year,
                    gregorianDate.month,
                    gregorianDate.day
                )
                val isWorkingDay = PersianFormatUtils.isDefaultWorkingDay(dateString)
                indicatorWorkingDay.visibility = if (isWorkingDay) View.VISIBLE else View.GONE
                cardView.strokeColor = 0xFF404040.toInt()
            }

            itemView.setOnClickListener {
                onDayClick(dayNumber, dailySettings)
            }
        }

        fun bindEmpty() {
            cardView.visibility = View.INVISIBLE
            itemView.setOnClickListener(null)
        }
    }
}
