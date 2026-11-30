package com.example.sipolahmobile.util

import com.example.sipolahmobile.domain.model.Period
import org.junit.Assert.assertEquals
import org.junit.Test
import java.util.Calendar
import java.util.TimeZone

class PeriodRangeTest {

    private val tz: TimeZone = TimeZone.getTimeZone("Asia/Jakarta")

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long {
        return Calendar.getInstance(tz).apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, month) // 0-based (Calendar.JANUARY = 0)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    @Test
    fun startOf_hari_returnsMidnightToday() {
        val now = millis(2026, Calendar.NOVEMBER, 30, 14, 45)
        val expected = millis(2026, Calendar.NOVEMBER, 30, 0, 0)
        assertEquals(expected, PeriodRange.startOf(Period.HARI, now, tz))
    }

    @Test
    fun startOf_minggu_handlesSundayNightVsMondayMorning() {
        // Minggu, 29 November 2026 23:59 -> harus kembali ke Senin, 23 November 2026 00:00
        val sundayNight = millis(2026, Calendar.NOVEMBER, 29, 23, 59)
        val expectedPrevMonday = millis(2026, Calendar.NOVEMBER, 23, 0, 0)
        assertEquals(expectedPrevMonday, PeriodRange.startOf(Period.MINGGU, sundayNight, tz))

        // Senin, 30 November 2026 00:00 -> Senin, 30 November 2026 00:00
        val mondayMorning = millis(2026, Calendar.NOVEMBER, 30, 0, 0)
        assertEquals(mondayMorning, PeriodRange.startOf(Period.MINGGU, mondayMorning, tz))
    }

    @Test
    fun startOf_bulan_handlesMonthEndVsFirstDayAndYearBoundary() {
        // Akhir bulan: 31 Desember 2025 23:59 -> 1 Desember 2025 00:00
        val yearEnd = millis(2025, Calendar.DECEMBER, 31, 23, 59)
        val decFirst = millis(2025, Calendar.DECEMBER, 1, 0, 0)
        assertEquals(decFirst, PeriodRange.startOf(Period.BULAN, yearEnd, tz))

        // Awal tahun baru: 1 Januari 2026 00:00 -> 1 Januari 2026 00:00
        val newYear = millis(2026, Calendar.JANUARY, 1, 0, 0)
        assertEquals(newYear, PeriodRange.startOf(Period.BULAN, newYear, tz))
    }
}
