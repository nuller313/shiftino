package com.nuller.shiftino.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.nuller.shiftino.R
import com.nuller.shiftino.data.attendance.Attendance
import com.nuller.shiftino.util.PersianFormatUtils

class AttendanceAdapter : RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder>() {
    
    private var attendanceList = listOf<Attendance>()
    var onDeleteClick: ((Long) -> Unit)? = null
    var onEditClick: ((Long) -> Unit)? = null

    fun submitList(list: List<Attendance>) {
        attendanceList = list
        notifyDataSetChanged()
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): AttendanceViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_attendance, parent, false)
        return AttendanceViewHolder(view)
    }

    override fun onBindViewHolder(holder: AttendanceViewHolder, position: Int) {
        holder.bind(attendanceList[position], onDeleteClick, onEditClick)
    }

    override fun getItemCount(): Int = attendanceList.size

    class AttendanceViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvDate: TextView = itemView.findViewById(R.id.tvDate)
        private val tvCheckIn: TextView = itemView.findViewById(R.id.tvCheckIn)
        private val tvCheckOut: TextView = itemView.findViewById(R.id.tvCheckOut)
        private val tvDuration: TextView = itemView.findViewById(R.id.tvDuration)
        private val btnDelete: MaterialButton = itemView.findViewById(R.id.btnDelete)
        private val btnEdit: MaterialButton = itemView.findViewById(R.id.btnEdit)

        fun bind(attendance: Attendance, onDeleteClick: ((Long) -> Unit)?, onEditClick: ((Long) -> Unit)?) {
            val jalaliDate = runCatching {
                PersianFormatUtils.formatJalaliDayMonth(attendance.date)
            }.getOrDefault(attendance.date)
            tvDate.text = "تاریخ: $jalaliDate"
            tvCheckIn.text = "ورود: ${PersianFormatUtils.toPersianDigits(attendance.checkInTime)}"
            tvCheckOut.text = if (attendance.checkOutTime != null) {
                "خروج: ${PersianFormatUtils.toPersianDigits(attendance.checkOutTime)}"
            } else {
                "خروج: -"
            }
            tvDuration.text = if (attendance.totalDuration != null) {
                "مدت: ${PersianFormatUtils.toPersianDigits(attendance.totalDuration)}"
            } else {
                "مدت: -"
            }
            
            btnEdit.setOnClickListener {
                onEditClick?.invoke(attendance.id)
            }
            
            btnDelete.setOnClickListener {
                com.google.android.material.dialog.MaterialAlertDialogBuilder(itemView.context)
                    .setTitle("حذف رکورد")
                    .setMessage("آیا مطمئن هستید که می‌خواهید این رکورد را حذف کنید؟")
                    .setPositiveButton("بله") { _, _ ->
                        onDeleteClick?.invoke(attendance.id)
                    }
                    .setNegativeButton("خیر", null)
                    .show()
            }
        }
    }
}
