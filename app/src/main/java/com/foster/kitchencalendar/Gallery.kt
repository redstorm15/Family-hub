package com.foster.kitchencalendar

import android.app.Activity
import android.content.ContentValues
import android.graphics.Bitmap
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Saves a picture into the tablet's photo gallery, in an album called "Family Hub".
 * Uses MediaStore, so no storage permission is needed (Android 10+).
 */
object Gallery {
    const val ALBUM = "Family Hub"

    /** Saves on a background thread and shows a friendly toast when it's done. */
    fun saveAsync(activity: Activity, bmp: Bitmap, prefix: String) {
        Toast.makeText(activity, "Saving…", Toast.LENGTH_SHORT).show()
        Thread {
            val ok = save(activity, bmp, prefix)
            activity.runOnUiThread {
                Toast.makeText(activity,
                    if (ok) "📸 Saved to Photos › $ALBUM" else "Couldn't save the picture",
                    Toast.LENGTH_LONG).show()
            }
        }.start()
    }

    fun save(activity: Activity, bmp: Bitmap, prefix: String): Boolean {
        val stamp = SimpleDateFormat("yyyy-MM-dd HH.mm.ss", Locale.US).format(Date())
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "$prefix $stamp.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(MediaStore.Images.Media.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/" + ALBUM)
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val resolver = activity.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values) ?: return false
        return try {
            val stream = resolver.openOutputStream(uri) ?: throw IllegalStateException("no stream")
            stream.use { bmp.compress(Bitmap.CompressFormat.PNG, 100, it) }
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            true
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            false
        }
    }
}
