package com.example.ripple.notifications

import android.content.ContentProvider
import android.content.ContentValues
import android.content.res.AssetFileDescriptor
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.provider.OpenableColumns
import com.example.ripple.data.ReminderSound
import java.io.FileNotFoundException

/** Read-only access to the bundled reminder sounds for Android's notification player. */
class ReminderSoundProvider : ContentProvider() {
    override fun onCreate(): Boolean = true

    private fun soundFor(uri: Uri): ReminderSound {
        val parts = uri.pathSegments
        if (uri.authority != "${context?.packageName}.reminder-sounds" ||
            parts.size != 2 || parts[0] != "sounds"
        ) throw FileNotFoundException("Unknown sound")
        return ReminderSound.values().find { it.soundKey == parts[1] }
            ?: throw FileNotFoundException("Unknown sound")
    }

    override fun getType(uri: Uri): String {
        soundFor(uri)
        return "audio/wav"
    }

    override fun openAssetFile(uri: Uri, mode: String): AssetFileDescriptor {
        if (mode != "r") throw FileNotFoundException("Sounds are read-only")
        val sound = soundFor(uri)
        return context!!.resources.openRawResourceFd(sound.resourceId)
            ?: throw FileNotFoundException("Sound unavailable")
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?,
    ): Cursor {
        val sound = soundFor(uri)
        val columns = projection ?: arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE)
        val size = openAssetFile(uri, "r").use { it.length }
        return MatrixCursor(columns, 1).apply {
            addRow(columns.map {
                when (it) {
                    OpenableColumns.DISPLAY_NAME -> "${sound.label}.wav"
                    OpenableColumns.SIZE -> size
                    else -> null
                }
            })
        }
    }

    override fun insert(uri: Uri, values: ContentValues?): Uri? = throw UnsupportedOperationException()
    override fun update(uri: Uri, values: ContentValues?, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException()
    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int =
        throw UnsupportedOperationException()
}
