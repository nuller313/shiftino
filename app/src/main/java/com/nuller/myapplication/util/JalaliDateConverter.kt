package com.nuller.shiftino.util

import java.util.Calendar

data class JalaliDate(
    val year: Int,
    val month: Int,
    val day: Int
) {
    fun toDisplayString(separator: String = "/"): String {
        return "%04d%s%02d%s%02d".format(year, separator, month, separator, day)
    }

    fun getDayOfWeek(): Int {
        val gregorian = JalaliDateConverter.jalaliToGregorian(this)
        val calendar = Calendar.getInstance()
        calendar.set(gregorian.year, gregorian.month - 1, gregorian.day)
        // RTL Grid: pos0=شنبه(ش), pos1=یکشنبه(ی), pos2=دوشنبه(د), pos3=سه‌شنبه(س), pos4=چهارشنبه(چ), pos5=پنجشنبه(پ), pos6=جمعه(ج)
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SATURDAY -> 0  // شنبه (first col in RTL)
            Calendar.SUNDAY -> 1    // یکشنبه
            Calendar.MONDAY -> 2    // دوشنبه
            Calendar.TUESDAY -> 3   // سه‌شنبه
            Calendar.WEDNESDAY -> 4 // چهارشنبه
            Calendar.THURSDAY -> 5  // پنجشنبه
            Calendar.FRIDAY -> 6    // جمعه
            else -> 0
        }
    }
}

object JalaliDateConverter {

    fun jalaliToGregorian(jalali: JalaliDate): JalaliDate {
        return jalaliToGregorian(jalali.year, jalali.month, jalali.day)
    }

    fun jalaliToGregorian(jy: Int, jm: Int, jd: Int): JalaliDate {
        require(jm in 1..12) { "Jalali month must be between 1 and 12." }
        require(jd in 1..getDaysInJalaliMonth(jy, jm)) {
            "Jalali day is out of range for the given month and year."
        }

        val jDaysInMonth = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)
        var jyWork = jy - 979
        var jmWork = jm - 1
        var jdWork = jd - 1

        var jDayNo = 365 * jyWork + (jyWork / 33) * 8 + (jyWork % 33 + 3) / 4
        for (i in 0 until jmWork) {
            jDayNo += jDaysInMonth[i]
        }
        jDayNo += jdWork

        var gDayNo = jDayNo + 79

        val gy = 1600 + 400 * (gDayNo / 146097)
        gDayNo %= 146097

        var gy2 = 0
        if (gDayNo >= 36525) {
            gDayNo--
            gy2 = 100 + (gDayNo / 36524)
            gDayNo %= 36524
            if (gDayNo >= 365) {
                gDayNo++
            }
            gDayNo -= 365 * (gy2 - 100)
        }

        val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gm = 0
        while (gm < 11 && gDayNo >= gDaysInMonth[gm] + (if (gm == 1 && isGregorianLeapYear(gy + gy2)) 1 else 0)) {
            gDayNo -= gDaysInMonth[gm] + (if (gm == 1 && isGregorianLeapYear(gy + gy2)) 1 else 0)
            gm++
        }
        val gd = gDayNo + 1

        return JalaliDate(gy + gy2, gm + 1, gd)
    }

    fun gregorianToJalali(date: String): JalaliDate {
        val parts = date.split("-")
        require(parts.size == 3) { "Date must be in yyyy-MM-dd format." }
        return gregorianToJalali(parts[0].toInt(), parts[1].toInt(), parts[2].toInt())
    }

    fun gregorianToJalali(gy: Int, gm: Int, gd: Int): JalaliDate {
        require(gm in 1..12) { "Gregorian month must be between 1 and 12." }
        require(gd in 1..31) { "Gregorian day must be between 1 and 31." }

        val gDaysInMonth = intArrayOf(31, 28, 31, 30, 31, 30, 31, 31, 30, 31, 30, 31)
        var gyWork = gy - 1600
        var gmWork = gm - 1
        var gdWork = gd - 1

        var gDayNo = 365 * gyWork + (gyWork + 3) / 4 - (gyWork + 99) / 100 + (gyWork + 399) / 400
        for (i in 0 until gmWork) {
            gDayNo += gDaysInMonth[i]
        }
        if (gmWork > 1 && isGregorianLeapYear(gy)) {
            gDayNo++
        }
        gDayNo += gdWork

        var jDayNo = gDayNo - 79
        val jNp = jDayNo / 12053
        jDayNo %= 12053

        var jy = 979 + 33 * jNp + 4 * (jDayNo / 1461)
        jDayNo %= 1461

        if (jDayNo >= 366) {
            jy += (jDayNo - 1) / 365
            jDayNo = (jDayNo - 1) % 365
        }

        val jDaysInMonth = intArrayOf(31, 31, 31, 31, 31, 31, 30, 30, 30, 30, 30, 29)
        var jm = 0
        while (jm < 11 && jDayNo >= jDaysInMonth[jm]) {
            jDayNo -= jDaysInMonth[jm]
            jm++
        }
        val jd = jDayNo + 1

        return JalaliDate(jy, jm + 1, jd)
    }

    private fun isGregorianLeapYear(year: Int): Boolean {
        return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun getDaysInJalaliMonth(year: Int, month: Int): Int {
        require(month in 1..12) { "Jalali month must be between 1 and 12." }
        return when {
            month <= 6 -> 31
            month <= 11 -> 30
            isJalaliLeapYear(year) -> 30
            else -> 29
        }
    }

    fun isJalaliLeapYear(year: Int): Boolean {
        val epBase = year - if (year >= 0) 474 else 473
        val epYear = 474 + mod(epBase, 2820)
        return mod((epYear + 38) * 682, 2816) < 682
    }

    private fun mod(value: Int, divisor: Int): Int {
        return ((value % divisor) + divisor) % divisor
    }
}
