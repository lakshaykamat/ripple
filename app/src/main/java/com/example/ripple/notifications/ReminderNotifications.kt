package com.example.ripple.notifications

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.ripple.R
import com.example.ripple.data.RipplePreferences
import com.example.ripple.data.ReminderSound
import com.example.ripple.domain.ReminderSchedule
import com.example.ripple.ui.alarm.ReminderAlarmActivity
import java.time.LocalDateTime
import java.time.ZoneId

internal object ReminderNotifications {
    const val EXTRA_IS_TEST_ALARM = "com.example.ripple.IS_TEST_ALARM"
    const val EXTRA_SOUND_ENABLED = "com.example.ripple.SOUND_ENABLED"
    private const val SILENT_CHANNEL_ID = "hydration_reminders_silent_v3"
    private const val LEGACY_NOTIFICATION_ID = 41
    private const val TEST_NOTIFICATION_ID = 44
    private const val DELIVERY_PREFS = "reminder_delivery"
    private const val ACTIVE_NOTIFICATION_ID = "active_id"
    private const val LAST_NOTIFICATION_ID = "last_id"
    private const val REQUEST_CODE = 42
    private const val SNOOZE_REQUEST_CODE = 43
    private const val SNOOZE_MINUTES = 15
    private const val ACTION_REMINDER = "com.example.ripple.ACTION_REMINDER"
    private const val ACTION_SNOOZE = "com.example.ripple.ACTION_SNOOZE"
    private const val ACTION_DISMISS = "com.example.ripple.ACTION_DISMISS"
    private const val ACTION_DISMISS_TEST = "com.example.ripple.ACTION_DISMISS_TEST"

