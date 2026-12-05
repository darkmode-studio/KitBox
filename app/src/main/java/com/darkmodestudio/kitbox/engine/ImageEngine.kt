package com.darkmodestudio.kitbox.engine

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.exifinterface.media.ExifInterface
import java.io.File

enum class ImageTargetFormat(val label: String, val mime: String, val ext: String, val compressFormat: Bitmap.CompressFormat) {
    JPEG("JPG", "image/jpeg", "jpg", Bitmap.CompressFormat.JPEG),
    PNG("PNG", "image/png", "png", Bitmap.CompressFormat.PNG),
    WEBP("WEBP", "image/webp", "webp", Bitmap.CompressFormat.WEBP_LOSSY)
}

object ImageEngine {
    fun processImage(
        context: Context,
        uri: Uri,
        maxWidth: Int?,
        quality: Int,
        format: ImageTargetFormat,
        stripExif: Boolean,
        outName: String
    ): Result<Uri> = runCatching {
        val original = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: error("Could not decode image")

        val scaled = if (maxWidth != null && maxWidth > 0 && original.width > maxWidth) {
            val ratio = maxWidth.toFloat() / original.width.toFloat()
            val targetH = (original.height * ratio).toInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(original, maxWidth, targetH, true).also {
                if (it !== original) original.recycle()
            }
        } else {
            original
        }

        val tempOut = File(context.cacheDir, "img_proc.${format.ext}")
        tempOut.outputStream().use { os ->
            scaled.compress(format.compressFormat, quality.coerceIn(10, 100), os)
        }
        scaled.recycle()

        if (stripExif && format == ImageTargetFormat.JPEG) {
            val exif = ExifInterface(tempOut.absolutePath)
            listOf(
                ExifInterface.TAG_GPS_LATITUDE,
                ExifInterface.TAG_GPS_LONGITUDE,
                ExifInterface.TAG_MAKE,
                ExifInterface.TAG_MODEL,
                ExifInterface.TAG_DATETIME
            ).forEach { exif.setAttribute(it, null) }
            exif.saveAttributes()
        }

        val saved = ExportManager.saveToDownloads(context, outName, format.mime) { os ->
            tempOut.inputStream().use { it.copyTo(os) }
        }.getOrThrow()
        tempOut.delete()
        saved
    }
}
