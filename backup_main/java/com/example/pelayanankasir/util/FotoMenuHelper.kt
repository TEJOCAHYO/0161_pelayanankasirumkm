package com.example.pelayanankasir.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import java.io.FileOutputStream

object FotoMenuHelper {

    fun simpanGambarKeLokal(context: Context, uri: Uri, prefix: String = "nota"): String? {
        return try {
            val inputStream = context.contentResolver.openInputStream(uri) ?: return null
            val originalBitmap = BitmapFactory.decodeStream(inputStream)
            inputStream.close()
            if (originalBitmap == null) return null

            // Kompresi ukuran gambar maksimal lebar 1024px (REQ-NF-PERF-01)
            val maxDim = 1024
            val ratio = minOf(
                maxDim.toFloat() / originalBitmap.width,
                maxDim.toFloat() / originalBitmap.height,
                1.0f
            )
            val targetWidth = (originalBitmap.width * ratio).toInt().coerceAtLeast(1)
            val targetHeight = (originalBitmap.height * ratio).toInt().coerceAtLeast(1)
            val resized = Bitmap.createScaledBitmap(originalBitmap, targetWidth, targetHeight, true)

            val folder = File(context.filesDir, "lampiran")
            if (!folder.exists()) folder.mkdirs()

            val fileName = "${prefix}_${System.currentTimeMillis()}.jpg"
            val destFile = File(folder, fileName)
            FileOutputStream(destFile).use { out ->
                resized.compress(Bitmap.CompressFormat.JPEG, 82, out)
            }
            destFile.absolutePath
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}