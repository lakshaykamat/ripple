package com.example.ripple.data

import android.content.Context
import android.net.Uri
import androidx.annotation.RawRes
import com.example.ripple.R

internal enum class ReminderSound(val label: String, @RawRes val resourceId: Int) {
    WATER_DROP("Water drop", R.raw.water_drop),
    RIPPLE("Water ripple", R.raw.water_ripple),
    POUR("Water pour", R.raw.water_pour);

    // Notification channels persist across upgrades. Keep this URI independent of resource IDs.
    fun uri(context: Context): Uri =
        Uri.parse("content://${context.packageName}.reminder-sounds/sounds/$soundKey")

    val soundKey: String get() = name.lowercase(java.util.Locale.ROOT)

    companion object {
        fun fromName(name: String?): ReminderSound = values().find { it.name == name } ?: WATER_DROP
    }
}
