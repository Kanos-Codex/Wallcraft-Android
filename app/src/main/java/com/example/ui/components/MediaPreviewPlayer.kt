package com.example.ui.components

import android.graphics.Bitmap
import android.media.MediaPlayer
import android.net.Uri
import android.view.TextureView
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.model.FilterSettings
import com.example.model.LiveSettings
import com.example.model.MediaItem
import com.example.model.MediaType
import com.example.util.BitmapFilterUtil
import com.example.util.MediaFileUtil
import com.example.util.PresetBitmapGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Composable
fun MediaPreviewPlayer(
    mediaItem: MediaItem,
    filterSettings: FilterSettings = FilterSettings(),
    liveSettings: LiveSettings = LiveSettings(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val contentScale = if (filterSettings.scaleMode == "FIT" || liveSettings.scaleMode == "FIT") {
        ContentScale.Fit
    } else {
        ContentScale.Crop
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black),
        contentAlignment = Alignment.Center
    ) {
        when (mediaItem.type) {
            MediaType.IMAGE -> {
                ImagePreview(
                    mediaItem = mediaItem,
                    filters = filterSettings,
                    contentScale = contentScale
                )
            }
            MediaType.GIF -> {
                GifPreview(
                    mediaItem = mediaItem,
                    contentScale = contentScale
                )
            }
            MediaType.VIDEO -> {
                VideoPreview(
                    mediaItem = mediaItem,
                    liveSettings = liveSettings
                )
            }
        }
    }
}

@Composable
private fun ImagePreview(
    mediaItem: MediaItem,
    filters: FilterSettings,
    contentScale: ContentScale
) {
    val context = LocalContext.current
    var baseBitmap by remember(mediaItem.uriString) { mutableStateOf<Bitmap?>(null) }
    var filteredBitmap by remember(baseBitmap, filters) { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(mediaItem) {
        withContext(Dispatchers.IO) {
            val bmp = if (mediaItem.isPreset && mediaItem.presetId != null) {
                PresetBitmapGenerator.generatePresetBitmap(context, mediaItem.presetId)
            } else {
                MediaFileUtil.loadBitmapFromUri(context, Uri.parse(mediaItem.uriString))
            }
            baseBitmap = bmp
        }
    }

    LaunchedEffect(baseBitmap, filters) {
        val src = baseBitmap ?: return@LaunchedEffect
        withContext(Dispatchers.Default) {
            filteredBitmap = BitmapFilterUtil.applyFilters(src, filters)
        }
    }

    val displayBitmap = filteredBitmap ?: baseBitmap
    if (displayBitmap != null) {
        Image(
            bitmap = displayBitmap.asImageBitmap(),
            contentDescription = mediaItem.title,
            modifier = Modifier.fillMaxSize(),
            contentScale = contentScale
        )
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Color(0xFF6366F1))
        }
    }
}

@Composable
private fun GifPreview(
    mediaItem: MediaItem,
    contentScale: ContentScale
) {
    val context = LocalContext.current
    val model = if (mediaItem.isPreset && mediaItem.presetId != null) {
        PresetBitmapGenerator.getOrGeneratePresetFile(context, mediaItem.presetId)
    } else {
        mediaItem.uriString
    }

    AsyncImage(
        model = ImageRequest.Builder(context)
            .data(model)
            .crossfade(true)
            .build(),
        contentDescription = mediaItem.title,
        modifier = Modifier.fillMaxSize(),
        contentScale = contentScale
    )
}

@Composable
private fun VideoPreview(
    mediaItem: MediaItem,
    liveSettings: LiveSettings
) {
    val context = LocalContext.current
    var isPlaying by remember { mutableStateOf(true) }
    var playerRef by remember { mutableStateOf<MediaPlayer?>(null) }

    AndroidView(
        factory = { ctx ->
            TextureView(ctx).apply {
                surfaceTextureListener = object : TextureView.SurfaceTextureListener {
                    override fun onSurfaceTextureAvailable(st: android.graphics.SurfaceTexture, w: Int, h: Int) {
                        try {
                            val player = MediaPlayer().apply {
                                setSurface(android.view.Surface(st))
                                if (mediaItem.isPreset && mediaItem.presetId != null) {
                                    val file = PresetBitmapGenerator.getOrGeneratePresetFile(context, mediaItem.presetId)
                                    setDataSource(file.absolutePath)
                                } else {
                                    setDataSource(ctx, Uri.parse(mediaItem.uriString))
                                }
                                isLooping = true
                                val vol = if (liveSettings.isMuted) 0f else 1f
                                setVolume(vol, vol)
                                setOnPreparedListener { mp ->
                                    mp.start()
                                    isPlaying = true
                                }
                                prepareAsync()
                            }
                            playerRef = player
                        } catch (e: Exception) {
                            // Fallback
                        }
                    }

                    override fun onSurfaceTextureSizeChanged(st: android.graphics.SurfaceTexture, w: Int, h: Int) {}
                    override fun onSurfaceTextureDestroyed(st: android.graphics.SurfaceTexture): Boolean {
                        playerRef?.release()
                        playerRef = null
                        return true
                    }
                    override fun onSurfaceTextureUpdated(st: android.graphics.SurfaceTexture) {}
                }
            }
        },
        modifier = Modifier.fillMaxSize()
    )

    DisposableEffect(Unit) {
        onDispose {
            playerRef?.release()
            playerRef = null
        }
    }
}
