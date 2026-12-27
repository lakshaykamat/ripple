package com.example.ripple.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Alarm
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ripple.ui.blue
import com.example.ripple.ui.blueDark
import com.example.ripple.ui.divider
import com.example.ripple.ui.ink
import com.example.ripple.ui.muted
import com.example.ripple.ui.page
import com.example.ripple.ui.paleBlue

@Composable
internal fun PermissionGateScreen(
    notificationsEnabled: Boolean,
    fullScreenAccessEnabled: Boolean,
    exactAlarmAccessEnabled: Boolean,
    notificationSettingsRequired: Boolean,
    onRequestNotifications: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenFullScreenSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
) {
    val step = when {
        !notificationsEnabled -> 1
        !exactAlarmAccessEnabled -> 2
        !fullScreenAccessEnabled -> 3
        else -> return
    }
    val icon: ImageVector = when (step) {
        1 -> Icons.Filled.NotificationsActive
        2 -> Icons.Filled.Alarm
        else -> Icons.Filled.Lock
    }
    val title = when (step) {
        1 -> "Allow notifications"
        2 -> "Allow precise reminders"
        else -> "Show reminders on lock screen"
    }
    val description = when (step) {
        1 -> if (notificationSettingsRequired) {
            "Turn on Ripple notifications in Android settings to receive reminders."
        } else {
            "Get a notification when it’s time for a drink."
        }
        2 -> "Allow Alarms & reminders so your check-ins arrive on time."
        else -> "Allow full-screen reminders to see check-ins over your lock screen."
    }
    val action = when (step) {
        1 -> if (notificationSettingsRequired) "Open notification settings" else "Enable notifications"
        2 -> "Open alarm settings"
        else -> "Open full-screen settings"
    }
    val onAction = when (step) {
        1 -> if (notificationSettingsRequired) onOpenNotificationSettings else onRequestNotifications
        2 -> onOpenExactAlarmSettings
        else -> onOpenFullScreenSettings
    }

    Box(
        Modifier.fillMaxSize().background(page).safeDrawingPadding().padding(horizontal = 28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(vertical = 24.dp),
        ) {
            Surface(
                modifier = Modifier.size(56.dp),
                shape = RoundedCornerShape(18.dp),
                color = paleBlue,
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = blueDark, modifier = Modifier.size(28.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Reminder setup · $step of 3",
                color = blueDark,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
            )
            Spacer(Modifier.height(10.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(3) { index ->
                    Box(
                        Modifier.weight(1f).height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(if (index < step) blue else divider),
                    )
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                title,
                color = ink,
                fontSize = 30.sp,
                lineHeight = 36.sp,
                fontWeight = FontWeight.Bold,
            )
            Spacer(Modifier.height(8.dp))
            Text(description, color = muted, fontSize = 16.sp, lineHeight = 24.sp)
            Spacer(Modifier.height(28.dp))
            Button(
                onClick = onAction,
                modifier = Modifier.fillMaxWidth().heightIn(min = 56.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = blue),
            ) {
                Text(action, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
