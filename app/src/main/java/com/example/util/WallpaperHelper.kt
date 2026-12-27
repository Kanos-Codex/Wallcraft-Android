package com.example.util

import android.app.WallpaperManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import com.example.data.WallpaperPreferences
import com.example.data.db.AppDatabase
import com.example.data.db.WallpaperHistoryEntity
import com.example.model.FilterSettings
import com.example.model.LiveSettings
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.model.WallpaperTarget
import com.example.service.LiveMediaWallpaperService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

object WallpaperHelper {

    suspend fun applyStaticWallpaper(
        context: Context,
        rawBitmap: Bitmap,
        filters: FilterSettings,
        target: WallpaperTarget,
        title: String,
        sourceUri: String
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val processedBitmap = BitmapFilterUtil.applyFilters(rawBitmap, filters)
            val wallpaperManager = WallpaperManager.getInstance(context)

            val flags = when (target) {
                WallpaperTarget.HOME_SCREEN -> WallpaperManager.FLAG_SYSTEM
                WallpaperTarget.LOCK_SCREEN -> WallpaperManager.FLAG_LOCK
                WallpaperTarget.BOTH -> WallpaperManager.FLAG_SYSTEM or WallpaperManager.FLAG_LOCK
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
                wallpaperManager.setBitmap(processedBitmap, null, true, flags)
            } else {
                wallpaperManager.setBitmap(processedBitmap)
            }

            // Save to Room history
            val db = AppDatabase.getDatabase(context)
            db.wallpaperHistoryDao().insert(
                WallpaperHistoryEntity(
                    title = title,
                    mediaType = MediaType.IMAGE.name,
                    uriString = sourceUri,
                    targetScreen = target.name,
                    appliedAt = System.currentTimeMillis()
                )
            )

            vibrateSuccess(context)
            Result.success("Wallpaper applied successfully to ${target.label}!")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun applyLiveWallpaper(
        context: Context,
        mediaItem: MediaItem,
        liveSettings: LiveSettings
    ): Result<String> = withContext(Dispatchers.IO) {
        try {
            val prefs = WallpaperPreferences(context)
            prefs.saveLiveSettings(liveSettings)
            prefs.activeMediaType = mediaItem.type

            var destFile: File
            if (mediaItem.isPreset && mediaItem.presetId != null) {
                destFile = PresetBitmapGenerator.getOrGeneratePresetFile(context, mediaItem.presetId)
                prefs.activeMediaPath = destFile.absolutePath
            } else {
                val uri = Uri.parse(mediaItem.uriString)
                destFile = MediaFileUtil.copyUriToInternalStorage(context, uri, MediaFileUtil.LIVE_WALLPAPER_FILE_NAME)
                prefs.activeMediaPath = destFile.absolutePath
            }

            // Save to Room database
            val db = AppDatabase.getDatabase(context)
            db.wallpaperHistoryDao().insert(
                WallpaperHistoryEntity(
                    title = mediaItem.title,
                    mediaType = mediaItem.type.name,
                    uriString = mediaItem.uriString,
                    targetScreen = WallpaperTarget.BOTH.name,
                    appliedAt = System.currentTimeMillis()
                )
            )

            // Launch Live Wallpaper preview
            withContext(Dispatchers.Main) {
                launchLiveWallpaperIntent(context)
            }

            vibrateSuccess(context)
            Result.success("Opening Live Wallpaper screen. Tap 'Set Wallpaper' to choose Home Screen or Lock Screen!")
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun launchLiveWallpaperIntent(context: Context) {
        try {
            val intent = Intent(WallpaperManager.ACTION_CHANGE_LIVE_WALLPAPER).apply {
                putExtra(
                    WallpaperManager.EXTRA_LIVE_WALLPAPER_COMPONENT,
                    ComponentName(context, LiveMediaWallpaperService::class.java)
                )
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Fallback to general live wallpaper chooser
            try {
                val fallbackIntent = Intent(WallpaperManager.ACTION_LIVE_WALLPAPER_CHOOSER).apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(fallbackIntent)
            } catch (ex: Exception) {
                // Ignore if cannot launch chooser
            }
        }
    }

    private fun vibrateSuccess(context: Context) {
        try {
            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
            if (vibrator?.hasVibrator() == true) {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
                } else {
                    @Suppress("DEPRECATION")
                    vibrator.vibrate(50)
                }
            }
        } catch (e: Exception) {
            // Ignore vibration failure
        }
    }
}
