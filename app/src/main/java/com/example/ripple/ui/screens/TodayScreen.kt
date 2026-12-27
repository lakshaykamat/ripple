package com.example.ripple.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ripple.data.ReminderPreferences
import com.example.ripple.domain.DAILY_TARGET
import com.example.ripple.domain.ReminderSchedule
import com.example.ripple.ui.blue
import com.example.ripple.ui.blueDark
import com.example.ripple.ui.divider
import com.example.ripple.ui.ink
import com.example.ripple.ui.muted
import com.example.ripple.ui.paleBlue
import java.time.LocalDateTime
import java.util.Locale
import kotlinx.coroutines.delay

@Composable
internal fun RemindersOffScreen(onEnable: () -> Unit) {
    Column(
        Modifier
            .widthIn(max = 440.dp)
            .fillMaxWidth()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Surface(shape = CircleShape, color = paleBlue, modifier = Modifier.size(82.dp)) {
            Box(contentAlignment = Alignment.Center) {
                Icon(Icons.Filled.LocalDrink, contentDescription = null, tint = blueDark, modifier = Modifier.size(36.dp))
            }
        }
        Spacer(Modifier.height(22.dp))
        Text("Your reminders are off", color = ink, fontSize = 23.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Text(
            "Turn them on to get gentle check-ins throughout the day.",
            color = muted,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 8.dp),
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onEnable,
            modifier = Modifier.fillMaxWidth().heightIn(min = 54.dp),
            shape = RoundedCornerShape(18.dp),
            colors = ButtonDefaults.buttonColors(containerColor = blue),
        ) {
            Icon(Icons.Filled.NotificationsActive, contentDescription = null)
            Spacer(Modifier.width(9.dp))
            Text("Enable reminders", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
internal fun TodayScreen(
    count: Int,
    config: ReminderPreferences,
    onLogDrink: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    Row(Modifier.fillMaxWidth().padding(top = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        NextCheckInCountdown(config = config, modifier = Modifier.weight(1f))
        IconButton(onClick = onOpenSettings, modifier = Modifier.size(48.dp)) {
            Icon(Icons.Filled.Settings, contentDescription = "Open settings", tint = muted)
        }
    }

    Spacer(Modifier.height(18.dp))
    Surface(
        shape = RoundedCornerShape(28.dp),
        color = Color.White,
        tonalElevation = 1.dp,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 22.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(Modifier.fillMaxWidth().height(260.dp), contentAlignment = Alignment.Center) {
                WaterProgress(count)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("$count", fontSize = 42.sp, fontWeight = FontWeight.Bold, color = ink)
                    Text(if (count == 1) "drink logged" else "drinks logged", color = blueDark, fontSize = 15.sp)
                    Text("daily goal: $DAILY_TARGET", color = muted, fontSize = 14.sp, modifier = Modifier.padding(top = 3.dp))
                }
            }
            Text(
                if (count >= DAILY_TARGET) "Daily goal reached" else "${(count * 100 / DAILY_TARGET).coerceAtMost(100)}% of your daily goal",
                color = muted,
                fontSize = 14.sp,
                modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
            )
            Button(
                onClick = onLogDrink,
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp),
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(containerColor = blue),
            ) {
                Icon(Icons.Filled.WaterDrop, contentDescription = null, modifier = Modifier.size(19.dp))
                Spacer(Modifier.width(9.dp))
                Text("Log a drink", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
        }
    }

    Spacer(Modifier.height(22.dp))
    Text("Your day", fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = ink)
    Spacer(Modifier.height(10.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        repeat(DAILY_TARGET) { index ->
            Box(
                Modifier
                    .weight(1f)
                    .height(10.dp)
                    .clip(CircleShape)
                    .background(if (index < count) blue else divider)
                    .semantics { contentDescription = "Goal step ${index + 1}: ${if (index < count) "complete" else "remaining"}" },
            )
        }
    }
    Text("$count of $DAILY_TARGET logged today", color = muted, fontSize = 14.sp, modifier = Modifier.padding(top = 8.dp))
}

@Composable
internal fun NextCheckInCountdown(config: ReminderPreferences, modifier: Modifier = Modifier) {
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    LaunchedEffect(config.startMinute, config.endMinute, config.intervalMinutes, config.activeDays, config.snoozedUntil) {
        while (true) {
            nowMillis = System.currentTimeMillis()
            delay(1_000L)
        }
    }

    val now = LocalDateTime.ofInstant(java.time.Instant.ofEpochMilli(nowMillis), java.time.ZoneId.systemDefault())
    val nextMillis = if (config.snoozedUntil > nowMillis) {
        config.snoozedUntil
    } else {
        ReminderSchedule.nextReminder(config.startMinute, config.endMinute, config.intervalMinutes, now, config.activeDays)
            .atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
    val secondsRemaining = ((nextMillis - nowMillis + 999L) / 1_000L).coerceAtLeast(0L)
    val hours = secondsRemaining / 3_600L
    val minutes = (secondsRemaining % 3_600L) / 60L
    val seconds = secondsRemaining % 60L
    val countdown = String.format(Locale.getDefault(), "%02d:%02d:%02d", hours, minutes, seconds)

    Column(modifier, verticalArrangement = Arrangement.Center) {
        Text("Next check-in", color = muted, fontSize = 13.sp, fontWeight = FontWeight.Medium)
        Text(
            countdown,
            color = ink,
            fontSize = 26.sp,
            lineHeight = 32.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 0.5.sp,
            modifier = Modifier.padding(top = 2.dp).semantics {
                contentDescription = "Next check-in in $hours hours, $minutes minutes, $seconds seconds"
            },
        )
    }
}

@Composable
internal fun WaterProgress(count: Int) {
    val progress = (count.toFloat() / DAILY_TARGET).coerceIn(0f, 1f)
    Canvas(
        Modifier
            .size(248.dp)
            .semantics { contentDescription = "$count of $DAILY_TARGET drinks logged today" },
    ) {
        val stroke = 14.dp.toPx()
        val diameter = size.minDimension - stroke
        val left = stroke / 2
        drawArc(Color(0xFFE3EBF0), -90f, 360f, false, Offset(left, left), Size(diameter, diameter), style = Stroke(stroke, cap = StrokeCap.Round))
        drawArc(Brush.linearGradient(listOf(Color(0xFF77B7D1), blueDark)), -90f, progress * 360f, false, Offset(left, left), Size(diameter, diameter), style = Stroke(stroke, cap = StrokeCap.Round))
    }
}
