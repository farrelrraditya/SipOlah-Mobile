package com.example.sipolahmobile.util

import com.example.sipolahmobile.domain.model.Period
import java.util.Calendar
import java.util.TimeZone

object PeriodRange {

    fun startOf(
        period: Period,
        nowMillis: Long,
        timeZone: TimeZone = TimeZone.getDefault()
    ): Long {
        val cal = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        when (period) {
            Period.HARI -> Unit
            Period.MINGGU -> {
                val dayOfWeek = cal.get(Calendar.DAY_OF_WEEK)
                val daysFromMonday = if (dayOfWeek == Calendar.SUNDAY) {
                    6
                } else {
                    dayOfWeek - Calendar.MONDAY
                }
                if (daysFromMonday > 0) {
                    cal.add(Calendar.DAY_OF_MONTH, -daysFromMonday)
                }
            }
            Period.BULAN -> {
                cal.set(Calendar.DAY_OF_MONTH, 1)
            }
        }

        return cal.timeInMillis
    }
}
