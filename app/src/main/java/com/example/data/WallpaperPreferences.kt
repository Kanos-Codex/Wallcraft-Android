package com.example.data

import android.content.Context
import android.content.SharedPreferences
import com.example.model.LiveSettings
import com.example.model.MediaType

class WallpaperPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("wallcraft_live_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_ACTIVE_PATH = "active_media_path"
        private const val KEY_ACTIVE_TYPE = "active_media_type"
        private const val KEY_IS_MUTED = "is_muted"
        private const val KEY_PLAYBACK_SPEED = "playback_speed"
        private const val KEY_SCALE_MODE = "scale_mode"
        private const val KEY_DOUBLE_TAP_ACTION = "double_tap_action"
        private const val KEY_LAST_HOME_WALLPAPER = "last_home_wallpaper"
        private const val KEY_LAST_LOCK_WALLPAPER = "last_lock_wallpaper"
    }

    var activeMediaPath: String?
        get() = prefs.getString(KEY_ACTIVE_PATH, null)
        set(value) = prefs.edit().putString(KEY_ACTIVE_PATH, value).apply()

    var activeMediaType: MediaType
        get() {
            val name = prefs.getString(KEY_ACTIVE_TYPE, MediaType.VIDEO.name) ?: MediaType.VIDEO.name
            return try {
                MediaType.valueOf(name)
            } catch (e: Exception) {
                MediaType.VIDEO
            }
        }
        set(value) = prefs.edit().putString(KEY_ACTIVE_TYPE, value.name).apply()

    var isMuted: Boolean
        get() = prefs.getBoolean(KEY_IS_MUTED, true)
        set(value) = prefs.edit().putBoolean(KEY_IS_MUTED, value).apply()

    var playbackSpeed: Float
        get() = prefs.getFloat(KEY_PLAYBACK_SPEED, 1.0f)
        set(value) = prefs.edit().putFloat(KEY_PLAYBACK_SPEED, value).apply()

    var scaleMode: String
        get() = prefs.getString(KEY_SCALE_MODE, "FILL") ?: "FILL"
        set(value) = prefs.edit().putString(KEY_SCALE_MODE, value).apply()

    var doubleTapAction: String
        get() = prefs.getString(KEY_DOUBLE_TAP_ACTION, "PAUSE") ?: "PAUSE"
        set(value) = prefs.edit().putString(KEY_DOUBLE_TAP_ACTION, value).apply()

    fun getLiveSettings(): LiveSettings {
        return LiveSettings(
            isMuted = isMuted,
            playbackSpeed = playbackSpeed,
            scaleMode = scaleMode,
            doubleTapAction = doubleTapAction
        )
    }

    fun saveLiveSettings(settings: LiveSettings) {
        prefs.edit()
            .putBoolean(KEY_IS_MUTED, settings.isMuted)
            .putFloat(KEY_PLAYBACK_SPEED, settings.playbackSpeed)
            .putString(KEY_SCALE_MODE, settings.scaleMode)
            .putString(KEY_DOUBLE_TAP_ACTION, settings.doubleTapAction)
            .apply()
    }
}
