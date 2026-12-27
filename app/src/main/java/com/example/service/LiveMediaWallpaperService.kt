package com.example.service

import android.app.WallpaperManager
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Movie
import android.graphics.Paint
import android.graphics.Rect
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.service.wallpaper.WallpaperService
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.SurfaceHolder
import com.example.data.WallpaperPreferences
import com.example.model.MediaType
import com.example.util.PresetBitmapGenerator
import java.io.File
import java.io.FileInputStream
import kotlin.math.max

class LiveMediaWallpaperService : WallpaperService() {

    override fun onCreateEngine(): Engine {
        return MediaEngine()
    }

    inner class MediaEngine : WallpaperService.Engine() {

        private val prefs by lazy { WallpaperPreferences(this@LiveMediaWallpaperService) }
        private var mediaPlayer: MediaPlayer? = null
        private var isVisibleState = false
        private var movie: Movie? = null
        private var movieStart: Long = 0L
        private var fallbackBitmap: Bitmap? = null

        private val mainHandler = Handler(Looper.getMainLooper())
        private val frameRunnable = object : Runnable {
            override fun run() {
                drawFrame()
                if (isVisibleState && movie != null) {
                    mainHandler.postDelayed(this, 33) // ~30 fps
                }
            }
        }

        private val gestureDetector = GestureDetector(
            this@LiveMediaWallpaperService,
            object : GestureDetector.SimpleOnGestureListener() {
                override fun onDoubleTap(e: MotionEvent): Boolean {
                    handleDoubleTap()
                    return true
                }
            }
        )

        override fun onCreate(surfaceHolder: SurfaceHolder) {
            super.onCreate(surfaceHolder)
            setTouchEventsEnabled(true)
        }

        override fun onSurfaceCreated(holder: SurfaceHolder) {
            super.onSurfaceCreated(holder)
            startMediaPlayback(holder)
        }

        override fun onSurfaceChanged(holder: SurfaceHolder, format: Int, width: Int, height: Int) {
            super.onSurfaceChanged(holder, format, width, height)
            if (mediaPlayer == null && movie == null) {
                drawFallback(holder, width, height)
            }
        }

        override fun onVisibilityChanged(visible: Boolean) {
            super.onVisibilityChanged(visible)
            isVisibleState = visible
            if (visible) {
                mediaPlayer?.let { player ->
                    try {
                        if (!player.isPlaying) {
                            player.start()
                        }
                    } catch (e: Exception) {
                        surfaceHolder?.let { startMediaPlayback(it) }
                    }
                }
                if (movie != null) {
                    mainHandler.post(frameRunnable)
                }
            } else {
                mediaPlayer?.let { player ->
                    try {
                        if (player.isPlaying) {
                            player.pause()
                        }
                    } catch (e: Exception) {
                        // Ignore
                    }
                }
                mainHandler.removeCallbacks(frameRunnable)
            }
        }

        override fun onTouchEvent(event: MotionEvent) {
            super.onTouchEvent(event)
            gestureDetector.onTouchEvent(event)
        }

        private fun handleDoubleTap() {
            when (prefs.doubleTapAction) {
                "PAUSE" -> {
                    mediaPlayer?.let { player ->
                        try {
                            if (player.isPlaying) {
                                player.pause()
                            } else {
                                player.start()
                            }
                        } catch (e: Exception) {
                            // Ignore
                        }
                    }
                }
                "MUTE" -> {
                    mediaPlayer?.let { player ->
                        try {
                            val newMuted = !prefs.isMuted
                            prefs.isMuted = newMuted
                            val vol = if (newMuted) 0f else 1f
                            player.setVolume(vol, vol)
                        } catch (e: Exception) {
                            // Ignore
                        }
                    }
                }
                else -> {}
            }
        }

        private fun startMediaPlayback(holder: SurfaceHolder) {
            stopPlayback()

            val mediaPath = prefs.activeMediaPath
            val mediaType = prefs.activeMediaType

            if (mediaPath != null && File(mediaPath).exists()) {
                val file = File(mediaPath)
                if (mediaType == MediaType.VIDEO) {
                    startVideo(holder, file)
                    return
                } else if (mediaType == MediaType.GIF) {
                    startGif(holder, file)
                    return
                } else if (mediaType == MediaType.IMAGE) {
                    drawImageFile(holder, file)
                    return
                }
            }

            // Fallback preset
            drawFallback(holder, 1080, 1920)
        }

        private fun startVideo(holder: SurfaceHolder, file: File) {
            try {
                val player = MediaPlayer().apply {
                    setSurface(holder.surface)
                    setDataSource(file.absolutePath)
                    isLooping = true
                    val vol = if (prefs.isMuted) 0f else 1f
                    setVolume(vol, vol)

                    setOnPreparedListener { mp ->
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                            try {
                                val params = mp.playbackParams
                                params.speed = prefs.playbackSpeed.coerceIn(0.25f, 2.0f)
                                mp.playbackParams = params
                            } catch (e: Exception) {
                                // Ignore params error
                            }
                        }
                        if (isVisibleState) {
                            mp.start()
                        }
                    }

                    setOnErrorListener { _, _, _ ->
                        drawFallback(holder, 1080, 1920)
                        true
                    }

                    prepareAsync()
                }
                mediaPlayer = player
            } catch (e: Exception) {
                drawFallback(holder, 1080, 1920)
            }
        }

