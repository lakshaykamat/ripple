package com.example.ripple.ui.alarm

import android.os.Bundle
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.core.view.WindowCompat
import com.example.ripple.notifications.ReminderNotifications

class ReminderAlarmActivity : ComponentActivity() {
    private var isTestAlarm by mutableStateOf(false)
    private var soundEnabled = false
    private var reminderRingtone: Ringtone? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        isTestAlarm = intent.getBooleanExtra(ReminderNotifications.EXTRA_IS_TEST_ALARM, false)
        soundEnabled = intent.getBooleanExtra(ReminderNotifications.EXTRA_SOUND_ENABLED, false)
        setShowWhenLocked(true)
        setTurnScreenOn(true)
        window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        window.statusBarColor = android.graphics.Color.rgb(16, 40, 60)
        window.navigationBarColor = android.graphics.Color.rgb(16, 40, 60)
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = false
        }
        updateReminderSound()

        setContent {
            ReminderAlarmScreen(
                isTestAlarm = isTestAlarm,
                onSnooze = {
                    stopReminderSound()
                    if (!isTestAlarm) ReminderNotifications.snooze(this, 15)
                    finish()
                },
                onDismiss = {
                    stopReminderSound()
                    if (isTestAlarm) ReminderNotifications.dismissTest(this)
                    else ReminderNotifications.dismiss(this)
                    finish()
                },
            )
        }
    }

    override fun onNewIntent(intent: android.content.Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        isTestAlarm = intent.getBooleanExtra(ReminderNotifications.EXTRA_IS_TEST_ALARM, false)
        soundEnabled = intent.getBooleanExtra(ReminderNotifications.EXTRA_SOUND_ENABLED, false)
        updateReminderSound()
    }

    override fun onDestroy() {
        stopReminderSound()
        super.onDestroy()
    }

    private fun updateReminderSound() {
        if (!soundEnabled) {
            stopReminderSound()
            return
        }
        if (reminderRingtone?.isPlaying == true) return

        val soundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            ?: return
        reminderRingtone = RingtoneManager.getRingtone(applicationContext, soundUri)?.apply {
            audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            isLooping = true
            play()
        }
    }

    private fun stopReminderSound() {
        reminderRingtone?.stop()
        reminderRingtone = null
    }
}
