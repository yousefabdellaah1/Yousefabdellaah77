package com.bermuda.app.core.util

import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object DateTimeUtils {
    fun todayEpochDay(): Long = LocalDate.now().toEpochDay()

    fun formatDate(epochDay: Long, isArabic: Boolean): String {
        val date = LocalDate.ofEpochDay(epochDay)
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        return date.format(DateTimeFormatter.ofPattern("EEEE, d MMM yyyy", locale))
    }

    fun formatFullDate(date: LocalDate, isArabic: Boolean): String {
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        return date.format(DateTimeFormatter.ofPattern("EEEE • d MMMM yyyy", locale))
    }

    fun formatTime(time: LocalTime, is24Hour: Boolean, showSeconds: Boolean): String {
        val pattern = when {
            is24Hour && showSeconds -> "HH:mm:ss"
            is24Hour && !showSeconds -> "HH:mm"
            !is24Hour && showSeconds -> "hh:mm:ss"
            else -> "hh:mm"
        }
        return time.format(DateTimeFormatter.ofPattern(pattern, Locale.ENGLISH))
    }

    fun formatAmPm(time: LocalTime, isArabic: Boolean): String {
        return if (time.hour < 12) {
            if (isArabic) "ص" else "AM"
        } else {
            if (isArabic) "م" else "PM"
        }
    }

    fun formatMinutesOfDay(minutes: Int, is24Hour: Boolean, isArabic: Boolean): String {
        val time = LocalTime.of((minutes / 60).coerceIn(0, 23), (minutes % 60).coerceIn(0, 59))
        return if (is24Hour) {
            time.format(DateTimeFormatter.ofPattern("HH:mm", Locale.ENGLISH))
        } else {
            "${time.format(DateTimeFormatter.ofPattern("hh:mm", Locale.ENGLISH))} ${formatAmPm(time, isArabic)}"
        }
    }

    fun formatDurationSeconds(totalSeconds: Int): String {
        val safe = totalSeconds.coerceAtLeast(0)
        val h = safe / 3600
        val m = (safe % 3600) / 60
        val s = safe % 60
        return if (h > 0) {
            String.format(Locale.ENGLISH, "%02d:%02d:%02d", h, m, s)
        } else {
            String.format(Locale.ENGLISH, "%02d:%02d", m, s)
        }
    }

    fun formatTimestamp(millis: Long, isArabic: Boolean): String {
        val dt = Instant.ofEpochMilli(millis).atZone(ZoneId.systemDefault()).toLocalDateTime()
        val locale = if (isArabic) Locale("ar") else Locale.ENGLISH
        return dt.format(DateTimeFormatter.ofPattern("d MMM • HH:mm", locale))
    }
}
