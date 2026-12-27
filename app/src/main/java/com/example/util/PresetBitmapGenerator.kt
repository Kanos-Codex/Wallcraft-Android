package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import java.io.File
import java.io.FileOutputStream
import kotlin.math.sin
import kotlin.random.Random

object PresetBitmapGenerator {

    fun generatePresetBitmap(context: Context, presetId: String, width: Int = 1080, height: Int = 1920): Bitmap {
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        when (presetId) {
            "cyber_city" -> renderCyberCity(canvas, width, height)
            "aurora_sky" -> renderAuroraSky(canvas, width, height)
            "deep_cosmos" -> renderDeepCosmos(canvas, width, height)
            "chromatic_flow" -> renderChromaticFlow(canvas, width, height)
            "solar_dune" -> renderSolarDune(canvas, width, height)
            "matrix_rain" -> renderMatrixCode(canvas, width, height, 0f)
            "synthwave_motion" -> renderCyberCity(canvas, width, height)
            else -> renderDeepCosmos(canvas, width, height)
        }

        return bitmap
    }

    fun getOrGeneratePresetFile(context: Context, presetId: String): File {
        val file = File(context.cacheDir, "preset_${presetId}.jpg")
        if (!file.exists() || file.length() == 0L) {
            val bitmap = generatePresetBitmap(context, presetId)
            FileOutputStream(file).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, out)
            }
            bitmap.recycle()
        }
        return file
    }

    private fun renderCyberCity(canvas: Canvas, w: Int, h: Int) {
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(15, 23, 42), Color.rgb(67, 24, 107), Color.rgb(225, 29, 72)),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Retro Sun
        val sunCenterY = h * 0.45f
        val sunRadius = w * 0.28f
        val sunPaint = Paint().apply {
            shader = LinearGradient(
                0f, sunCenterY - sunRadius, 0f, sunCenterY + sunRadius,
                intArrayOf(Color.rgb(254, 240, 138), Color.rgb(249, 115, 22), Color.rgb(244, 63, 94)),
                null, Shader.TileMode.CLAMP
            )
            isAntiAlias = true
        }
        canvas.drawCircle(w * 0.5f, sunCenterY, sunRadius, sunPaint)

        // Sun horizontal cut stripes
        val cutPaint = Paint().apply {
            color = Color.rgb(67, 24, 107)
            strokeWidth = 14f
        }
        for (i in 1..6) {
            val y = sunCenterY + (i * 26f)
            if (y < sunCenterY + sunRadius) {
                canvas.drawLine(w * 0.2f, y, w * 0.8f, y, cutPaint)
            }
        }

        // Mountain silhouettes
        val mountainPaint1 = Paint().apply {
            color = Color.rgb(49, 17, 78)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val path1 = Path().apply {
            moveTo(0f, h.toFloat())
            lineTo(0f, h * 0.65f)
            lineTo(w * 0.25f, h * 0.52f)
            lineTo(w * 0.5f, h * 0.62f)
            lineTo(w * 0.75f, h * 0.48f)
            lineTo(w.toFloat(), h * 0.60f)
            lineTo(w.toFloat(), h.toFloat())
            close()
        }
        canvas.drawPath(path1, mountainPaint1)

        // Neon Grid Horizon
        val gridPaint = Paint().apply {
            color = Color.argb(160, 6, 182, 212)
            strokeWidth = 3f
            isAntiAlias = true
        }
        val horizonY = h * 0.62f
        for (step in 0..10) {
            val y = horizonY + (step * step * 12f)
            if (y <= h) {
                canvas.drawLine(0f, y, w.toFloat(), y, gridPaint)
            }
        }
        val vanishingX = w * 0.5f
        for (x in -w..(w * 2) step (w / 6)) {
            canvas.drawLine(vanishingX, horizonY, x.toFloat(), h.toFloat(), gridPaint)
        }
    }

    private fun renderAuroraSky(canvas: Canvas, w: Int, h: Int) {
        // Deep midnight sky
        val skyPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(2, 6, 23), Color.rgb(15, 23, 42), Color.rgb(6, 78, 59)),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), skyPaint)

        // Stars
        val starPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
        }
        val random = Random(42)
        for (i in 0..120) {
            val sx = random.nextFloat() * w
            val sy = random.nextFloat() * (h * 0.55f)
            val r = random.nextFloat() * 2.5f + 0.8f
            canvas.drawCircle(sx, sy, r, starPaint)
        }

        // Aurora Curtains
        val auroraPaint = Paint().apply {
            shader = LinearGradient(
                0f, h * 0.15f, w.toFloat(), h * 0.55f,
                intArrayOf(
                    Color.argb(0, 52, 211, 153),
                    Color.argb(190, 16, 185, 129),
                    Color.argb(220, 56, 189, 248),
                    Color.argb(0, 129, 140, 248)
                ),
                floatArrayOf(0f, 0.4f, 0.7f, 1f),
                Shader.TileMode.CLAMP
            )
            strokeWidth = 48f
            style = Paint.Style.STROKE
            isAntiAlias = true
        }
        val auroraPath = Path().apply {
            moveTo(0f, h * 0.35f)
            quadTo(w * 0.3f, h * 0.18f, w * 0.6f, h * 0.32f)
            quadTo(w * 0.85f, h * 0.42f, w.toFloat(), h * 0.25f)
        }
        canvas.drawPath(auroraPath, auroraPaint)

        // Alpine Mountain Silhouettes
        val alpinePaint = Paint().apply {
            color = Color.rgb(5, 15, 25)
            style = Paint.Style.FILL
            isAntiAlias = true
        }
        val mountainPath = Path().apply {
            moveTo(0f, h.toFloat())
            lineTo(0f, h * 0.72f)
            lineTo(w * 0.2f, h * 0.60f)
            lineTo(w * 0.38f, h * 0.68f)
            lineTo(w * 0.55f, h * 0.54f)
            lineTo(w * 0.72f, h * 0.66f)
            lineTo(w * 0.88f, h * 0.58f)
            lineTo(w.toFloat(), h * 0.70f)
            lineTo(w.toFloat(), h.toFloat())
            close()
        }
        canvas.drawPath(mountainPath, alpinePaint)
    }

    private fun renderDeepCosmos(canvas: Canvas, w: Int, h: Int) {
        val bgPaint = Paint().apply {
            color = Color.rgb(4, 7, 20)
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Violet Nebula Core
        val nebula1 = Paint().apply {
            shader = RadialGradient(
                w * 0.4f, h * 0.42f, w * 0.65f,
                intArrayOf(Color.argb(160, 139, 92, 246), Color.argb(80, 236, 72, 153), Color.argb(0, 0, 0, 0)),
                floatArrayOf(0f, 0.5f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w * 0.4f, h * 0.42f, w * 0.65f, nebula1)

        // Cyan Nebula Wing
        val nebula2 = Paint().apply {
            shader = RadialGradient(
                w * 0.75f, h * 0.68f, w * 0.5f,
                intArrayOf(Color.argb(140, 6, 182, 212), Color.argb(60, 59, 130, 246), Color.argb(0, 0, 0, 0)),
                floatArrayOf(0f, 0.6f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(w * 0.75f, h * 0.68f, w * 0.5f, nebula2)

        // Cosmic dust and stars
        val starPaint = Paint().apply {
            color = Color.WHITE
            isAntiAlias = true
        }
        val rand = Random(99)
        for (i in 0..160) {
            val sx = rand.nextFloat() * w
            val sy = rand.nextFloat() * h
            val size = if (rand.nextInt(15) == 0) 3.5f else 1.4f
            canvas.drawCircle(sx, sy, size, starPaint)
        }
    }

    private fun renderChromaticFlow(canvas: Canvas, w: Int, h: Int) {
        val bgPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(Color.rgb(10, 15, 30), Color.rgb(30, 27, 75)),
                null, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        // Flowing chromatic wave layers
        val waveColors = listOf(
            Color.argb(180, 244, 63, 94),
            Color.argb(190, 139, 92, 246),
            Color.argb(190, 56, 189, 248),
            Color.argb(170, 16, 185, 129)
        )

        waveColors.forEachIndexed { idx, col ->
            val p = Paint().apply {
                color = col
                style = Paint.Style.STROKE
                strokeWidth = 55f
                isAntiAlias = true
            }
            val offset = idx * 90f
            val path = Path().apply {
                moveTo(-50f, h * 0.3f + offset)
                cubicTo(
                    w * 0.3f, h * 0.15f + offset,
                    w * 0.7f, h * 0.75f - offset,
                    w + 50f, h * 0.5f + offset
                )
            }
            canvas.drawPath(path, p)
        }
    }

    private fun renderSolarDune(canvas: Canvas, w: Int, h: Int) {
        val skyPaint = Paint().apply {
            shader = LinearGradient(
                0f, 0f, 0f, h.toFloat(),
                intArrayOf(Color.rgb(17, 24, 39), Color.rgb(124, 58, 237), Color.rgb(245, 158, 11)),
                floatArrayOf(0f, 0.45f, 0.75f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), skyPaint)

        // Twilight Moon
        val moonPaint = Paint().apply {
            color = Color.rgb(254, 243, 199)
            isAntiAlias = true
        }
        canvas.drawCircle(w * 0.7f, h * 0.28f, w * 0.12f, moonPaint)

        // Dunes
        val duneColors = intArrayOf(
            Color.rgb(180, 83, 9),
            Color.rgb(146, 64, 14),
            Color.rgb(120, 53, 15)
        )
        duneColors.forEachIndexed { i, color ->
            val dunePaint = Paint().apply {
                this.color = color
                style = Paint.Style.FILL
                isAntiAlias = true
            }
            val startY = h * (0.68f + i * 0.1f)
            val path = Path().apply {
                moveTo(0f, h.toFloat())
                lineTo(0f, startY)
                quadTo(w * 0.45f, startY - 90f, w.toFloat(), startY + 50f)
                lineTo(w.toFloat(), h.toFloat())
                close()
            }
            canvas.drawPath(path, dunePaint)
        }
    }

    fun renderMatrixCode(canvas: Canvas, w: Int, h: Int, frameFraction: Float) {
        val bgPaint = Paint().apply { color = Color.rgb(5, 10, 5) }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val textPaint = Paint().apply {
            color = Color.rgb(34, 197, 94)
            textSize = 34f
            isAntiAlias = true
        }
        val leadPaint = Paint().apply {
            color = Color.rgb(220, 252, 231)
            textSize = 36f
            isAntiAlias = true
        }

        val chars = "01001011101011001101010101001101"
        val cols = 18
        val colWidth = w.toFloat() / cols

        for (c in 0 until cols) {
            val speed = 1f + (c % 3) * 0.5f
            val baseProgress = (frameFraction * speed + (c * 0.15f)) % 1f
            val leadY = baseProgress * (h + 400) - 200

            for (r in 0..15) {
                val y = leadY - (r * 40f)
                if (y in -50f..h.toFloat()) {
                    val ch = chars[(c * 3 + r) % chars.length].toString()
                    if (r == 0) {
                        canvas.drawText(ch, c * colWidth + 8f, y, leadPaint)
                    } else {
                        textPaint.alpha = (255 * (1f - (r / 16f))).toInt()
                        canvas.drawText(ch, c * colWidth + 8f, y, textPaint)
                    }
                }
            }
        }
    }
}
