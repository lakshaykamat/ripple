package com.example.ripple.ui

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.ripple.notifications.ReminderNotifications
import com.example.ripple.ui.theme.RippleTheme

class MainActivity : ComponentActivity() {
    private var resumeRevision by mutableIntStateOf(0)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RippleTheme(dynamicColor = false) {
                RippleApp(
                    resumeRevision = resumeRevision,
                )
            }
        }
    }

    override fun onResume() {
        super.onResume()
        resumeRevision++
        ReminderNotifications.updateNext(this)
    }
}
