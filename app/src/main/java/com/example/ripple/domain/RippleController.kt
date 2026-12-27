package com.example.ripple.domain

import android.content.Context
import com.example.ripple.data.ReminderPreferences
import com.example.ripple.data.ReminderSound
import com.example.ripple.data.RipplePreferences
import com.example.ripple.notifications.ReminderNotifications
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Owns local app data updates so screens only render state and send user actions. */
internal class RippleController(context: Context) {
    private val appContext = context.applicationContext
    private val preferences = RipplePreferences(appContext)
    private val mutableState = MutableStateFlow(loadState())

    val state: StateFlow<RippleAppState> = mutableState.asStateFlow()

    fun refresh() {
        mutableState.value = loadState()
    }

    fun logDrink() {
        preferences.logDrink()
        refresh()
    }

    fun setRemindersEnabled(enabled: Boolean) {
        preferences.saveEnabled(enabled)
        if (!enabled) preferences.saveSnoozedUntil(0L)
        refresh()
    }

    fun setInterval(minutes: Int) {
        preferences.saveInterval(minutes)
        refresh()
    }

    fun setSoundEnabled(enabled: Boolean) {
        preferences.saveSoundEnabled(enabled)
        refresh()
    }

    fun setReminderSound(sound: ReminderSound) {
        preferences.saveReminderSound(sound)
        refresh()
    }

    fun setSchedule(startMinute: Int, endMinute: Int, days: Set<DayOfWeek>) {
        preferences.saveSchedule(startMinute, endMinute, days)
        refresh()
    }

    fun historyFor(weekOffset: Int, today: LocalDate = LocalDate.now()): WeeklyHistory {
        val weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)).plusWeeks(weekOffset.toLong())
        val weekEnd = weekStart.plusDays(6)
        val counts = preferences.history(weekStart, weekEnd)
        val daysElapsed = if (weekOffset == 0) today.dayOfWeek.value.coerceIn(1, 7) else 7
        val goalDays = (0 until daysElapsed).count { index ->
            (counts[weekStart.plusDays(index.toLong())] ?: 0) >= DAILY_TARGET
        }
        val streakStart = if (preferences.drinksOn(today) >= DAILY_TARGET) today else today.minusDays(1)
        var streak = 0
        var streakDate = streakStart
        while (preferences.drinksOn(streakDate) >= DAILY_TARGET) {
            streak++
            streakDate = streakDate.minusDays(1)
        }
        return WeeklyHistory(weekStart, weekEnd, counts, daysElapsed, goalDays, streak)
    }

    fun clearAllData() {
        preferences.clearAll()
        ReminderNotifications.clearAll(appContext)
        refresh()
    }

    private fun loadState() = RippleAppState(
        config = preferences.load(),
        todayCount = preferences.drinksOn(LocalDate.now()),
    )
}

internal data class RippleAppState(
    val config: ReminderPreferences,
    val todayCount: Int,
)

internal data class WeeklyHistory(
    val weekStart: LocalDate,
    val weekEnd: LocalDate,
    val counts: Map<LocalDate, Int>,
    val daysElapsed: Int,
    val goalDays: Int,
    val streak: Int,
)
