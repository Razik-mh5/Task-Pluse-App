package com.example.util

import com.example.data.model.RepeatInterval
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ScheduleBucket(val label: String) {
    OVERDUE("Overdue"),
    TODAY("Today"),
    TOMORROW("Tomorrow"),
    THIS_WEEK("This Week"),
    LATER("Later")
}

object DateUtils {
    fun startOfDayMillis(timeMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun endOfDayMillis(timeMillis: Long = System.currentTimeMillis()): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }
        return cal.timeInMillis
    }

    fun addDays(timeMillis: Long, days: Int): Long {
        val cal = Calendar.getInstance().apply {
            timeInMillis = timeMillis
            add(Calendar.DAY_OF_YEAR, days)
        }
        return cal.timeInMillis
    }

    fun nextDueDate(currentDue: Long, repeat: RepeatInterval): Long {
        val cal = Calendar.getInstance().apply { timeInMillis = currentDue }
        when (repeat) {
            RepeatInterval.NONE -> Unit
            RepeatInterval.DAILY -> cal.add(Calendar.DAY_OF_YEAR, 1)
            RepeatInterval.WEEKLY -> cal.add(Calendar.WEEK_OF_YEAR, 1)
            RepeatInterval.MONTHLY -> cal.add(Calendar.MONTH, 1)
        }
        return cal.timeInMillis
    }

    /** Returns 0 = Mon, 1 = Tue, ..., 6 = Sun */
    fun mondayBasedDayOfWeek(timeMillis: Long): Int {
        val cal = Calendar.getInstance().apply { timeInMillis = timeMillis }
        return when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> 0
            Calendar.TUESDAY -> 1
            Calendar.WEDNESDAY -> 2
            Calendar.THURSDAY -> 3
            Calendar.FRIDAY -> 4
            Calendar.SATURDAY -> 5
            Calendar.SUNDAY -> 6
            else -> 0
        }
    }

    fun dayLabelShort(mondayIndex: Int): String = when (mondayIndex) {
        0 -> "Mon"
        1 -> "Tue"
        2 -> "Wed"
        3 -> "Thu"
        4 -> "Fri"
        5 -> "Sat"
        else -> "Sun"
    }

    fun dayLabelFull(mondayIndex: Int): String = when (mondayIndex) {
        0 -> "Monday"
        1 -> "Tuesday"
        2 -> "Wednesday"
        3 -> "Thursday"
        4 -> "Friday"
        5 -> "Saturday"
        else -> "Sunday"
    }

    fun isOverdue(dueDate: Long?, isCompleted: Boolean, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (dueDate == null || isCompleted) return false
        return startOfDayMillis(dueDate) < startOfDayMillis(nowMillis)
    }

    fun isDueToday(dueDate: Long?, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (dueDate == null) return false
        return startOfDayMillis(dueDate) == startOfDayMillis(nowMillis)
    }

    fun classifyScheduleBucket(dueDate: Long, nowMillis: Long = System.currentTimeMillis()): ScheduleBucket {
        val todayStart = startOfDayMillis(nowMillis)
        val dueStart = startOfDayMillis(dueDate)
        val diffDays = ((dueStart - todayStart) / 86_400_000L).toInt()
        return when {
            diffDays < 0 -> ScheduleBucket.OVERDUE
            diffDays == 0 -> ScheduleBucket.TODAY
            diffDays == 1 -> ScheduleBucket.TOMORROW
            diffDays in 2..7 -> ScheduleBucket.THIS_WEEK
            else -> ScheduleBucket.LATER
        }
    }

    fun formatDueBadge(dueDate: Long, nowMillis: Long = System.currentTimeMillis()): String {
        val todayStart = startOfDayMillis(nowMillis)
        val dueStart = startOfDayMillis(dueDate)
        val diffDays = ((dueStart - todayStart) / 86_400_000L).toInt()
        return when (diffDays) {
            -1 -> "Yesterday"
            0 -> "Today"
            1 -> "Tomorrow"
            else -> SimpleDateFormat("MMM d", Locale.getDefault()).format(Date(dueDate))
        }
    }

    fun formatFullDate(timeMillis: Long): String {
        return SimpleDateFormat("EEE, MMM d, yyyy", Locale.getDefault()).format(Date(timeMillis))
    }
}
