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
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.ripple.R
import com.example.ripple.data.RipplePreferences
import com.example.ripple.domain.ReminderSchedule
import com.example.ripple.ui.alarm.ReminderAlarmActivity
import java.time.LocalDateTime
import java.time.ZoneId

internal object ReminderNotifications {
    const val EXTRA_IS_TEST_ALARM = "com.example.ripple.IS_TEST_ALARM"
    const val EXTRA_SOUND_ENABLED = "com.example.ripple.SOUND_ENABLED"
    private const val SOUND_CHANNEL_ID = "hydration_reminders_sound_v3"
    private const val SILENT_CHANNEL_ID = "hydration_reminders_silent_v3"
    private const val NOTIFICATION_ID = 41
    private const val TEST_NOTIFICATION_ID = 44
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
        val channel = context.getSystemService(NotificationManager::class.java).getNotificationChannel(channelId(soundEnabled))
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
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
        updateNext(context)
    }

    fun dismiss(context: Context) {
        NotificationManagerCompat.from(context).cancel(NOTIFICATION_ID)
    }

    fun dismissTest(context: Context) {
        NotificationManagerCompat.from(context).cancel(TEST_NOTIFICATION_ID)
    }

    fun clearAll(context: Context) {
        context.getSystemService(AlarmManager::class.java).cancel(alarmIntent(context))
        NotificationManagerCompat.from(context).cancelAll()
    }

    fun sendTest(context: Context): Boolean {
        if (!hasPermission(context)) return false
        createChannel(context)
        val soundEnabled = isSoundEnabled(context)
        val testActivityIntent = alarmActivity(context, isTest = true, soundEnabled = soundEnabled)
        val testAlarmIntent = alarmActivityIntent(context, TEST_NOTIFICATION_ID, isTest = true, soundEnabled = soundEnabled)
        val notification = NotificationCompat.Builder(context, channelId(soundEnabled))
            .setSmallIcon(R.drawable.ic_stat_drop)
            .setContentTitle("Test reminder")
            .setContentText("Your full-screen reminder is ready.")
            .setContentIntent(testAlarmIntent)
            .setFullScreenIntent(testAlarmIntent, true)
            .setAutoCancel(false)
            .setOngoing(true)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setSilent(true)
            .addAction(0, "Dismiss", dismissTestIntent(context))
            .build()
        return try {
            NotificationManagerCompat.from(context).notify(TEST_NOTIFICATION_ID, notification)
            // The test was requested from the foreground app, so open the alarm UI even on unlocked devices.
            context.startActivity(testActivityIntent)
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
            val notification = NotificationCompat.Builder(context, channelId(soundEnabled))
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
                .setSilent(!soundEnabled)
                .addAction(0, "Snooze 15 min", snoozeIntent(context))
                .addAction(0, "Dismiss", dismissIntent(context))
                .build()
            try {
                NotificationManagerCompat.from(context).notify(NOTIFICATION_ID, notification)
            } catch (_: SecurityException) {
                // Notification access can be revoked while an alarm is being delivered.
            }
        }
        preferences.saveSnoozedUntil(0L)
        updateNext(context)
    }

    private fun createChannel(context: Context) {
        val manager = context.getSystemService(NotificationManager::class.java)
        val soundPreference = RipplePreferences(context).load().soundEnabled
        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_ALARM)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        fun addChannel(withSound: Boolean) {
            val id = channelId(withSound)
            val name = if (withSound) "Hydration reminders" else "Hydration reminders (silent)"
            manager.createNotificationChannel(
                NotificationChannel(id, name, NotificationManager.IMPORTANCE_HIGH).apply {
                    setSound(if (withSound) alarmSound else null, audioAttributes)
                },
            )
        }

        addChannel(soundPreference)
        if (soundPreference && manager.getNotificationChannel(SOUND_CHANNEL_ID)?.sound == null) {
            addChannel(withSound = false)
        }
    }

    private fun isSoundEnabled(context: Context): Boolean {
        if (!RipplePreferences(context).load().soundEnabled) return false
        val channel = context.getSystemService(NotificationManager::class.java)
            .getNotificationChannel(SOUND_CHANNEL_ID)
        return channel?.sound != null
    }

    private fun channelId(soundEnabled: Boolean): String =
        if (soundEnabled) SOUND_CHANNEL_ID else SILENT_CHANNEL_ID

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
