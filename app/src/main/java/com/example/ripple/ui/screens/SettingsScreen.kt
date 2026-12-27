package com.example.ripple.ui.screens

import android.app.TimePickerDialog
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ripple.data.ReminderPreferences
import com.example.ripple.data.ReminderSound
import com.example.ripple.domain.ReminderSchedule
import com.example.ripple.ui.ScreenHeader
import com.example.ripple.ui.blueDark
import com.example.ripple.ui.divider
import com.example.ripple.ui.ink
import com.example.ripple.ui.muted
import com.example.ripple.ui.paleBlue
import java.time.DayOfWeek
import java.time.format.TextStyle
import java.util.Locale

@Composable
internal fun SettingsScreen(
    config: ReminderPreferences,
    onEnableReminders: (Boolean) -> Unit,
    onSetInterval: (Int) -> Unit,
    onSetSound: (Boolean) -> Unit,
    onSetReminderSound: (ReminderSound) -> Unit,
    onOpenSoundSettings: () -> Unit,
    soundMutedByAndroid: Boolean,
    onOpenSchedule: () -> Unit,
    notificationsAllowed: Boolean,
    fullScreenAlarmAllowed: Boolean,
    onTestReminder: () -> Unit,
    onOpenSystemNotificationSettings: () -> Unit,
    onOpenFullScreenSettings: () -> Unit,
    onClearAllData: () -> Unit,
) {
    var showSoundPicker by remember { mutableStateOf(false) }
    var showMore by remember { mutableStateOf(false) }
    val daysLabel = if (config.activeDays == ReminderSchedule.allDays) {
        "Every day"
    } else {
        DayOfWeek.values().filter { it in config.activeDays }
            .joinToString(", ") { it.getDisplayName(TextStyle.SHORT, Locale.getDefault()) }
    }

    ScreenHeader("Settings")
    Surface(shape = RoundedCornerShape(24.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
            SettingToggle("Reminders", config.remindersEnabled, onEnableReminders)
            HorizontalDivider(color = divider)
            SettingLink(
                title = "Schedule",
                subtitle = "$daysLabel · ${ReminderSchedule.clockLabel(config.startMinute)} – ${ReminderSchedule.clockLabel(config.endMinute)}",
                onOpen = onOpenSchedule,
            )
            HorizontalDivider(color = divider)
            Column(Modifier.fillMaxWidth().padding(vertical = 12.dp)) {
                Text("Interval", color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(30, 45, 60).forEach { minutes ->
                        FilterChip(
                            selected = config.intervalMinutes == minutes,
                            onClick = { onSetInterval(minutes) },
                            label = { Text(if (minutes == 60) "1 hr" else "$minutes min") },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                labelColor = ink,
                                selectedContainerColor = paleBlue,
                                selectedLabelColor = blueDark,
                            ),
                        )
                    }
                }
            }
            HorizontalDivider(color = divider)
            SettingToggle("Sound", config.soundEnabled, onSetSound)
            if (config.soundEnabled) {
                HorizontalDivider(color = divider)
                SettingLink("Tone", config.reminderSound.label, onOpen = { showSoundPicker = true })
            }
        }
    }

    if (config.remindersEnabled && !notificationsAllowed) {
        TextButton(onClick = onOpenSystemNotificationSettings) {
            Text("Enable Android notifications", color = blueDark)
        }
    }
    if (config.soundEnabled && soundMutedByAndroid) {
        TextButton(onClick = onOpenSoundSettings) {
            Text("Unmute in Android settings", color = blueDark)
        }
    }

    Spacer(Modifier.height(12.dp))
    TextButton(
        onClick = { showMore = !showMore },
        modifier = Modifier.semantics { stateDescription = if (showMore) "Expanded" else "Collapsed" },
    ) {
        Text("More options", color = blueDark)
        Icon(
            if (showMore) Icons.Filled.ExpandLess else Icons.Filled.ExpandMore,
            contentDescription = null,
            tint = blueDark,
        )
    }
    if (showMore) {
        Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 18.dp, vertical = 4.dp)) {
                SettingLink("Test reminder", onOpen = onTestReminder)
                HorizontalDivider(color = divider)
                SettingLink("Android sound settings", onOpen = onOpenSoundSettings)
                if (Build.VERSION.SDK_INT >= 34 || !fullScreenAlarmAllowed) {
                    HorizontalDivider(color = divider)
                    SettingLink(
                        if (fullScreenAlarmAllowed) "Full-screen settings" else "Allow full-screen reminders",
                        onOpen = onOpenFullScreenSettings,
                    )
                }
                HorizontalDivider(color = divider)
                SettingLink("Clear all data", titleColor = Color(0xFF9A3D36), onOpen = onClearAllData)
            }
        }
    }

    if (showSoundPicker) {
        ReminderSoundDialog(
            selected = config.reminderSound,
            onDismiss = { showSoundPicker = false },
            onSave = {
                onSetReminderSound(it)
                showSoundPicker = false
            },
        )
    }
}

