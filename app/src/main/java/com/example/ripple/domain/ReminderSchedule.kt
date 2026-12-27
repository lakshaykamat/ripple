package com.example.ripple.domain

import java.time.LocalDateTime
import java.time.DayOfWeek
import kotlin.math.ceil

/** Pure scheduling rules for Ripple. Time values are minutes after midnight. */
internal object ReminderSchedule {
    val allDays: Set<DayOfWeek> = DayOfWeek.values().toSet()

    fun reminderCount(startMinute: Int, endMinute: Int, intervalMinutes: Int): Int {
        require(startMinute in 0..1439 && endMinute in 0..1439)
        require(intervalMinutes > 0)
        val window = (endMinute - startMinute + 1440) % 1440
        return ceil(window.toDouble() / intervalMinutes).toInt()
    }

    fun nextReminder(
        startMinute: Int,
        endMinute: Int,
        intervalMinutes: Int,
        now: LocalDateTime,
        activeDays: Set<DayOfWeek> = allDays,
    ): LocalDateTime {
        require(activeDays.isNotEmpty())
        val count = reminderCount(startMinute, endMinute, intervalMinutes)
        // Include yesterday for windows that continue past midnight. Days refer to the window's start date.
        return (-1..7).asSequence()
            .map { now.toLocalDate().plusDays(it.toLong()) }
            .filter { it.dayOfWeek in activeDays }
            .flatMap { date -> (0 until count.coerceAtLeast(1)).asSequence().map { index ->
                date.atStartOfDay()
                    .plusMinutes((startMinute + index * intervalMinutes).toLong())
            } }
            .firstOrNull { it.isAfter(now) } ?: now.plusDays(1)
    }

    fun clockLabel(minutes: Int): String {
        val minuteOfDay = Math.floorMod(minutes, 1440)
        val hour = (minuteOfDay / 60) % 12
        return "%d:%02d %s".format(if (hour == 0) 12 else hour, minuteOfDay % 60,
            if (minuteOfDay < 720) "AM" else "PM")
    }
}
