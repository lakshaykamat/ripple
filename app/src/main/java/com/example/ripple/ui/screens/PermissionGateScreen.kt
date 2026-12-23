package com.example.ripple.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ripple.ui.blue
import com.example.ripple.ui.blueDark
import com.example.ripple.ui.ink
import com.example.ripple.ui.muted
import com.example.ripple.ui.page
import com.example.ripple.ui.paleBlue

@Composable
internal fun PermissionGateScreen(
    notificationsEnabled: Boolean,
    fullScreenAccessEnabled: Boolean,
    exactAlarmAccessEnabled: Boolean,
    onRequestNotifications: () -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onOpenFullScreenSettings: () -> Unit,
    onOpenExactAlarmSettings: () -> Unit,
) {
    Box(Modifier.fillMaxSize().background(page), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(shape = CircleShape, color = paleBlue, modifier = Modifier.size(82.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = blueDark, modifier = Modifier.size(38.dp))
                }
            }
            Spacer(Modifier.height(24.dp))
            Text(
                "Enable reminder permissions to continue",
                color = ink,
                fontSize = 23.sp,
                lineHeight = 29.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                "Ripple needs notifications, exact reminder timing, and full-screen access before you can use the app. You can change these permissions in Android settings later.",
                color = muted,
                fontSize = 15.sp,
                lineHeight = 22.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 10.dp),
            )

            if (!notificationsEnabled) {
                Spacer(Modifier.height(24.dp))
                Button(
                    onClick = onRequestNotifications,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = blue),
                ) {
                    Icon(Icons.Filled.NotificationsActive, contentDescription = null)
                    Text("Enable notifications", modifier = Modifier.padding(start = 9.dp), fontWeight = FontWeight.SemiBold)
                }
                TextButton(onClick = onOpenNotificationSettings) {
                    Text("Open notification settings", color = blueDark)
                }
            }
            if (!exactAlarmAccessEnabled) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onOpenExactAlarmSettings,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = blue),
                ) {
                    Text("Allow exact reminder timing", fontWeight = FontWeight.SemiBold)
                }
            }
            if (!fullScreenAccessEnabled) {
                Spacer(Modifier.height(12.dp))
                Button(
                    onClick = onOpenFullScreenSettings,
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = if (notificationsEnabled) blue else Color(0xFF28566F)),
                ) {
                    Text("Allow full-screen reminders", fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}
