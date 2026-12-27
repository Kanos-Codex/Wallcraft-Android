package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Animation
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.FileOpen
import androidx.compose.material.icons.filled.FormatPaint
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material.icons.filled.VolumeMute
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Wallpaper
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.FilterSettings
import com.example.model.LiveSettings
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.model.WallpaperTarget
import com.example.ui.components.MediaPreviewPlayer

@Composable
fun StudioScreen(
    mediaItem: MediaItem,
    filterSettings: FilterSettings,
    liveSettings: LiveSettings,
    isApplying: Boolean,
    onMediaSelected: (Uri) -> Unit,
    onUpdateFilters: (FilterSettings) -> Unit,
    onResetFilters: () -> Unit,
    onUpdateLiveSettings: (LiveSettings) -> Unit,
    onApplyWallpaper: (WallpaperTarget) -> Unit,
    onNavigateToPreview: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    // Media Pickers
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri -> uri?.let(onMediaSelected) }
    )

    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent(),
        onResult = { uri -> uri?.let(onMediaSelected) }
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("studio_screen")
    ) {
        // Source Media Selector Buttons
        Text(
            text = "Select Media Source",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            MediaSourceChip(
                icon = Icons.Default.Image,
                label = "Pick Photo",
                color = Color(0xFF6366F1),
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
            )

            MediaSourceChip(
                icon = Icons.Default.Animation,
                label = "Pick GIF",
                color = Color(0xFFEC4899),
                onClick = {
                    filePickerLauncher.launch("image/gif")
                }
            )

            MediaSourceChip(
                icon = Icons.Default.VideoLibrary,
                label = "Pick Video",
                color = Color(0xFF06B6D4),
                onClick = {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                }
            )

            MediaSourceChip(
                icon = Icons.Default.FileOpen,
                label = "Browse Files",
                color = Color(0xFFF59E0B),
                onClick = {
                    filePickerLauncher.launch("*/*")
                }
            )
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Main Media Preview Card
        Card(
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(24.dp))
        ) {
            Column(modifier = Modifier.padding(14.dp)) {
                // Header badge
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    when (mediaItem.type) {
                                        MediaType.VIDEO -> Color(0xFF06B6D4)
                                        MediaType.GIF -> Color(0xFFEC4899)
                                        MediaType.IMAGE -> Color(0xFF6366F1)
                                    }
                                )
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = mediaItem.type.name,
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = mediaItem.title,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = onNavigateToPreview,
                        modifier = Modifier
                            .height(34.dp)
                            .testTag("preview_mockup_button"),
                        contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
                    ) {
                        Text("Mockup", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                // Media player box
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(300.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.Black)
                ) {
                    MediaPreviewPlayer(
                        mediaItem = mediaItem,
                        filterSettings = filterSettings,
                        liveSettings = liveSettings,
                        modifier = Modifier.fillMaxSize()
                    )

                    if (isApplying) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.6f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text("Applying wallpaper...", color = Color.White, fontSize = 12.sp)
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(18.dp))

        // Wallpaper Application Actions
        Text(
            text = "Apply Wallpaper",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onBackground,
            fontWeight = FontWeight.Bold
        )
        Spacer(modifier = Modifier.height(10.dp))

        if (mediaItem.type == MediaType.IMAGE) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                ElevatedButton(
                    onClick = { onApplyWallpaper(WallpaperTarget.HOME_SCREEN) },
                    enabled = !isApplying,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("set_home_screen_btn"),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(Icons.Default.Wallpaper, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Home", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                ElevatedButton(
                    onClick = { onApplyWallpaper(WallpaperTarget.LOCK_SCREEN) },
                    enabled = !isApplying,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("set_lock_screen_btn"),
                    colors = ButtonDefaults.elevatedButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Lock", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }

                Button(
                    onClick = { onApplyWallpaper(WallpaperTarget.BOTH) },
                    enabled = !isApplying,
                    modifier = Modifier
                        .weight(1.2f)
                        .height(48.dp)
                        .testTag("set_both_screens_btn"),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Both", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            // Live wallpaper application button
            Button(
                onClick = { onApplyWallpaper(WallpaperTarget.BOTH) },
                enabled = !isApplying,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("set_live_wallpaper_btn"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary
                ),
                shape = RoundedCornerShape(14.dp)
            ) {
                Icon(Icons.Default.Movie, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.Start) {
                    Text("Set as Live Wallpaper", fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text("Choose Home Screen or Lock Screen", fontSize = 11.sp, color = Color.White.copy(alpha = 0.8f))
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))

        // Customization Panels
        if (mediaItem.type == MediaType.IMAGE) {
            ImageAdjustmentsPanel(
                filterSettings = filterSettings,
                onUpdateFilters = onUpdateFilters,
                onResetFilters = onResetFilters
            )
        } else {
            LivePlaybackSettingsPanel(
                liveSettings = liveSettings,
                onUpdateLiveSettings = onUpdateLiveSettings
            )
        }

        Spacer(modifier = Modifier.height(24.dp))
    }
}

@Composable
private fun MediaSourceChip(
    icon: ImageVector,
    label: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.5f)),
        modifier = Modifier.height(48.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(28.dp)
                    .background(color.copy(alpha = 0.2f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
private fun ImageAdjustmentsPanel(
    filterSettings: FilterSettings,
    onUpdateFilters: (FilterSettings) -> Unit,
    onResetFilters: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.Tune, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Image Adjustments",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
                IconButton(onClick = onResetFilters) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset adjustments", tint = Color.Gray)
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Brightness
            ControlSlider(
                label = "Brightness",
                value = filterSettings.brightness,
                range = -40f..40f,
                displayValue = "${filterSettings.brightness.toInt()}",
                onValueChange = { onUpdateFilters(filterSettings.copy(brightness = it)) }
            )

            // Contrast
            ControlSlider(
                label = "Contrast",
                value = filterSettings.contrast,
                range = 0.5f..1.8f,
                displayValue = String.format("%.2fx", filterSettings.contrast),
                onValueChange = { onUpdateFilters(filterSettings.copy(contrast = it)) }
            )

            // Saturation
            ControlSlider(
                label = "Saturation",
                value = filterSettings.saturation,
                range = 0.0f..2.0f,
                displayValue = String.format("%.2fx", filterSettings.saturation),
                onValueChange = { onUpdateFilters(filterSettings.copy(saturation = it)) }
            )

            // Blur Radius (Frosted Glass Effect)
            ControlSlider(
                label = "Blur (For Icon Legibility)",
                value = filterSettings.blurRadius,
                range = 0f..25f,
                displayValue = "${filterSettings.blurRadius.toInt()} px",
                onValueChange = { onUpdateFilters(filterSettings.copy(blurRadius = it)) }
            )

            // Darken Vignette
            ControlSlider(
                label = "Dark Vignette",
                value = filterSettings.darkenVignette,
                range = 0f..0.8f,
                displayValue = "${(filterSettings.darkenVignette * 100).toInt()}%",
                onValueChange = { onUpdateFilters(filterSettings.copy(darkenVignette = it)) }
            )
        }
    }
}

@Composable
private fun LivePlaybackSettingsPanel(
    liveSettings: LiveSettings,
    onUpdateLiveSettings: (LiveSettings) -> Unit
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Movie, contentDescription = null, tint = MaterialTheme.colorScheme.secondary)
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Live Wallpaper Settings",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Audio Mute toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (liveSettings.isMuted) Icons.Default.VolumeMute else Icons.Default.VolumeUp,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text("Audio Sound", fontWeight = FontWeight.SemiBold)
                        Text(
                            if (liveSettings.isMuted) "Muted (recommended for battery & quiet)" else "Audio enabled",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Switch(
                    checked = !liveSettings.isMuted,
                    onCheckedChange = { audioOn ->
                        onUpdateLiveSettings(liveSettings.copy(isMuted = !audioOn))
                    },
                    colors = SwitchDefaults.colors(checkedThumbColor = MaterialTheme.colorScheme.primary)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Playback speed chips
            Text("Playback Speed", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f).forEach { speed ->
                    FilterChip(
                        selected = liveSettings.playbackSpeed == speed,
                        onClick = { onUpdateLiveSettings(liveSettings.copy(playbackSpeed = speed)) },
                        label = { Text("${speed}x", fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Double tap gesture
            Text("Double-Tap on Screen Gesture", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("PAUSE" to "Pause/Play", "MUTE" to "Mute/Unmute", "NONE" to "None").forEach { (action, name) ->
                    FilterChip(
                        selected = liveSettings.doubleTapAction == action,
                        onClick = { onUpdateLiveSettings(liveSettings.copy(doubleTapAction = action)) },
                        label = { Text(name, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Battery efficiency card
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.6f)),
                shape = RoundedCornerShape(12.dp)
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.TouchApp, contentDescription = null, tint = Color(0xFF10B981), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Zero background drain: The wallpaper automatically halts processing when the screen turns off or another app is open.",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun ControlSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    displayValue: String,
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurface)
            Text(displayValue, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
        Slider(
            value = value,
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = MaterialTheme.colorScheme.primary,
                activeTrackColor = MaterialTheme.colorScheme.primary
            )
        )
    }
}
