package com.example.somethingapp.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {
    private val isoFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun today(): String = isoFormat.format(Date())

    fun formatDate(dateString: String): String {
        return try {
            val date = isoFormat.parse(dateString) ?: return dateString
            val displayFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            displayFormat.format(date)
        } catch (e: Exception) {
            dateString
        }
    }

    fun parseDate(dateString: String): Date? {
        return try {
            isoFormat.parse(dateString)
        } catch (e: Exception) {
            null
        }
    }

    fun toIsoString(date: Date): String = isoFormat.format(date)

    fun addDays(dateString: String, days: Int): String {
        val date = parseDate(dateString) ?: return dateString
        val calendar = Calendar.getInstance()
        calendar.time = date
        calendar.add(Calendar.DAY_OF_MONTH, days)
        return isoFormat.format(calendar.time)
    }

    fun firstDayOfMonth(): String {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, 1)
        return isoFormat.format(calendar.time)
    }

    fun lastDayOfMonth(): String {
        val calendar = Calendar.getInstance()
        calendar.set(Calendar.DAY_OF_MONTH, calendar.getActualMaximum(Calendar.DAY_OF_MONTH))
        return isoFormat.format(calendar.time)
    }

    fun daysUntil(dateString: String): Int {
        val target = parseDate(dateString) ?: return 0
        val now = parseDate(today()) ?: return 0
        val diff = target.time - now.time
        return (diff / (1000 * 60 * 60 * 24)).toInt()
    }

    fun calculateNextDueDate(startDate: String, durationDays: Int): String {
        val start = parseDate(startDate) ?: return startDate
        val now = parseDate(today()) ?: return startDate
        val calendar = Calendar.getInstance()
        calendar.time = start

        // Keep adding duration until we pass today
        while (calendar.time.before(now) || calendar.time == now) {
            calendar.add(Calendar.DAY_OF_MONTH, durationDays)
        }
        return isoFormat.format(calendar.time)
    }

    fun daysAgo(n: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, -n)
        return isoFormat.format(calendar.time)
    }

    fun daysFromNow(n: Int): String {
        val calendar = Calendar.getInstance()
        calendar.add(Calendar.DAY_OF_MONTH, n)
        return isoFormat.format(calendar.time)
    }

    fun nowTimestamp(): String {
        val fullFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US)
        return fullFormat.format(Date())
    }
}
