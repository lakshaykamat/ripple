package com.example.ripple.data

import android.content.Context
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
            intervalMinutes = interval,
            remindersEnabled = storage.getBoolean(KEY_ENABLED, false),
            soundEnabled = storage.getBoolean(KEY_SOUND, true),
            confirmCheckIn = storage.getBoolean(KEY_CONFIRM, false),
            snoozedUntil = storage.getLong(KEY_SNOOZED_UNTIL, 0L),
        )
    }

    fun saveStart(value: Int) = storage.edit().putInt(KEY_START, value).apply()
    fun saveEnd(value: Int) = storage.edit().putInt(KEY_END, value).apply()
    fun saveInterval(value: Int) = storage.edit().putInt(KEY_INTERVAL, value).apply()
    fun saveEnabled(value: Boolean) = storage.edit().putBoolean(KEY_ENABLED, value).apply()
    fun saveSoundEnabled(value: Boolean) = storage.edit().putBoolean(KEY_SOUND, value).apply()
    fun saveConfirmCheckIn(value: Boolean) = storage.edit().putBoolean(KEY_CONFIRM, value).apply()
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
        const val KEY_INTERVAL = "step"
        const val KEY_ENABLED = "enabled"
        const val KEY_SOUND = "sound"
        const val KEY_CONFIRM = "confirm"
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
    val intervalMinutes: Int,
    val remindersEnabled: Boolean,
    val soundEnabled: Boolean,
    val confirmCheckIn: Boolean,
    val snoozedUntil: Long,
)
