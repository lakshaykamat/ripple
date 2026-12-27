package com.example.ripple.ui

import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings as AndroidSettings
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.ripple.domain.RippleController
import com.example.ripple.notifications.ReminderNotifications
import com.example.ripple.ui.screens.ScheduleDialog
import com.example.ripple.ui.screens.HistoryScreen
import com.example.ripple.ui.screens.PermissionGateScreen
import com.example.ripple.ui.screens.RemindersOffScreen
import com.example.ripple.ui.screens.SettingsScreen
import com.example.ripple.ui.screens.TodayScreen
import kotlinx.coroutines.launch

@Composable
fun RippleApp(resumeRevision: Int = 0) {
    val context = LocalContext.current
    val controller = remember(context) { RippleController(context) }
    val appState by controller.state.collectAsState()
    val snackbarHost = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val notificationsAllowed = ReminderNotifications.hasPermission(context)
    val fullScreenAlarmAllowed = ReminderNotifications.canUseFullScreenIntent(context)
    val exactAlarmAllowed = ReminderNotifications.canScheduleExactAlarms(context)
    val permissionsReady = notificationsAllowed && fullScreenAlarmAllowed && exactAlarmAllowed
    var route by rememberSaveable { mutableStateOf("today") }
    var historyWeek by rememberSaveable { mutableIntStateOf(0) }
    var showScheduleDialog by remember { mutableStateOf(false) }
    var showClearDataDialog by remember { mutableStateOf(false) }
    var notificationRequestDenied by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(
        appState.config.remindersEnabled,
        appState.config.startMinute,
        appState.config.endMinute,
        appState.config.intervalMinutes,
        appState.config.activeDays,
        appState.config.snoozedUntil,
        resumeRevision,
    ) {
        ReminderNotifications.updateNext(context)
    }
    LaunchedEffect(resumeRevision) { controller.refresh() }
    BackHandler(enabled = route != "today") { route = "today" }

    fun openNotificationSettings() {
        context.startActivity(
            Intent(AndroidSettings.ACTION_APP_NOTIFICATION_SETTINGS)
                .putExtra(AndroidSettings.EXTRA_APP_PACKAGE, context.packageName),
        )
    }

    fun openSoundSettings() {
        context.startActivity(ReminderNotifications.soundChannelSettingsIntent(context))
    }

    fun openFullScreenSettings() {
        if (Build.VERSION.SDK_INT < 34) return
        try {
            context.startActivity(
                Intent(
                    AndroidSettings.ACTION_MANAGE_APP_USE_FULL_SCREEN_INTENT,
                    Uri.parse("package:${context.packageName}"),
                ),
            )
        } catch (_: android.content.ActivityNotFoundException) {
            context.startActivity(
                Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")),
            )
        }
    }

    fun openExactAlarmSettings() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        try {
            context.startActivity(
                Intent(
                    AndroidSettings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM,
                    Uri.parse("package:${context.packageName}"),
                ),
            )
        } catch (_: android.content.ActivityNotFoundException) {
            context.startActivity(
                Intent(AndroidSettings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.parse("package:${context.packageName}")),
            )
        }
    }

    fun showTestNotification() {
        if (ReminderNotifications.sendTest(context)) {
            scope.launch { snackbarHost.showSnackbar("Test reminder sent.") }
        } else {
            openNotificationSettings()
        }
    }

    val reminderPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationRequestDenied = !granted
        if (granted) controller.setRemindersEnabled(true)
    }
    val testPermissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) showTestNotification()
        else scope.launch { snackbarHost.showSnackbar("Notification permission is needed to test reminders.") }
    }

    fun setReminderEnabled(enabled: Boolean) {
        if (!enabled) {
            controller.setRemindersEnabled(false)
        } else if (Build.VERSION.SDK_INT >= 33 && !ReminderNotifications.hasRuntimePermission(context)) {
            reminderPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else {
            controller.setRemindersEnabled(true)
            if (!ReminderNotifications.hasPermission(context)) openNotificationSettings()
        }
    }

    fun requestTestReminder() {
        when {
            ReminderNotifications.hasPermission(context) -> showTestNotification()
            Build.VERSION.SDK_INT >= 33 && !ReminderNotifications.hasRuntimePermission(context) ->
                testPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
            else -> openNotificationSettings()
        }
    }

    fun requestNotificationAccess() {
        if (Build.VERSION.SDK_INT >= 33 && !ReminderNotifications.hasRuntimePermission(context)) {
            reminderPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
        } else {
            openNotificationSettings()
        }
    }

    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = blue,
            onPrimary = Color.White,
            secondary = blueDark,
            background = page,
            surface = Color.White,
            onSurface = ink,
            onBackground = ink,
        ),
    ) {
        if (!permissionsReady) {
            PermissionGateScreen(
                notificationsEnabled = notificationsAllowed,
                fullScreenAccessEnabled = fullScreenAlarmAllowed,
                exactAlarmAccessEnabled = exactAlarmAllowed,
                notificationSettingsRequired = notificationRequestDenied ||
                    ReminderNotifications.hasRuntimePermission(context),
                onRequestNotifications = ::requestNotificationAccess,
                onOpenNotificationSettings = ::openNotificationSettings,
                onOpenFullScreenSettings = ::openFullScreenSettings,
                onOpenExactAlarmSettings = ::openExactAlarmSettings,
            )
        } else Scaffold(
            containerColor = page,
            snackbarHost = { SnackbarHost(snackbarHost) },
            bottomBar = {
                NavigationBar(containerColor = Color.White, tonalElevation = 0.dp) {
                    val destinations = listOf(
                        Triple("today", "Today", Icons.Filled.WaterDrop),
                        Triple("history", "History", Icons.Filled.History),
                        Triple("settings", "Settings", Icons.Filled.Settings),
                    )
                    destinations.forEach { (destination, title, icon) ->
                        NavigationBarItem(
                            selected = route == destination,
                            onClick = { route = destination },
                            icon = { Icon(icon, contentDescription = null) },
                            label = { Text(title) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = blueDark,
                                selectedTextColor = blueDark,
                                indicatorColor = paleBlue,
                                unselectedIconColor = muted,
                                unselectedTextColor = muted,
                            ),
                        )
                    }
                }
            },
        ) { padding ->
            if (route == "today" && !appState.config.remindersEnabled) {
                Box(Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                    RemindersOffScreen(onEnable = { setReminderEnabled(true) })
                }
            } else {
                Box(Modifier.fillMaxSize().padding(padding)) {
                    Column(
                        Modifier
                            .widthIn(max = 640.dp)
                            .fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 24.dp)
                            .padding(top = 12.dp, bottom = 28.dp),
                    ) {
                        when (route) {
                            "history" -> HistoryScreen(
                                summary = remember(appState, historyWeek, resumeRevision) { controller.historyFor(historyWeek) },
                                onPreviousWeek = { historyWeek-- },
                                onNextWeek = { historyWeek = (historyWeek + 1).coerceAtMost(0) },
                            )
                            "settings" -> SettingsScreen(
                                config = appState.config,
                                onEnableReminders = ::setReminderEnabled,
                                onSetInterval = controller::setInterval,
                                onSetSound = controller::setSoundEnabled,
                                onSetReminderSound = controller::setReminderSound,
                                onOpenSoundSettings = ::openSoundSettings,
                                soundMutedByAndroid = ReminderNotifications.soundMutedByAndroid(context),
                                onOpenSchedule = { showScheduleDialog = true },
                                notificationsAllowed = notificationsAllowed,
                                fullScreenAlarmAllowed = fullScreenAlarmAllowed,
                                onTestReminder = ::requestTestReminder,
                                onOpenSystemNotificationSettings = ::openNotificationSettings,
                                onOpenFullScreenSettings = ::openFullScreenSettings,
                                onClearAllData = { showClearDataDialog = true },
                            )
                            else -> TodayScreen(
                                count = appState.todayCount,
                                config = appState.config,
                                onLogDrink = {
                                    controller.logDrink()
                                    route = "today"
                                },
                                onOpenSettings = { route = "settings" },
                            )
                        }
                    }
                }
            }
        }
        if (permissionsReady && showScheduleDialog) {
            ScheduleDialog(
                startMinute = appState.config.startMinute,
                endMinute = appState.config.endMinute,
                activeDays = appState.config.activeDays,
                onDismiss = { showScheduleDialog = false },
                onSave = { start, end, days ->
                    controller.setSchedule(start, end, days)
                    showScheduleDialog = false
                },
            )
        }

        if (permissionsReady && showClearDataDialog) {
            AlertDialog(
                onDismissRequest = { showClearDataDialog = false },
                containerColor = Color.White,
                titleContentColor = ink,
                textContentColor = muted,
                title = { Text("Clear all data?") },
                text = { Text("This deletes saved check-ins and resets your reminder settings on this device.") },
                confirmButton = {
                    TextButton(
                        onClick = {
                            controller.clearAllData()
                            historyWeek = 0
                            route = "today"
                            showClearDataDialog = false
                            scope.launch { snackbarHost.showSnackbar("All saved Ripple data was cleared.") }
                        },
                    ) { Text("Clear all data", color = Color(0xFF9A3D36)) }
                },
                dismissButton = { TextButton(onClick = { showClearDataDialog = false }) { Text("Cancel") } },
            )
        }
    }
}
