package com.example.ripple

import android.app.NotificationManager
import android.media.MediaPlayer
import android.provider.Settings
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.example.ripple.data.RipplePreferences
import com.example.ripple.data.ReminderSound
import com.example.ripple.notifications.ReminderNotifications
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReminderSoundProviderTest {
    @Test
    fun newReminderChannelUsesTheSelectedSoundUri() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val settings = ReminderNotifications.soundChannelSettingsIntent(context)
        val channelId = settings.getStringExtra(Settings.EXTRA_CHANNEL_ID)!!
        val channel = context.getSystemService(NotificationManager::class.java).getNotificationChannel(channelId)
        assertEquals(RipplePreferences(context).load().reminderSound.uri(context), channel.sound)
    }

    @Test
    fun everySoundCanBeOpenedAndDecodedThroughItsStableUri() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        ReminderSound.values().forEach { sound ->
            val expected = context.resources.openRawResource(sound.resourceId).use { it.readBytes() }
            val served = context.contentResolver.openInputStream(sound.uri(context))!!.use { it.readBytes() }
            assertArrayEquals(expected, served)

            val player = MediaPlayer()
            try {
                player.setDataSource(context, sound.uri(context))
                player.prepare()
                assertTrue(player.duration > 0)
            } finally {
                player.release()
            }
        }
    }
}