@Composable
private fun ReminderSoundDialog(
    selected: ReminderSound,
    onDismiss: () -> Unit,
    onSave: (ReminderSound) -> Unit,
) {
    val context = LocalContext.current
    var choice by remember(selected) { mutableStateOf(selected) }
    var playing by remember { mutableStateOf<ReminderSound?>(null) }
    var player by remember { mutableStateOf<MediaPlayer?>(null) }

    fun stopPreview() {
        player?.release()
        player = null
        playing = null
    }

    fun preview(sound: ReminderSound) {
        val wasPlaying = playing == sound
        stopPreview()
        if (wasPlaying) return
        val next = MediaPlayer()
        try {
            next.setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build(),
            )
            next.setDataSource(context, sound.uri(context))
            next.prepare()
            next.setOnCompletionListener { stopPreview() }
            next.setOnErrorListener { _, _, _ -> stopPreview(); true }
            player = next
            playing = sound
            next.start()
        } catch (_: Exception) {
            next.release()
            player = null
            playing = null
        }
    }

    DisposableEffect(Unit) {
        onDispose { player?.release() }
    }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        titleContentColor = ink,
        textContentColor = muted,
        title = { Text("Reminder sound") },
        text = {
            Column(Modifier.fillMaxWidth().selectableGroup()) {
                ReminderSound.values().forEach { sound ->
                    Row(
                        Modifier.fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .selectable(selected = choice == sound, role = Role.RadioButton, onClick = { choice = sound }),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        RadioButton(selected = choice == sound, onClick = null)
                        Text(sound.label, modifier = Modifier.weight(1f).padding(start = 12.dp), color = ink)
                        IconButton(onClick = { preview(sound) }) {
                            Icon(
                                if (playing == sound) Icons.Filled.Stop else Icons.Filled.PlayArrow,
                                contentDescription = if (playing == sound) "Stop ${sound.label}" else "Preview ${sound.label}",
                                tint = blueDark,
                            )
                        }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = { onSave(choice) }, colors = ButtonDefaults.textButtonColors(contentColor = blueDark)) { Text("Save") } },
        dismissButton = { TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = blueDark)) { Text("Cancel") } },
    )
}

@Composable
private fun SettingToggle(title: String, checked: Boolean, onCheckedChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().defaultMinSize(minHeight = 60.dp)
            .toggleable(value = checked, role = Role.Switch, onValueChange = onCheckedChange),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, Modifier.weight(1f), color = ink, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        Switch(
            checked = checked,
            onCheckedChange = null,
            colors = SwitchDefaults.colors(checkedTrackColor = blueDark, checkedThumbColor = Color.White),
        )
    }
}

@Composable
private fun SettingLink(
    title: String,
    subtitle: String? = null,
    titleColor: Color = ink,
    onOpen: () -> Unit,
) {
    Row(
        Modifier.fillMaxWidth().defaultMinSize(minHeight = 60.dp)
            .clickable(role = Role.Button, onClick = onOpen)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, color = titleColor, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            if (subtitle != null) {
                Text(subtitle, color = muted, fontSize = 13.sp, lineHeight = 18.sp, modifier = Modifier.padding(top = 2.dp))
            }
        }
        Icon(Icons.Filled.ChevronRight, contentDescription = null, tint = muted)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ScheduleDialog(
    startMinute: Int,
    endMinute: Int,
    activeDays: Set<DayOfWeek>,
    onDismiss: () -> Unit,
    onSave: (Int, Int, Set<DayOfWeek>) -> Unit,
) {
    val context = LocalContext.current
    var start by remember(startMinute) { mutableIntStateOf(startMinute) }
    var end by remember(endMinute) { mutableIntStateOf(endMinute) }
    var days by remember(activeDays) { mutableStateOf(activeDays) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        titleContentColor = ink,
        textContentColor = muted,
        title = { Text("Reminder schedule") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Text("Days", color = ink, fontWeight = FontWeight.SemiBold)
                Spacer(Modifier.height(4.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    DayOfWeek.values().forEach { day ->
                        FilterChip(
                            selected = day in days,
                            onClick = { days = if (day in days) days - day else days + day },
                            label = { Text(day.getDisplayName(TextStyle.SHORT, Locale.getDefault())) },
                            modifier = Modifier.semantics {
                                contentDescription = day.getDisplayName(TextStyle.FULL, Locale.getDefault())
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                containerColor = Color.White,
                                labelColor = ink,
                                selectedContainerColor = blueDark,
                                selectedLabelColor = Color.White,
                            ),
                            border = FilterChipDefaults.filterChipBorder(
                                enabled = true,
                                selected = day in days,
                                borderColor = muted,
                                selectedBorderColor = blueDark,
                            ),
                        )
                    }
                }
                if (days.isEmpty()) {
                    Text("Choose at least one day.", color = Color(0xFF9A3D36), fontSize = 13.sp)
                }
                Spacer(Modifier.height(16.dp))
                Text("Hours", color = ink, fontWeight = FontWeight.SemiBold)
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
            TextButton(
                onClick = { if (end > start && days.isNotEmpty()) onSave(start, end, days) },
                enabled = end > start && days.isNotEmpty(),
                colors = ButtonDefaults.textButtonColors(contentColor = blueDark),
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss, colors = ButtonDefaults.textButtonColors(contentColor = blueDark)) { Text("Cancel") } },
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
