package com.example.model

enum class MediaType {
    IMAGE,
    GIF,
    VIDEO
}

enum class WallpaperTarget(val label: String) {
    HOME_SCREEN("Home Screen"),
    LOCK_SCREEN("Lock Screen"),
    BOTH("Home & Lock Screen")
}

data class FilterSettings(
    val brightness: Float = 0f, // -50 to 50
    val contrast: Float = 1.0f, // 0.5 to 1.8
    val saturation: Float = 1.0f, // 0.0 to 2.0
    val blurRadius: Float = 0f, // 0 to 25
    val darkenVignette: Float = 0f, // 0 to 0.8
    val scaleMode: String = "FILL" // FILL or FIT
)

data class LiveSettings(
    val isMuted: Boolean = true,
    val playbackSpeed: Float = 1.0f,
    val scaleMode: String = "FILL", // FILL or FIT
    val doubleTapAction: String = "PAUSE" // PAUSE, MUTE, NONE
)

data class MediaItem(
    val uriString: String,
    val title: String,
    val type: MediaType,
    val durationMs: Long = 0L,
    val width: Int = 1080,
    val height: Int = 1920,
    val isPreset: Boolean = false,
    val presetId: String? = null
)

data class PresetWallpaper(
    val id: String,
    val title: String,
    val category: String,
    val type: MediaType,
    val description: String,
    val primaryColorHex: Long = 0xFF6366F1,
    val secondaryColorHex: Long = 0xFF06B6D4
)
