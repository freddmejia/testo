package com.example.testo

import android.content.ContentResolver
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri

object ImageUtils {
    fun decodeBitmapFromUri(context: Context, uri: Uri, maxSize: Int = 1024): Bitmap? {
        val resolver: ContentResolver = context.contentResolver
        resolver.openInputStream(uri)?.use { input ->
            val original = BitmapFactory.decodeStream(input) ?: return null
            val w = original.width
            val h = original.height
            val scale = maxOf(1, maxOf(w, h) / maxSize)
            return if (scale > 1) {
                Bitmap.createScaledBitmap(original, w / scale, h / scale, true)
            } else original
        }
        return null
    }
}