package com.example.ripple.ui

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color

internal val ink = Color(0xFF14263B)
internal val blue = Color(0xFF39759A)
internal val blueDark = Color(0xFF28566F)
internal val paleBlue = Color(0xFFE5F1F7)
internal val muted = Color(0xFF536777)
internal val divider = Color(0xFFD5E0E7)
internal val page = Color(0xFFF7FAFC)
@Composable
internal fun ScreenHeader(title: String) {
    Text(title, fontSize = 25.sp, fontWeight = FontWeight.Bold, color = ink, modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 14.dp))
}
