package com.smile.beggary.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

/**
 * 🗜️ BRD MFR-21: Smart Image Compressor
 * Reduces file size for efficient 2G/3G synchronization while maintaining audit quality.
 */
object ImageUtils {
    fun compressImage(context: Context, uri: Uri): Uri {
        val inputStream = context.contentResolver.openInputStream(uri)
        val originalBitmap = BitmapFactory.decodeStream(inputStream)
        
        // 📉 50% Reduction (Audit Quality preserved)
        val compressedFile = File(context.cacheDir, "COMPRESSED_${System.currentTimeMillis()}.jpg")
        val out = FileOutputStream(compressedFile)
        originalBitmap.compress(Bitmap.CompressFormat.JPEG, 70, out)
        out.flush()
        out.close()
        
        return Uri.fromFile(compressedFile)
    }
}
