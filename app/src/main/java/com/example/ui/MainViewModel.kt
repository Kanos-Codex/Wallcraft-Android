package com.example.ui

import android.app.Application
import android.content.Context
import android.graphics.Bitmap
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.WallpaperPreferences
import com.example.data.WallpaperPresets
import com.example.data.db.AppDatabase
import com.example.data.db.WallpaperHistoryEntity
import com.example.model.FilterSettings
import com.example.model.LiveSettings
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.model.PresetWallpaper
import com.example.model.WallpaperTarget
import com.example.util.MediaFileUtil
import com.example.util.PresetBitmapGenerator
import com.example.util.WallpaperHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val prefs = WallpaperPreferences(application)

    // Initial default preset
    private val defaultPreset = WallpaperPresets.presets[0]
    private val defaultMedia = MediaItem(
        uriString = "preset://${defaultPreset.id}",
        title = defaultPreset.title,
        type = defaultPreset.type,
        isPreset = true,
        presetId = defaultPreset.id
    )

    private val _selectedMedia = MutableStateFlow<MediaItem>(defaultMedia)
    val selectedMedia: StateFlow<MediaItem> = _selectedMedia.asStateFlow()

    private val _filterSettings = MutableStateFlow(FilterSettings())
    val filterSettings: StateFlow<FilterSettings> = _filterSettings.asStateFlow()

    private val _liveSettings = MutableStateFlow(prefs.getLiveSettings())
    val liveSettings: StateFlow<LiveSettings> = _liveSettings.asStateFlow()

    private val _previewTarget = MutableStateFlow(WallpaperTarget.LOCK_SCREEN)
    val previewTarget: StateFlow<WallpaperTarget> = _previewTarget.asStateFlow()

    private val _isApplying = MutableStateFlow(false)
    val isApplying: StateFlow<Boolean> = _isApplying.asStateFlow()

    private val _statusMessage = MutableStateFlow<String?>(null)
    val statusMessage: StateFlow<String?> = _statusMessage.asStateFlow()

    val historyList: StateFlow<List<WallpaperHistoryEntity>> = db.wallpaperHistoryDao()
        .getAllHistory()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoritesList: StateFlow<List<WallpaperHistoryEntity>> = db.wallpaperHistoryDao()
        .getFavorites()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun selectMedia(item: MediaItem) {
        _selectedMedia.value = item
        resetFilters()
    }

    fun loadMediaUri(context: Context, uri: Uri) {
        viewModelScope.launch {
            _isApplying.value = true
            try {
                val item = withContext(Dispatchers.IO) {
                    MediaFileUtil.parseMediaItem(context, uri)
                }
                _selectedMedia.value = item
                resetFilters()
                _statusMessage.value = "Loaded ${item.type.name.lowercase()}: ${item.title}"
            } catch (e: Exception) {
                _statusMessage.value = "Failed to load media: ${e.localizedMessage}"
            } finally {
                _isApplying.value = false
            }
        }
    }

    fun selectPreset(preset: PresetWallpaper) {
        _selectedMedia.value = MediaItem(
            uriString = "preset://${preset.id}",
            title = preset.title,
            type = preset.type,
            isPreset = true,
            presetId = preset.id
        )
        resetFilters()
        _statusMessage.value = "Selected preset: ${preset.title}"
    }

    fun updateFilters(newFilters: FilterSettings) {
        _filterSettings.value = newFilters
    }

    fun resetFilters() {
        _filterSettings.value = FilterSettings()
    }

    fun updateLiveSettings(newSettings: LiveSettings) {
        _liveSettings.value = newSettings
        prefs.saveLiveSettings(newSettings)
    }

    fun setPreviewTarget(target: WallpaperTarget) {
        _previewTarget.value = target
    }

    fun applyWallpaper(context: Context, target: WallpaperTarget) {
        val currentMedia = _selectedMedia.value
        viewModelScope.launch {
            _isApplying.value = true
            try {
                if (currentMedia.type == MediaType.IMAGE) {
                    // Static image apply
                    val rawBitmap = withContext(Dispatchers.IO) {
                        if (currentMedia.isPreset && currentMedia.presetId != null) {
                            PresetBitmapGenerator.generatePresetBitmap(context, currentMedia.presetId)
                        } else {
                            MediaFileUtil.loadBitmapFromUri(context, Uri.parse(currentMedia.uriString))
                        }
                    }

                    if (rawBitmap != null) {
                        val result = WallpaperHelper.applyStaticWallpaper(
                            context = context,
                            rawBitmap = rawBitmap,
                            filters = _filterSettings.value,
                            target = target,
                            title = currentMedia.title,
                            sourceUri = currentMedia.uriString
                        )
                        result.onSuccess { msg ->
                            _statusMessage.value = msg
                        }.onFailure { err ->
                            _statusMessage.value = "Failed: ${err.localizedMessage}"
                        }
                    } else {
                        _statusMessage.value = "Could not decode image to apply wallpaper."
                    }
                } else {
                    // GIF or Video -> Live Wallpaper
                    val result = WallpaperHelper.applyLiveWallpaper(
                        context = context,
                        mediaItem = currentMedia,
                        liveSettings = _liveSettings.value
                    )
                    result.onSuccess { msg ->
                        _statusMessage.value = msg
                    }.onFailure { err ->
                        _statusMessage.value = "Failed: ${err.localizedMessage}"
                    }
                }
            } catch (e: Exception) {
                _statusMessage.value = "Error: ${e.localizedMessage}"
            } finally {
                _isApplying.value = false
            }
        }
    }

    fun toggleFavorite(item: WallpaperHistoryEntity) {
        viewModelScope.launch {
            db.wallpaperHistoryDao().update(item.copy(isFavorite = !item.isFavorite))
        }
    }

    fun deleteHistoryItem(id: Long) {
        viewModelScope.launch {
            db.wallpaperHistoryDao().deleteById(id)
        }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            db.wallpaperHistoryDao().clearAll()
        }
    }

    fun clearStatusMessage() {
        _statusMessage.value = null
    }
}
