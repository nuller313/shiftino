package com.nuller.shiftino.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.nuller.shiftino.R
import com.nuller.shiftino.data.attendance.Attendance
import com.nuller.shiftino.data.attendance.DailySummary
import com.nuller.shiftino.util.PersianFormatUtils

class DailySummaryAdapter : RecyclerView.Adapter<DailySummaryAdapter.DailySummaryViewHolder>() {
    
    private var summaryList = listOf<DailySummary>()
    var onEditRecord: ((Long) -> Unit)? = null
    var onDeleteRecord: ((Long) -> Unit)? = null

    fun submitList(list: List<DailySummary>) {
        summaryList = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DailySummaryViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_daily_summary, parent, false)
        return DailySummaryViewHolder(view)
    }

    override fun onBindViewHolder(holder: DailySummaryViewHolder, position: Int) {
        holder.bind(summaryList[position], onEditRecord, onDeleteRecord)
    }

    override fun getItemCount(): Int = summaryList.size

    class DailySummaryViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvTotalHours: TextView = itemView.findViewById(R.id.tvTotalHours)
        private val tvOvertime: TextView = itemView.findViewById(R.id.tvOvertime)
        private val rvDayRecords: RecyclerView = itemView.findViewById(R.id.rvDayRecords)
        private var isExpanded = false

        fun bind(summary: DailySummary, onEditRecord: ((Long) -> Unit)?, onDeleteRecord: ((Long) -> Unit)?) {
            val jalaliDate = runCatching {
                PersianFormatUtils.formatJalaliDateWithDayOfWeek(summary.date)
            }.getOrDefault(summary.date)
            tvDate.text = jalaliDate
            tvTotalHours.text = PersianFormatUtils.toPersianDigits(summary.totalDuration)
            
            // Show overtime if available
            if (summary.overtimeDuration.isNotEmpty()) {
                tvOvertime.text = "اضافه‌کاری: ${PersianFormatUtils.toPersianDigits(summary.overtimeDuration)}"
                tvOvertime.visibility = View.VISIBLE
            } else {
                tvOvertime.visibility = View.GONE
            }
            
            itemView.setOnClickListener {
                isExpanded = !isExpanded
                rvDayRecords.visibility = if (isExpanded) View.VISIBLE else View.GONE
                
                if (isExpanded) {
                    rvDayRecords.layoutManager = LinearLayoutManager(itemView.context)
                    rvDayRecords.adapter = DayRecordsAdapter(summary.records, onEditRecord, onDeleteRecord)
                }
            }
        }
    }

    class DayRecordsAdapter(
        private val records: List<Attendance>,
        private val onEditRecord: ((Long) -> Unit)?,
        private val onDeleteRecord: ((Long) -> Unit)?
    ) : RecyclerView.Adapter<DayRecordsAdapter.DayRecordViewHolder>() {
        
        override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DayRecordViewHolder {
            val view = LayoutInflater.from(parent.context)
                .inflate(R.layout.item_day_record, parent, false)
            return DayRecordViewHolder(view)
        }

        override fun onBindViewHolder(holder: DayRecordViewHolder, position: Int) {
            holder.bind(records[position], onEditRecord, onDeleteRecord)
        }

        override fun getItemCount(): Int = records.size

        class DayRecordViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
            private val tvCheckIn: TextView = itemView.findViewById(R.id.tvCheckIn)
            private val tvCheckOut: TextView = itemView.findViewById(R.id.tvCheckOut)
            private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
            private val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEdit)
            private val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)

            fun bind(record: Attendance, onEditRecord: ((Long) -> Unit)?, onDeleteRecord: ((Long) -> Unit)?) {
                tvCheckIn.text = "ورود: ${PersianFormatUtils.toPersianDigits(record.checkInTime)}"
                tvCheckOut.text = if (record.checkOutTime != null) {
                    "خروج: ${PersianFormatUtils.toPersianDigits(record.checkOutTime)}"
                } else {
                    "خروج: -"
                }
                tvDuration.text = if (record.totalDuration != null) {
                    PersianFormatUtils.toPersianDigits(record.totalDuration)
                } else {
                    "--:--"
                }

                btnEdit.setOnClickListener {
                    onEditRecord?.invoke(record.id)
                }

                btnDelete.setOnClickListener {
                    com.google.android.material.dialog.MaterialAlertDialogBuilder(itemView.context)
                        .setTitle("حذف رکورد")
                        .setMessage("آیا مطمئن هستید که می‌خواهید این رکورد را حذف کنید؟")
                        .setPositiveButton("بله") { _, _ ->
                            onDeleteRecord?.invoke(record.id)
                        }
                        .setNegativeButton("خیر", null)
                        .show()
                }
            }
        }
    }
}
