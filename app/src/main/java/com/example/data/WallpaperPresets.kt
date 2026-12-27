package com.example.data

import com.example.model.MediaType
import com.example.model.PresetWallpaper

object WallpaperPresets {
    val presets = listOf(
        PresetWallpaper(
            id = "cyber_city",
            title = "Cyber Neon City",
            category = "Synthwave",
            type = MediaType.IMAGE,
            description = "Retro cyberpunk skyline with neon mountains and grid sunset",
            primaryColorHex = 0xFFF43F5E,
            secondaryColorHex = 0xFF8B5CF6
        ),
        PresetWallpaper(
            id = "aurora_sky",
            title = "Aurora Borealis",
            category = "Nature",
            type = MediaType.IMAGE,
            description = "Ethereal arctic green lights dancing over snowcapped alpine peaks",
            primaryColorHex = 0xFF10B981,
            secondaryColorHex = 0xFF06B6D4
        ),
        PresetWallpaper(
            id = "deep_cosmos",
            title = "Cosmic Nebula",
            category = "Aesthetic",
            type = MediaType.IMAGE,
            description = "Mystical deep space interstellar clouds with radiant starlight",
            primaryColorHex = 0xFF6366F1,
            secondaryColorHex = 0xFFEC4899
        ),
        PresetWallpaper(
            id = "chromatic_flow",
            title = "Chromatic Prism",
            category = "Abstract",
            type = MediaType.IMAGE,
            description = "Modern iridescent 3D fluid gradients with smooth chromatic waves",
            primaryColorHex = 0xFF38BDF8,
            secondaryColorHex = 0xFFF472B6
        ),
        PresetWallpaper(
            id = "solar_dune",
            title = "Golden Sahara",
            category = "Minimal",
            type = MediaType.IMAGE,
            description = "Peaceful twilight desert ridges with warm amber sand glow",
            primaryColorHex = 0xFFF59E0B,
            secondaryColorHex = 0xFF7C3AED
        ),
        PresetWallpaper(
            id = "matrix_rain",
            title = "Cyber Code Loop",
            category = "Animated",
            type = MediaType.GIF,
            description = "Futuristic cascading neon streams and digital glowing pulses",
            primaryColorHex = 0xFF10B981,
            secondaryColorHex = 0xFF047857
        ),
        PresetWallpaper(
            id = "synthwave_motion",
            title = "Neon Highway Motion",
            category = "Animated",
            type = MediaType.VIDEO,
            description = "Infinite synthwave wireframe highway cruising towards the retro horizon",
            primaryColorHex = 0xFFE11D48,
            secondaryColorHex = 0xFF4F46E5
        )
    )

    val categories = listOf("All", "Synthwave", "Nature", "Aesthetic", "Abstract", "Minimal", "Animated")
}
