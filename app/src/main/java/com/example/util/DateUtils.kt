package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object DateUtils {

    private val ddmmyyyyFormat = SimpleDateFormat("dd/MM/yyyy", Locale.US)
    private val friendlyDateFormat = SimpleDateFormat("dd MMM yyyy", Locale.US)
    private val timeFormat = SimpleDateFormat("hh:mm a", Locale.US)
    private val fullDateTimeFormat = SimpleDateFormat("dd/MM/yyyy, hh:mm a", Locale.US)
    private val yyyymmddFormat = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    fun formatDate(timestamp: Long): String {
        return ddmmyyyyFormat.format(Date(timestamp))
    }

    fun formatFriendlyDate(timestamp: Long): String {
        return friendlyDateFormat.format(Date(timestamp))
    }

    fun formatTime(timestamp: Long): String {
        return timeFormat.format(Date(timestamp))
    }

    fun formatFullDateTime(timestamp: Long): String {
        return fullDateTimeFormat.format(Date(timestamp))
    }

    fun formatIsoDate(timestamp: Long): String {
        return yyyymmddFormat.format(Date(timestamp))
    }

    fun getStartOfDay(timestamp: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun getEndOfDay(timestamp: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
    }

    fun getStartOfMonth(timestamp: Long = System.currentTimeMillis()): Long {
        return Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    fun getRelativeDayString(timestamp: Long, isHindi: Boolean = true): String {
        val calNow = Calendar.getInstance()
        val calTx = Calendar.getInstance().apply { timeInMillis = timestamp }

        val isSameYear = calNow.get(Calendar.YEAR) == calTx.get(Calendar.YEAR)
        val dayDiff = calNow.get(Calendar.DAY_OF_YEAR) - calTx.get(Calendar.DAY_OF_YEAR)

        return if (isSameYear && dayDiff == 0) {
            if (isHindi) "आज" else "Today"
        } else if (isSameYear && dayDiff == 1) {
            if (isHindi) "कल" else "Yesterday"
        } else {
            formatFriendlyDate(timestamp)
        }
    }
}
