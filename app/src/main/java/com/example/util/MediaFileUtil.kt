package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.webkit.MimeTypeMap
import com.example.model.MediaItem
import com.example.model.MediaType
import java.io.File
import java.io.FileOutputStream
import java.io.InputStream

object MediaFileUtil {

    const val LIVE_WALLPAPER_FILE_NAME = "current_live_media"

    fun detectMediaType(context: Context, uri: Uri): MediaType {
        val cr = context.contentResolver
        val type = cr.getType(uri)
        if (type != null) {
            if (type.startsWith("video/")) return MediaType.VIDEO
            if (type.equals("image/gif", ignoreCase = true)) return MediaType.GIF
            if (type.startsWith("image/")) return MediaType.IMAGE
        }

        val path = uri.path ?: ""
        val extension = MimeTypeMap.getFileExtensionFromUrl(path).lowercase()
        return when (extension) {
            "mp4", "mkv", "webm", "mov", "3gp" -> MediaType.VIDEO
            "gif" -> MediaType.GIF
            else -> MediaType.IMAGE
        }
    }

    fun copyUriToInternalStorage(context: Context, uri: Uri, targetFileName: String): File {
        val extension = getExtension(context, uri)
        val file = File(context.filesDir, "$targetFileName.$extension")
        context.contentResolver.openInputStream(uri)?.use { input ->
            FileOutputStream(file).use { output ->
                input.copyTo(output)
            }
        }
        return file
    }

    fun getExtension(context: Context, uri: Uri): String {
        val cr = context.contentResolver
        val type = cr.getType(uri)
        if (type != null) {
            val ext = MimeTypeMap.getSingleton().getExtensionFromMimeType(type)
            if (!ext.isNullOrEmpty()) return ext
        }
        val path = uri.toString()
        val lastDot = path.lastIndexOf('.')
        if (lastDot != -1 && lastDot < path.length - 1) {
            val ext = path.substring(lastDot + 1).take(4).lowercase()
            if (ext in listOf("jpg", "jpeg", "png", "webp", "gif", "mp4", "webm", "mkv")) {
                return ext
            }
        }
        return "dat"
    }

    fun parseMediaItem(context: Context, uri: Uri): MediaItem {
        val type = detectMediaType(context, uri)
        var title = "Custom Wallpaper"
        var duration = 0L
        var width = 1080
        var height = 1920

        try {
            if (type == MediaType.VIDEO) {
                val retriever = MediaMetadataRetriever()
                retriever.setDataSource(context, uri)
                duration = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
                val w = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)?.toIntOrNull()
                val h = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)?.toIntOrNull()
                if (w != null && h != null) {
                    width = w
                    height = h
                }
                title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                    ?: uri.lastPathSegment ?: "Video Wallpaper"
                retriever.release()
            } else {
                // Decode bounds for image/gif
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeStream(stream, null, options)
                    if (options.outWidth > 0 && options.outHeight > 0) {
                        width = options.outWidth
                        height = options.outHeight
                    }
                }
                title = uri.lastPathSegment ?: if (type == MediaType.GIF) "GIF Wallpaper" else "Photo Wallpaper"
            }
        } catch (e: Exception) {
            // Graceful fallback
        }

        return MediaItem(
            uriString = uri.toString(),
            title = title,
            type = type,
            durationMs = duration,
            width = width,
            height = height
        )
    }

    fun loadBitmapFromUri(context: Context, uri: Uri): Bitmap? {
        return try {
            context.contentResolver.openInputStream(uri)?.use { inputStream ->
                BitmapFactory.decodeStream(inputStream)
            }
        } catch (e: Exception) {
            null
        }
    }
}
