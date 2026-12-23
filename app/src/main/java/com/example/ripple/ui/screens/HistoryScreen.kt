package com.example.ripple.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ripple.domain.DAILY_TARGET
import com.example.ripple.domain.WeeklyHistory
import com.example.ripple.ui.ScreenHeader
import com.example.ripple.ui.blue
import com.example.ripple.ui.blueDark
import com.example.ripple.ui.divider
import com.example.ripple.ui.ink
import com.example.ripple.ui.muted
import com.example.ripple.ui.paleBlue
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import java.time.DayOfWeek
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
internal fun HistoryScreen(
    summary: WeeklyHistory,
    onPreviousWeek: () -> Unit,
    onNextWeek: () -> Unit,
) {
    val today = LocalDate.now()
    val weekStart = summary.weekStart
    val weekEnd = summary.weekEnd
    val counts = summary.counts
    val currentWeekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    val dateFormatter = DateTimeFormatter.ofPattern("MMM d", Locale.getDefault())

    ScreenHeader("History")
    Spacer(Modifier.height(12.dp))
    Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth().heightIn(min = 56.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onPreviousWeek, modifier = Modifier.size(48.dp)) {
                Icon(Icons.Filled.ChevronLeft, "Previous week", tint = muted)
            }
            Text(
                "${weekStart.format(dateFormatter)} – ${weekEnd.format(dateFormatter)}",
                modifier = Modifier.weight(1f),
                color = ink,
                fontSize = 15.sp,
                textAlign = TextAlign.Center,
                fontWeight = FontWeight.Medium,
            )
            IconButton(
                onClick = onNextWeek,
                enabled = weekStart.isBefore(currentWeekStart),
                modifier = Modifier.size(48.dp),
            ) {
                Icon(
                    Icons.Filled.ChevronRight,
                    "Next week",
                    tint = if (weekStart.isBefore(currentWeekStart)) muted else divider,
                )
            }
        }
    }
    Spacer(Modifier.height(18.dp))
    HistoryChart(weekStart, counts)
    Spacer(Modifier.height(14.dp))
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        StatCard("Goal days", "${summary.goalDays} / ${summary.daysElapsed}", Modifier.weight(1f))
        StatCard("Current streak", "${summary.streak} ${if (summary.streak == 1) "day" else "days"}", Modifier.weight(1f))
    }
    Spacer(Modifier.height(24.dp))
    Text("Logged days", fontSize = 19.sp, fontWeight = FontWeight.SemiBold, color = ink)
    Spacer(Modifier.height(8.dp))

    val loggedDays = (0 until summary.daysElapsed)
        .map { weekStart.plusDays(it.toLong()) }
        .asReversed()
        .filter(counts::containsKey)
    if (loggedDays.isEmpty()) {
        Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Text("No check-ins in this week yet.", color = muted, modifier = Modifier.padding(18.dp))
        }
    } else {
        Surface(shape = RoundedCornerShape(18.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
            Column(Modifier.padding(horizontal = 16.dp)) {
                loggedDays.forEachIndexed { index, date ->
                    Row(Modifier.fillMaxWidth().defaultMinSize(minHeight = 54.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.size(10.dp).clip(CircleShape).background(blue))
                        Spacer(Modifier.width(12.dp))
                        Text(
                            if (date == today) "Today" else date.format(DateTimeFormatter.ofPattern("EEEE, MMM d", Locale.getDefault())),
                            color = ink,
                            fontSize = 14.sp,
                            modifier = Modifier.weight(1f),
                        )
                        val count = counts.getValue(date)
                        Text("$count ${if (count == 1) "drink" else "drinks"}", color = muted, fontSize = 14.sp)
                    }
                    if (index != loggedDays.lastIndex) HorizontalDivider(color = divider)
                }
            }
        }
    }
}

@Composable
private fun HistoryChart(weekStart: LocalDate, counts: Map<LocalDate, Int>) {
    val weekValues = (0..6).map { index -> (counts[weekStart.plusDays(index.toLong())] ?: 0).coerceAtMost(DAILY_TARGET) }
    val weekdays = listOf("M", "T", "W", "T", "F", "S", "S")
    Surface(shape = RoundedCornerShape(20.dp), color = Color.White, modifier = Modifier.fillMaxWidth()) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 18.dp)) {
            Text("Daily goal progress", fontSize = 15.sp, fontWeight = FontWeight.SemiBold, color = ink)
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(142.dp)
                    .padding(top = 14.dp)
                    .semantics {
                        contentDescription = weekValues.mapIndexed { index, value -> "${weekdays[index]}: $value of $DAILY_TARGET" }.joinToString()
                    },
            ) {
                val gap = 10.dp.toPx()
                val barWidth = (size.width - gap * 6) / 7
                val base = size.height
                val maxHeight = size.height * 0.92f
                weekValues.forEachIndexed { index, value ->
                    val x = index * (barWidth + gap)
                    val height = maxHeight * (value.toFloat() / DAILY_TARGET)
                    drawRoundRect(
                        Color(0xFFE4EDF2),
                        Offset(x, base - maxHeight),
                        Size(barWidth, maxHeight),
                        CornerRadius(8.dp.toPx()),
                    )
                    if (height > 0) {
                        drawRoundRect(
                            Brush.verticalGradient(listOf(Color(0xFF86C2D8), blueDark), startY = base - height, endY = base),
                            Offset(x, base - height),
                            Size(barWidth, height),
                            CornerRadius(8.dp.toPx()),
                        )
                    }
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                weekdays.forEach { day ->
                    Text(day, color = muted, fontSize = 12.sp, textAlign = TextAlign.Center, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun StatCard(title: String, value: String, modifier: Modifier = Modifier) {
    Surface(shape = RoundedCornerShape(18.dp), color = paleBlue, modifier = modifier) {
        Column(Modifier.padding(16.dp)) {
            Text(title, color = muted, fontSize = 13.sp)
            Text(value, color = ink, fontWeight = FontWeight.Bold, fontSize = 21.sp, modifier = Modifier.padding(top = 5.dp))
        }
    }
}
