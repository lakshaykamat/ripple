package com.example.ripple.data

import android.content.Context
import com.example.ripple.domain.ReminderSchedule
import java.time.DayOfWeek
import java.time.LocalDate

/** Small local store for reminder settings and the check-ins the user has actually logged. */
internal class RipplePreferences(context: Context) {
    private val storage = context.applicationContext.getSharedPreferences(FILE_NAME, Context.MODE_PRIVATE)

    fun load(): ReminderPreferences {
        val storedInterval = storage.getInt(KEY_INTERVAL, DEFAULT_INTERVAL)
        val interval = when (storedInterval) {
            30, 45, 60 -> storedInterval
            else -> DEFAULT_INTERVAL
        }
        if (interval != storedInterval) saveInterval(interval)

        return ReminderPreferences(
            startMinute = storage.getInt(KEY_START, DEFAULT_START),
            endMinute = storage.getInt(KEY_END, DEFAULT_END),
            activeDays = loadActiveDays(),
            intervalMinutes = interval,
            remindersEnabled = storage.getBoolean(KEY_ENABLED, false),
            soundEnabled = storage.getBoolean(KEY_SOUND, true),
            reminderSound = ReminderSound.fromName(storage.getString(KEY_SOUND_TYPE, null)),
            snoozedUntil = storage.getLong(KEY_SNOOZED_UNTIL, 0L),
        )
    }

    private fun loadActiveDays(): Set<DayOfWeek> {
        val mask = storage.getInt(KEY_DAYS, ALL_DAYS_MASK)
        return ReminderSchedule.allDays.filter { mask and (1 shl (it.value - 1)) != 0 }
            .toSet().ifEmpty { ReminderSchedule.allDays }
    }

    fun saveSchedule(start: Int, end: Int, days: Set<DayOfWeek>) {
        require(days.isNotEmpty())
        val mask = days.fold(0) { bits, day -> bits or (1 shl (day.value - 1)) }
        storage.edit().putInt(KEY_START, start).putInt(KEY_END, end).putInt(KEY_DAYS, mask).apply()
    }
    fun saveInterval(value: Int) = storage.edit().putInt(KEY_INTERVAL, value).apply()
    fun saveEnabled(value: Boolean) = storage.edit().putBoolean(KEY_ENABLED, value).apply()
    fun saveSoundEnabled(value: Boolean) = storage.edit().putBoolean(KEY_SOUND, value).apply()
    fun saveReminderSound(value: ReminderSound) = storage.edit().putString(KEY_SOUND_TYPE, value.name).apply()
    fun saveSnoozedUntil(value: Long) = storage.edit().putLong(KEY_SNOOZED_UNTIL, value).apply()
    fun clearAll() = storage.edit().clear().apply()

    fun logDrink(date: LocalDate = LocalDate.now()) {
        val key = "$DAY_PREFIX$date"
        storage.edit().putInt(key, storage.getInt(key, 0) + 1).apply()
    }

    fun drinksOn(date: LocalDate): Int = storage.getInt("$DAY_PREFIX$date", 0)

    fun history(from: LocalDate, through: LocalDate): Map<LocalDate, Int> = buildMap {
        var date = from
        while (!date.isAfter(through)) {
            val count = drinksOn(date)
            if (count > 0) put(date, count)
            date = date.plusDays(1)
        }
    }

    private companion object {
        const val FILE_NAME = "ripple"
        const val KEY_START = "start"
        const val KEY_END = "end"
        const val KEY_DAYS = "days"
        const val ALL_DAYS_MASK = 127
        const val KEY_INTERVAL = "step"
        const val KEY_ENABLED = "enabled"
        const val KEY_SOUND = "sound"
        const val KEY_SOUND_TYPE = "sound_type"
        const val KEY_SNOOZED_UNTIL = "snoozed_until"
        const val DAY_PREFIX = "drinks_"
        const val DEFAULT_START = 480
        const val DEFAULT_END = 1260
        const val DEFAULT_INTERVAL = 60
    }
}

internal data class ReminderPreferences(
    val startMinute: Int,
    val endMinute: Int,
    val activeDays: Set<DayOfWeek>,
    val intervalMinutes: Int,
    val remindersEnabled: Boolean,
    val soundEnabled: Boolean,
    val reminderSound: ReminderSound,
    val snoozedUntil: Long,
)
