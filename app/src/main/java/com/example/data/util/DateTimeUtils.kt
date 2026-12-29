package com.example.data.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateTimeUtils {
    fun formatDate(millis: Long, isArabic: Boolean): String {
        val locale = if (isArabic) Locale.forLanguageTag("ar") else Locale.ENGLISH
        return SimpleDateFormat("dd MMM yyyy", locale).format(Date(millis))
    }

    fun formatDateTime(millis: Long, isArabic: Boolean): String {
        val locale = if (isArabic) Locale.forLanguageTag("ar") else Locale.ENGLISH
        return SimpleDateFormat("dd MMM yyyy • HH:mm", locale).format(Date(millis))
    }

    fun daysUntil(targetMillis: Long): Long {
        val diff = targetMillis - System.currentTimeMillis()
        return TimeUnit.MILLISECONDS.toDays(diff)
    }

    fun relativeReminder(targetMillis: Long, isArabic: Boolean): String {
        val days = daysUntil(targetMillis)
        return when {
            days < 0 -> if (isArabic) "مستحق المتابعة الآن" else "Follow-up overdue"
            days == 0L -> if (isArabic) "موعد المتابعة اليوم" else "Follow-up due today"
            days == 1L -> if (isArabic) "غداً" else "Tomorrow"
            else -> if (isArabic) "بعد $days أيام" else "In $days days"
        }
    }
}
