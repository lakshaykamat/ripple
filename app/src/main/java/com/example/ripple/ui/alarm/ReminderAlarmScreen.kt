package com.example.ripple.ui.alarm

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val alarmBackground = Color(0xFF10283C)
private val alarmBlue = Color(0xFF76B9D2)
private val alarmText = Color(0xFFF4FAFD)
private val alarmMuted = Color(0xFFB8CBD6)

@Composable
internal fun ReminderAlarmScreen(isTestAlarm: Boolean, onSnooze: () -> Unit, onDismiss: () -> Unit) {
    Box(
        Modifier.fillMaxSize().background(alarmBackground),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            Modifier.padding(WindowInsets.safeDrawing.asPaddingValues()).padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Surface(shape = CircleShape, color = Color(0xFF1E425A), modifier = Modifier.size(96.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Filled.WaterDrop, contentDescription = null, tint = alarmBlue, modifier = Modifier.size(48.dp))
                }
            }
            Spacer(Modifier.height(36.dp))
            Text(
                if (isTestAlarm) "Test reminder" else "Time for a glass of water",
                color = alarmText,
                fontSize = 30.sp,
                lineHeight = 37.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center,
            )
            Text(
                if (isTestAlarm) "Your full-screen reminder is working." else "Take a moment to check in with yourself.",
                color = alarmMuted,
                fontSize = 16.sp,
                lineHeight = 23.sp,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 12.dp),
            )
            Spacer(Modifier.height(44.dp))
            Button(
                onClick = onDismiss,
                modifier = Modifier.fillMaxWidth().height(58.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = alarmBlue, contentColor = alarmBackground),
            ) {
                Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(10.dp))
                Text(if (isTestAlarm) "Close test" else "I’ll drink water", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            if (!isTestAlarm) {
                OutlinedButton(
                    onClick = onSnooze,
                    modifier = Modifier.fillMaxWidth().padding(top = 12.dp).height(54.dp),
                    shape = RoundedCornerShape(18.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = alarmText),
                ) {
                    Text("Snooze 15 minutes", fontSize = 15.sp, fontWeight = FontWeight.Medium)
                }
            }
        }
    }
}
