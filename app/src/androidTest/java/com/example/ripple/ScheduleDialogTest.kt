package com.example.ripple

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.example.ripple.domain.ReminderSchedule
import com.example.ripple.ui.screens.ScheduleDialog
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class ScheduleDialogTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun daysRemainSelectableUnderDarkSystemTheme() {
        var savedDays: Set<DayOfWeek>? = null
        compose.setContent {
            MaterialTheme(colorScheme = darkColorScheme()) {
                ScheduleDialog(480, 1260, ReminderSchedule.allDays, {}, { _, _, days -> savedDays = days })
            }
        }
        compose.onNodeWithText("Reminder schedule").assertIsDisplayed()
        val monday = DayOfWeek.MONDAY.getDisplayName(TextStyle.FULL, Locale.getDefault())
        compose.onNodeWithContentDescription(monday).assertIsSelected()
        compose.onNodeWithContentDescription(monday).performClick().assertIsNotSelected()
        compose.onNodeWithText("Save").performClick()
        assertEquals(ReminderSchedule.allDays - DayOfWeek.MONDAY, savedDays)
    }
}
