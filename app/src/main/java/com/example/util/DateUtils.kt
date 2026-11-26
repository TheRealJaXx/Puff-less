package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit

object DateUtils {
    fun currentEpochDay(timeMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val offsetMillis = cal.timeZone.getOffset(cal.timeInMillis)
        return TimeUnit.MILLISECONDS.toDays(cal.timeInMillis + offsetMillis)
    }

    fun epochDayToMillis(epochDay: Long): Long {
        val cal = Calendar.getInstance().apply {
            val utcMillis = TimeUnit.DAYS.toMillis(epochDay)
            val offset = timeZone.getOffset(utcMillis)
            timeInMillis = utcMillis - offset
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun utcMillisToLocalEpochDay(utcPickerMillis: Long): Long {
        return TimeUnit.MILLISECONDS.toDays(utcPickerMillis)
    }

    fun localEpochDayToUtcPickerMillis(epochDay: Long): Long {
        return TimeUnit.DAYS.toMillis(epochDay)
    }

    fun formatShortDate(epochDay: Long): String {
        val sdf = SimpleDateFormat("MMM d", Locale.getDefault())
        return sdf.format(Date(epochDayToMillis(epochDay)))
    }

    fun formatFullDate(epochDay: Long): String {
        val sdf = SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault())
        return sdf.format(Date(epochDayToMillis(epochDay)))
    }

    fun formatShortDayLabel(epochDay: Long): String {
        val sdf = SimpleDateFormat("EEE", Locale.getDefault())
        return sdf.format(Date(epochDayToMillis(epochDay)))
    }

    fun formatTime(timestampMillis: Long): String {
        val sdf = SimpleDateFormat("h:mm a", Locale.getDefault())
        return sdf.format(Date(timestampMillis))
    }

    fun hourOfDay(timestampMillis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = timestampMillis }
        return cal.get(Calendar.HOUR_OF_DAY)
    }

    fun formatDurationMinutes(minutes: Long): String {
        val safeMinutes = minutes.coerceAtLeast(0L)
        val days = safeMinutes / (60 * 24)
        val hours = (safeMinutes % (60 * 24)) / 60
        val mins = safeMinutes % 60
        return when {
            days > 0 -> "${days}d ${hours}h"
            hours > 0 -> "${hours}h ${mins}m"
            else -> "${mins}m"
        }
    }

    fun formatDurationSeconds(seconds: Long): String {
        val safe = seconds.coerceAtLeast(0L)
        val days = safe / 86400
        val hours = (safe % 86400) / 3600
        val mins = (safe % 3600) / 60
        val secs = safe % 60
        return when {
            days > 0 -> "${days}d ${hours}h ${mins}m"
            hours > 0 -> "${hours}h ${mins}m ${secs}s"
            mins > 0 -> "${mins}m ${secs}s"
            else -> "${secs}s"
        }
    }

    fun formatCurrency(symbol: String = "Bucks", amount: Double): String {
        val cleanSymbol = symbol.ifBlank { "Bucks" }
        return if (cleanSymbol.equals("Bucks", ignoreCase = true) || cleanSymbol.length > 2) {
            String.format(Locale.getDefault(), "%.2f %s", amount, cleanSymbol)
        } else {
            String.format(Locale.getDefault(), "%s%.2f", cleanSymbol, amount)
        }
    }
}