        private fun startGif(holder: SurfaceHolder, file: File) {
            try {
                FileInputStream(file).use { fis ->
                    movie = Movie.decodeStream(fis)
                }
                movieStart = SystemClock.uptimeMillis()
                if (isVisibleState) {
                    mainHandler.post(frameRunnable)
                }
            } catch (e: Exception) {
                drawFallback(holder, 1080, 1920)
            }
        }

        private fun drawFrame() {
            val curMovie = movie ?: return
            val holder = surfaceHolder ?: return
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val now = SystemClock.uptimeMillis()
                    val dur = if (curMovie.duration() == 0) 1000 else curMovie.duration()
                    val relTime = ((now - movieStart) % dur).toInt()
                    curMovie.setTime(relTime)

                    canvas.drawColor(Color.BLACK)
                    val movieWidth = max(1, curMovie.width())
                    val movieHeight = max(1, curMovie.height())

                    val scaleX = canvas.width.toFloat() / movieWidth
                    val scaleY = canvas.height.toFloat() / movieHeight
                    val scale = max(scaleX, scaleY)

                    canvas.save()
                    val dx = (canvas.width - movieWidth * scale) / 2f
                    val dy = (canvas.height - movieHeight * scale) / 2f
                    canvas.translate(dx, dy)
                    canvas.scale(scale, scale)
                    curMovie.draw(canvas, 0f, 0f)
                    canvas.restore()
                }
            } catch (e: Exception) {
                // Ignore canvas drawing issues
            } finally {
                canvas?.let {
                    try {
                        holder.unlockCanvasAndPost(it)
                    } catch (e: Exception) {
                        // Ignore
                    }
                }
            }
        }

        private fun drawImageFile(holder: SurfaceHolder, file: File) {
            try {
                val bitmap = BitmapFactory.decodeFile(file.absolutePath)
                if (bitmap != null) {
                    renderBitmapToSurface(holder, bitmap)
                    bitmap.recycle()
                } else {
                    drawFallback(holder, 1080, 1920)
                }
            } catch (e: Exception) {
                drawFallback(holder, 1080, 1920)
            }
        }

        private fun drawFallback(holder: SurfaceHolder, width: Int, height: Int) {
            try {
                if (fallbackBitmap == null) {
                    fallbackBitmap = PresetBitmapGenerator.generatePresetBitmap(
                        this@LiveMediaWallpaperService,
                        "cyber_city",
                        max(720, width),
                        max(1280, height)
                    )
                }
                fallbackBitmap?.let { renderBitmapToSurface(holder, it) }
            } catch (e: Exception) {
                // Ignore
            }
        }

        private fun renderBitmapToSurface(holder: SurfaceHolder, bitmap: Bitmap) {
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val srcRect = Rect(0, 0, bitmap.width, bitmap.height)
                    val dstRect = Rect(0, 0, canvas.width, canvas.height)

                    // Center-crop calculation
                    val srcRatio = bitmap.width.toFloat() / bitmap.height
                    val dstRatio = canvas.width.toFloat() / canvas.height

                    val cropSrc: Rect
                    if (srcRatio > dstRatio) {
                        val cropW = (bitmap.height * dstRatio).toInt()
                        val left = (bitmap.width - cropW) / 2
                        cropSrc = Rect(left, 0, left + cropW, bitmap.height)
                    } else {
                        val cropH = (bitmap.width / dstRatio).toInt()
                        val top = (bitmap.height - cropH) / 2
                        cropSrc = Rect(0, top, bitmap.width, top + cropH)
                    }

                    canvas.drawBitmap(bitmap, cropSrc, dstRect, Paint(Paint.FILTER_BITMAP_FLAG))
                }
            } catch (e: Exception) {
                // Ignore
            } finally {
                canvas?.let {
                    try {
                        holder.unlockCanvasAndPost(it)
                    } catch (e: Exception) {
                        // Ignore
                    }
                }
            }
        }

        private fun stopPlayback() {
            mediaPlayer?.let { player ->
                try {
                    player.stop()
                    player.release()
                } catch (e: Exception) {
                    // Ignore
                }
            }
            mediaPlayer = null
            movie = null
            mainHandler.removeCallbacks(frameRunnable)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            super.onSurfaceDestroyed(holder)
            stopPlayback()
        }

        override fun onDestroy() {
            super.onDestroy()
            stopPlayback()
            fallbackBitmap?.recycle()
            fallbackBitmap = null
        }
    }
}
