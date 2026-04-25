package com.nuller.shiftino.util

import java.util.Calendar
import java.util.Locale

object PersianFormatUtils {

    private val persianDigits = charArrayOf('۰', '۱', '۲', '۳', '۴', '۵', '۶', '۷', '۸', '۹')
    private val jalaliMonthNames = listOf(
        "فروردین",
        "اردیبهشت",
        "خرداد",
        "تیر",
        "مرداد",
        "شهریور",
        "مهر",
        "آبان",
        "آذر",
        "دی",
        "بهمن",
        "اسفند"
    )
    private val jalaliDayNames = listOf(
        "شنبه",
        "یک‌شنبه",
        "دوشنبه",
        "سه‌شنبه",
        "چهارشنبه",
        "پنج‌شنبه",
        "جمعه"
    )

    fun toPersianDigits(value: String): String {
        return value.map { char ->
            if (char.isDigit()) persianDigits[char.digitToInt()] else char
        }.joinToString("")
    }

    fun toPersianDigits(value: Number): String = toPersianDigits(value.toString())

    fun jalaliMonthName(month: Int): String {
        return jalaliMonthNames.getOrElse(month - 1) { "" }
    }

    fun jalaliDayName(dayIndex: Int): String {
        return jalaliDayNames.getOrElse(dayIndex) { "" }
    }

    fun calendarDayOfWeekToJalaliIndex(calendarDayOfWeek: Int): Int {
        return when (calendarDayOfWeek) {
            Calendar.SATURDAY -> 0
            Calendar.SUNDAY -> 1
            Calendar.MONDAY -> 2
            Calendar.TUESDAY -> 3
            Calendar.WEDNESDAY -> 4
            Calendar.THURSDAY -> 5
            Calendar.FRIDAY -> 6
            else -> 0
        }
    }

    fun dayNameFromGregorianDate(gregorianDate: String): String {
        val parts = gregorianDate.split("-")
        require(parts.size == 3) { "Date must be in yyyy-MM-dd format." }
        val calendar = Calendar.getInstance()
        calendar.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
        val dayIndex = calendarDayOfWeekToJalaliIndex(calendar.get(Calendar.DAY_OF_WEEK))
        return jalaliDayName(dayIndex)
    }

    fun isDefaultWorkingDay(gregorianDate: String): Boolean {
        val parts = gregorianDate.split("-")
        require(parts.size == 3) { "Date must be in yyyy-MM-dd format." }
        val calendar = Calendar.getInstance()
        calendar.set(parts[0].toInt(), parts[1].toInt() - 1, parts[2].toInt())
        val dayIndex = calendarDayOfWeekToJalaliIndex(calendar.get(Calendar.DAY_OF_WEEK))
        return dayIndex != 6
    }

    fun formatJalaliDayMonth(gy: Int, gm: Int, gd: Int): String {
        val jalali = JalaliDateConverter.gregorianToJalali(gy, gm, gd)
        val day = toPersianDigits(jalali.day)
        return "$day ${jalaliMonthName(jalali.month)}"
    }

    fun formatJalaliDayMonth(gregorianDate: String): String {
        val parts = gregorianDate.split("-")
        require(parts.size == 3) { "Date must be in yyyy-MM-dd format." }
        return formatJalaliDayMonth(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
    }

    fun formatJalaliDateWithDayOfWeek(gregorianDate: String): String {
        val parts = gregorianDate.split("-")
        require(parts.size == 3) { "Date must be in yyyy-MM-dd format." }
        val year = parts[0].toInt()
        val month = parts[1].toInt()
        val day = parts[2].toInt()

        // Get day of week from Gregorian date
        val calendar = Calendar.getInstance()
        calendar.set(year, month - 1, day)
        val dayName = jalaliDayName(
            calendarDayOfWeekToJalaliIndex(calendar.get(Calendar.DAY_OF_WEEK))
        )

        // Get Jalali date
        val jalali = JalaliDateConverter.gregorianToJalali(year, month, day)
        val dayPersian = toPersianDigits(jalali.day)
        val monthName = jalaliMonthName(jalali.month)

        return "$dayName $dayPersian $monthName"
    }
}