    fun hasRuntimePermission(context: Context): Boolean =
        Build.VERSION.SDK_INT < 33 || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.POST_NOTIFICATIONS,
        ) == PackageManager.PERMISSION_GRANTED

    fun hasPermission(context: Context): Boolean {
        if (!hasRuntimePermission(context) || !NotificationManagerCompat.from(context).areNotificationsEnabled()) return false
        val soundEnabled = RipplePreferences(context).load().soundEnabled
        val channel = existingChannel(context, soundEnabled)
        return channel == null || channel.importance != NotificationManager.IMPORTANCE_NONE
    }

    fun canUseFullScreenIntent(context: Context): Boolean =
        Build.VERSION.SDK_INT < 34 || context.getSystemService(NotificationManager::class.java).canUseFullScreenIntent()

    fun canScheduleExactAlarms(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
            context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

    fun updateNext(context: Context) {
        val preferences = RipplePreferences(context)
        val values = preferences.load()
        val alarmManager = context.getSystemService(AlarmManager::class.java)
        val pendingIntent = alarmIntent(context)

        if (!values.remindersEnabled || !hasPermission(context) ||
            !canUseFullScreenIntent(context) || !canScheduleExactAlarms(context)
        ) {
            alarmManager.cancel(pendingIntent)
            return
        }

        val nowMillis = System.currentTimeMillis()
        val nextMillis = if (values.snoozedUntil > nowMillis) {
            values.snoozedUntil
        } else {
            if (values.snoozedUntil != 0L) preferences.saveSnoozedUntil(0L)
            ReminderSchedule.nextReminder(
                values.startMinute,
                values.endMinute,
                values.intervalMinutes,
                LocalDateTime.now(),
                values.activeDays,
            ).atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
        }
        try {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, nextMillis, pendingIntent)
        } catch (_: SecurityException) {
            // Exact alarm access can be revoked between the permission check and scheduling.
            alarmManager.cancel(pendingIntent)
        }
    }

    fun snooze(context: Context, minutes: Int) {
        RipplePreferences(context).saveSnoozedUntil(System.currentTimeMillis() + minutes * 60_000L)
        dismiss(context)
        updateNext(context)
    }

    fun dismiss(context: Context) {
        val delivery = context.getSharedPreferences(DELIVERY_PREFS, Context.MODE_PRIVATE)
        NotificationManagerCompat.from(context).cancel(delivery.getInt(ACTIVE_NOTIFICATION_ID, LEGACY_NOTIFICATION_ID))
        delivery.edit().remove(ACTIVE_NOTIFICATION_ID).apply()
    }

    fun dismissTest(context: Context) {
        NotificationManagerCompat.from(context).cancel(TEST_NOTIFICATION_ID)
    }

    fun clearAll(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(alarmIntent(context))
        NotificationManagerCompat.from(context).cancelAll()
        context.getSharedPreferences(DELIVERY_PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }

    fun sendTest(context: Context): Boolean {
        if (!hasPermission(context)) return false
        createChannel(context)
        val soundEnabled = isSoundEnabled(context)
        val testAlarmIntent = alarmActivityIntent(context, TEST_NOTIFICATION_ID, isTest = true, soundEnabled = soundEnabled)
        val soundRequested = RipplePreferences(context).load().soundEnabled
        val notification = NotificationCompat.Builder(context, channelId(context, soundRequested))
            .setSmallIcon(R.drawable.ic_stat_drop)
            .setContentTitle("Test reminder")
            .setContentText("Your full-screen reminder is ready.")
            .setContentIntent(testAlarmIntent)
            .setFullScreenIntent(testAlarmIntent, true)
            .setAutoCancel(false)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setSilent(!soundRequested)
            .setOnlyAlertOnce(false)
            .addAction(0, "Dismiss", dismissTestIntent(context))
            .build()
        return try {
            NotificationManagerCompat.from(context).cancel(TEST_NOTIFICATION_ID)
            NotificationManagerCompat.from(context).notify(TEST_NOTIFICATION_ID, notification)
            true
        } catch (_: SecurityException) {
            false
        }
    }

    internal fun handleAlarm(context: Context, action: String?) {
        when (action) {
            ACTION_SNOOZE -> snooze(context, SNOOZE_MINUTES)
            ACTION_DISMISS -> dismiss(context)
            ACTION_DISMISS_TEST -> dismissTest(context)
            else -> receiveReminder(context)
        }
    }

    private fun receiveReminder(context: Context) {
        val preferences = RipplePreferences(context)
        val values = preferences.load()
        if (values.remindersEnabled && hasPermission(context) &&
            canUseFullScreenIntent(context) && canScheduleExactAlarms(context)
        ) {
            createChannel(context)
            val soundEnabled = isSoundEnabled(context)
            val alarmIntent = alarmActivityIntent(context, soundEnabled = soundEnabled)
            val notification = NotificationCompat.Builder(context, channelId(context, values.soundEnabled))
                .setSmallIcon(R.drawable.ic_stat_drop)
                .setContentTitle("Time for a glass of water")
                .setContentText("Take a moment to check in with yourself.")
                .setContentIntent(alarmIntent)
                .setFullScreenIntent(alarmIntent, true)
                .setAutoCancel(false)
                .setOngoing(true)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setPriority(NotificationCompat.PRIORITY_MAX)
                .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
                .setSilent(!values.soundEnabled)
                .setOnlyAlertOnce(false)
                .addAction(0, "Snooze 15 min", snoozeIntent(context))
                .addAction(0, "Dismiss", dismissIntent(context))
                .build()
            try {
                NotificationManagerCompat.from(context).notify(nextNotificationId(context), notification)
            } catch (_: SecurityException) {
                // Notification access can be revoked while an alarm is being delivered.
            }
        }
        preferences.saveSnoozedUntil(0L)
        updateNext(context)
    }

    private fun createChannel(context: Context, soundEnabled: Boolean? = null) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val preferences = RipplePreferences(context).load()
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val withSound = soundEnabled ?: preferences.soundEnabled
        val id = channelId(withSound, preferences.reminderSound)
        val old = if (withSound) legacyChannel(manager, preferences.reminderSound) else null
        // Channel sounds cannot be changed after creation. Preserve user settings when migrating.
        val oldSound = old?.sound
        val sound = when {
            !withSound -> null
            old == null -> preferences.reminderSound.uri(context)
            oldSound?.scheme == "android.resource" && oldSound.authority == context.packageName ->
                preferences.reminderSound.uri(context)
            oldSound != null && oldSound == RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM) ->
                preferences.reminderSound.uri(context)
            else -> oldSound
        }
        val name = if (withSound) "Hydration reminders · ${preferences.reminderSound.label}" else "Hydration reminders (silent)"
        val channel = NotificationChannel(id, name, old?.importance ?: NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(sound, old?.audioAttributes ?: audioAttributes)
            if (old != null) {
                vibrationPattern = old.vibrationPattern
                enableVibration(old.shouldVibrate())
            }
        }
        manager.createNotificationChannel(channel)
    }

    private fun isSoundEnabled(context: Context): Boolean {
        if (!RipplePreferences(context).load().soundEnabled) return false
        return existingChannel(context, true)?.sound != null
    }

    fun reminderSoundUri(context: Context): Uri? =
        existingChannel(context, true)?.sound

    fun soundChannelSettingsIntent(context: Context): Intent {
        createChannel(context, soundEnabled = true)
        return Intent(android.provider.Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS)
            .putExtra(android.provider.Settings.EXTRA_APP_PACKAGE, context.packageName)
            .putExtra(android.provider.Settings.EXTRA_CHANNEL_ID, channelId(context, true))
    }

    fun soundMutedByAndroid(context: Context): Boolean {
        if (!RipplePreferences(context).load().soundEnabled) return false
        val channel = existingChannel(context, true) ?: return false
        return channel.sound == null || channel.importance == NotificationManager.IMPORTANCE_NONE
    }

    private fun existingChannel(context: Context, soundEnabled: Boolean): NotificationChannel? {
        val manager = context.getSystemService(NotificationManager::class.java)
        val sound = RipplePreferences(context).load().reminderSound
        return manager.getNotificationChannel(channelId(soundEnabled, sound))
            ?: if (soundEnabled) legacyChannel(manager, sound) else null
    }

    private fun legacyChannel(manager: NotificationManager, sound: ReminderSound): NotificationChannel? =
        manager.getNotificationChannel(legacyChannelId(sound))
            ?: if (sound == ReminderSound.WATER_DROP) manager.getNotificationChannel("hydration_reminders_sound_v3") else null

    private fun channelId(context: Context, soundEnabled: Boolean): String =
        channelId(soundEnabled, RipplePreferences(context).load().reminderSound)

    private fun legacyChannelId(sound: ReminderSound): String =
        "hydration_${sound.soundKey}_v1"

    // Android keeps a channel's sound fixed after creation, so migrated channels need new IDs.
    private fun channelId(soundEnabled: Boolean, sound: ReminderSound): String =
        if (soundEnabled) "hydration_${sound.soundKey}_v2" else SILENT_CHANNEL_ID

    private fun nextNotificationId(context: Context): Int {
        val delivery = context.getSharedPreferences(DELIVERY_PREFS, Context.MODE_PRIVATE)
        val previous = delivery.getInt(ACTIVE_NOTIFICATION_ID, LEGACY_NOTIFICATION_ID)
        val last = delivery.getInt(LAST_NOTIFICATION_ID, 999)
        val next = if (last == Int.MAX_VALUE) 1000 else last + 1
        // Each scheduled reminder is a new alert even if the previous one was left open.
        NotificationManagerCompat.from(context).cancel(previous)
        delivery.edit().putInt(ACTIVE_NOTIFICATION_ID, next).putInt(LAST_NOTIFICATION_ID, next).apply()
        return next
    }

    private fun alarmActivityIntent(
        context: Context,
        requestCode: Int = REQUEST_CODE,
        isTest: Boolean = false,
        soundEnabled: Boolean = isSoundEnabled(context),
    ) = PendingIntent.getActivity(
        context,
        requestCode,
        alarmActivity(context, isTest, soundEnabled),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun alarmActivity(context: Context, isTest: Boolean, soundEnabled: Boolean) =
        Intent(context, ReminderAlarmActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(EXTRA_IS_TEST_ALARM, isTest)
            putExtra(EXTRA_SOUND_ENABLED, soundEnabled)
        }

    private fun alarmIntent(context: Context) = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE,
        Intent(context, ReminderAlarmReceiver::class.java).setAction(ACTION_REMINDER),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun snoozeIntent(context: Context) = PendingIntent.getBroadcast(
        context,
        SNOOZE_REQUEST_CODE,
        Intent(context, ReminderAlarmReceiver::class.java).setAction(ACTION_SNOOZE),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun dismissIntent(context: Context) = PendingIntent.getBroadcast(
        context,
        REQUEST_CODE + 1,
        Intent(context, ReminderAlarmReceiver::class.java).setAction(ACTION_DISMISS),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    private fun dismissTestIntent(context: Context) = PendingIntent.getBroadcast(
        context,
        TEST_NOTIFICATION_ID,
        Intent(context, ReminderAlarmReceiver::class.java).setAction(ACTION_DISMISS_TEST),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )
}

class ReminderAlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        ReminderNotifications.handleAlarm(context, intent?.action)
    }
}

class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        if (intent?.action != null) ReminderNotifications.updateNext(context)
    }
}
