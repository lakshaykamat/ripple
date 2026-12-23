package com.example.ripple.ui.screens

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ripple.data.ReminderPreferences
import com.example.ripple.domain.ReminderSchedule
import com.example.ripple.ui.ScreenHeader
import com.example.ripple.ui.blueDark
import com.example.ripple.ui.ink
import com.example.ripple.ui.muted
import com.example.ripple.ui.paleBlue

@Composable
internal fun SettingsScreen(
    config: ReminderPreferences,
    onEnableReminders: (Boolean) -> Unit,
    onSetInterval: (Int) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetConfirmation: (Boolean) -> Unit,
    onOpenSchedule: () -> Unit,
    notificationsAllowed: Boolean,
    fullScreenAlarmAllowed: Boolean,
    onTestReminder: () -> Unit,
    onOpenSystemNotificationSettings: () -> Unit,
    onOpenFullScreenSettings: () -> Unit,
    onClearAllData: () -> Unit,
) {
    ScreenHeader("Settings")
    Spacer(Modifier.height(8.dp))
    SettingsRow("Reminders", "Receive check-ins during active hours") {
        Switch(checked = config.remindersEnabled, onCheckedChange = onEnableReminders)
    }
    if (config.remindersEnabled && !notificationsAllowed) {
        TextButton(onClick = onOpenSystemNotificationSettings, modifier = Modifier.fillMaxWidth()) {
            Text("Notifications are blocked. Open Android settings", color = blueDark)
        }
    }
    Text(
        "Send a sample notification to check delivery.",
        color = muted,
        fontSize = 13.sp,
        modifier = Modifier.padding(start = 4.dp, bottom = 8.dp),
    )
    OutlinedButton(
        onClick = onTestReminder,
        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp).padding(bottom = 12.dp),
        shape = RoundedCornerShape(16.dp),
    ) { Text("Test reminder") }
    SettingsRow(
        "Reminder display",
        if (fullScreenAlarmAllowed) {
            "Full-screen when locked; heads-up notification when unlocked."
        } else {
            "Allow full-screen access to open reminders over the lock screen."
        },
    ) {
        if (!fullScreenAlarmAllowed) {
            TextButton(onClick = onOpenFullScreenSettings) { Text("Allow", color = blueDark) }
        }
    }
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            SettingsRow("Active hours", "${ReminderSchedule.clockLabel(config.startMinute)} – ${ReminderSchedule.clockLabel(config.endMinute)}") {
                TextButton(onClick = onOpenSchedule) {
                    Text("Edit", color = blueDark)
                }
            }
            SettingsRow("Interval", "How often reminders arrive")
            Row(Modifier.fillMaxWidth().padding(bottom = 16.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(30, 45, 60).forEach { minutes ->
                    val label = when (minutes) {
                        30 -> "30 min"
                        45 -> "45 min"
                        else -> "1 hr"
                    }
                    FilterChip(
                        selected = config.intervalMinutes == minutes,
                        onClick = { onSetInterval(minutes) },
                        label = { Text(label) },
                        leadingIcon = if (config.intervalMinutes == minutes) ({ Icon(Icons.Filled.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }) else null,
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = paleBlue, selectedLabelColor = blueDark, selectedLeadingIconColor = blueDark),
                    )
                }
            }
        }
    }

    Spacer(Modifier.height(14.dp))
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 16.dp)) {
            SettingsRow("Sound", "Play a sound when a reminder arrives") {
                Switch(checked = config.soundEnabled, onCheckedChange = onSetSound)
            }
            SettingsRow("Confirm check-ins", "Ask before saving a drink") {
                Switch(checked = config.confirmCheckIn, onCheckedChange = onSetConfirmation)
            }
        }
    }
    Spacer(Modifier.height(24.dp))
    Text("Data", fontSize = 18.sp, fontWeight = FontWeight.SemiBold, color = ink)
    Text(
        "Delete check-ins and reset reminder settings on this device.",
        color = muted,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        modifier = Modifier.padding(top = 4.dp),
    )
    Spacer(Modifier.height(10.dp))
    OutlinedButton(
        onClick = onClearAllData,
        modifier = Modifier.fillMaxWidth().heightIn(min = 50.dp),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, Color(0xFF9A3D36)),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFF9A3D36)),
    ) { Text("Clear all data", fontWeight = FontWeight.SemiBold) }
}

@Composable
private fun SettingsRow(title: String, subtitle: String? = null, trailing: @Composable () -> Unit = {}) {
    Column {
        Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 68.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(vertical = 12.dp)) {
                Text(title, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ink)
                if (subtitle != null) Text(subtitle, fontSize = 13.sp, lineHeight = 18.sp, color = muted, modifier = Modifier.padding(top = 3.dp))
            }
            trailing()
        }
    }
}

@Composable
internal fun ActiveHoursDialog(
    startMinute: Int,
    endMinute: Int,
    onDismiss: () -> Unit,
    onSave: (Int, Int) -> Unit,
) {
    val context = LocalContext.current
    var start by remember(startMinute) { mutableIntStateOf(startMinute) }
    var end by remember(endMinute) { mutableIntStateOf(endMinute) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Active hours") },
        text = {
            Column {
                Text("Choose when reminders can arrive.", color = muted)
                Spacer(Modifier.height(12.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeChoice("Start", start, Modifier.weight(1f)) { initial ->
                        showTimePicker(context, initial) { start = it }
                    }
                    TimeChoice("End", end, Modifier.weight(1f)) { initial ->
                        showTimePicker(context, initial) { end = it }
                    }
                }
                if (end <= start) {
                    Text("End time must be later than start time.", color = Color(0xFF9A3D36), fontSize = 13.sp, modifier = Modifier.padding(top = 8.dp))
                }
            }
        },
        confirmButton = {
            TextButton(onClick = { if (end > start) onSave(start, end) }, enabled = end > start) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
private fun TimeChoice(label: String, value: Int, modifier: Modifier = Modifier, onClick: (Int) -> Unit) {
    Surface(onClick = { onClick(value) }, shape = RoundedCornerShape(14.dp), color = paleBlue, modifier = modifier.heightIn(min = 52.dp)) {
        Column(Modifier.padding(horizontal = 12.dp, vertical = 8.dp), verticalArrangement = Arrangement.Center) {
            Text(label, color = muted, fontSize = 12.sp)
            Text(ReminderSchedule.clockLabel(value), color = ink, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
        }
    }
}

private fun showTimePicker(context: android.content.Context, initialMinute: Int, onSelected: (Int) -> Unit) {
    TimePickerDialog(
        context,
        { _, hour, minute -> onSelected(hour * 60 + minute) },
        initialMinute / 60,
        initialMinute % 60,
        android.text.format.DateFormat.is24HourFormat(context),
    ).show()
}
