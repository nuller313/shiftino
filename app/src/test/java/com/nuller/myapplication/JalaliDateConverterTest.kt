package com.nuller.shiftino

import com.nuller.shiftino.util.JalaliDateConverter
import com.nuller.shiftino.util.PersianFormatUtils
import org.junit.Assert.assertEquals
import org.junit.Test

class JalaliDateConverterTest {

    @Test
    fun convertsNowruz2024Correctly() {
        val result = JalaliDateConverter.gregorianToJalali("2024-03-20").toDisplayString()
        assertEquals("1403/01/01", result)
    }

    @Test
    fun convertsNowruz2023Correctly() {
        val result = JalaliDateConverter.gregorianToJalali("2023-03-21").toDisplayString()
        assertEquals("1402/01/01", result)
    }

    @Test
    fun convertsGregorianLeapDayCorrectly() {
        val result = JalaliDateConverter.gregorianToJalali("2016-02-29").toDisplayString()
        assertEquals("1394/12/10", result)
    }

    @Test
    fun convertsEndOfJalaliLeapYearCorrectly() {
        val result = JalaliDateConverter.gregorianToJalali("2025-03-20").toDisplayString()
        assertEquals("1403/12/30", result)
    }

    @Test
    fun returnsThirtyDaysForEsfandInLeapYear() {
        assertEquals(30, JalaliDateConverter.getDaysInJalaliMonth(1403, 12))
    }

    @Test
    fun returnsTwentyNineDaysForEsfandInNonLeapYear() {
        assertEquals(29, JalaliDateConverter.getDaysInJalaliMonth(1402, 12))
    }

    @Test
    fun mapsGregorianDateToCorrectPersianDayName() {
        // 2024-03-20 is Wednesday.
        assertEquals("چهارشنبه", PersianFormatUtils.dayNameFromGregorianDate("2024-03-20"))
    }

    @Test
    fun formatsJalaliDateWithCorrectDayOfWeek() {
        assertEquals("چهارشنبه ۱ فروردین", PersianFormatUtils.formatJalaliDateWithDayOfWeek("2024-03-20"))
    }

    @Test
    fun defaultWorkingDayIsFalseOnFriday() {
        // 2024-03-22 is Friday.
        assertEquals(false, PersianFormatUtils.isDefaultWorkingDay("2024-03-22"))
    }

    @Test
    fun defaultWorkingDayIsTrueOnSaturday() {
        // 2024-03-23 is Saturday.
        assertEquals(true, PersianFormatUtils.isDefaultWorkingDay("2024-03-23"))
    }
}
