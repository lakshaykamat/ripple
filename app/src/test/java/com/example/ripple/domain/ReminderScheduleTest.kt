package com.example.ripple.domain

import java.time.LocalDateTime
import org.junit.Assert.assertEquals
import org.junit.Test

class ReminderScheduleTest {
    @Test
    fun defaultWindowContainsThirteenHourlyReminders() {
        assertEquals(13, ReminderSchedule.reminderCount(8 * 60, 21 * 60, 60))
    }

    @Test
    fun overnightWindowWrapsAtMidnight() {
        assertEquals(16, ReminderSchedule.reminderCount(22 * 60, 6 * 60, 30))
    }

    @Test
    fun nextReminderIsStrictlyAfterCurrentTime() {
        val now = LocalDateTime.of(2026, 1, 12, 8, 0)
        assertEquals(now.plusHours(1), ReminderSchedule.nextReminder(480, 1260, 60, now))
    }

    @Test
    fun nextReminderMovesToTomorrowAfterTheWindow() {
        val now = LocalDateTime.of(2026, 1, 12, 21, 0)
        assertEquals(LocalDateTime.of(2026, 1, 13, 8, 0), ReminderSchedule.nextReminder(480, 1260, 60, now))
    }

    @Test
    fun clockLabelsHandleMidnightAndNoon() {
        assertEquals("12:00 AM", ReminderSchedule.clockLabel(0))
        assertEquals("12:00 PM", ReminderSchedule.clockLabel(720))
    }
}
