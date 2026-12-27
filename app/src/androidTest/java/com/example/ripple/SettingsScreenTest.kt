package com.example.ripple

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.unit.dp
import com.example.ripple.data.ReminderPreferences
import com.example.ripple.data.ReminderSound
import com.example.ripple.domain.ReminderSchedule
import com.example.ripple.ui.blue
import com.example.ripple.ui.ink
import com.example.ripple.ui.page
import com.example.ripple.ui.screens.SettingsScreen
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun advancedControlsStayCollapsedUntilRequested() {
        compose.setContent {
            MaterialTheme(colorScheme = lightColorScheme(primary = blue, onSurface = ink)) {
                Column(
                    Modifier.fillMaxSize().background(page)
                        .verticalScroll(rememberScrollState()).padding(24.dp),
                ) {
                    SettingsScreen(
                        config = ReminderPreferences(
                            startMinute = 480,
                            endMinute = 1260,
                            activeDays = ReminderSchedule.allDays,
                            intervalMinutes = 60,
                            remindersEnabled = true,
                            soundEnabled = true,
                            reminderSound = ReminderSound.WATER_DROP,
                            snoozedUntil = 0L,
                        ),
                        onEnableReminders = {},
                        onSetInterval = {},
                        onSetSound = {},
                        onSetReminderSound = {},
                        onOpenSoundSettings = {},
                        soundMutedByAndroid = false,
                        onOpenSchedule = {},
                        notificationsAllowed = true,
                        fullScreenAlarmAllowed = true,
                        onTestReminder = {},
                        onOpenSystemNotificationSettings = {},
                        onOpenFullScreenSettings = {},
                        onClearAllData = {},
                    )
                }
            }
        }
        compose.onNodeWithText("Schedule").assertIsDisplayed()
        compose.onNodeWithText("Clear all data").assertDoesNotExist()
        compose.onNodeWithText("More options").performClick()
        compose.onNodeWithText("Clear all data").assertExists()
        compose.onNodeWithText("More options").performClick()
        compose.onNodeWithText("Clear all data").assertDoesNotExist()
        compose.onNodeWithText("Tone").performClick()
        compose.onNodeWithText("Reminder sound").assertIsDisplayed()
    }
}
