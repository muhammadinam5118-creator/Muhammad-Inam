package com.example.data.ai

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.ColorMatrix
import android.graphics.ColorMatrixColorFilter
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Shader
import com.example.data.model.PhotoAdjustments
import com.example.data.model.PhotoFilter
import kotlin.math.cos
import kotlin.math.sin

object ImageProcessingEngine {

    /**
     * Applies full adjustment pipeline: brightness, contrast, saturation, exposure, temperature,
     * vignette, and preset filter color matrix to a source Bitmap.
     */
    fun applyAdjustmentsAndFilter(
        source: Bitmap,
        adjustments: PhotoAdjustments,
        filter: PhotoFilter
    ): Bitmap {
        val result = Bitmap.createBitmap(source.width, source.height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(result)
        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)

        // Composite Color Matrix
        val compositeMatrix = ColorMatrix()

        // 1. Brightness (-100 to 100) -> scale to offset
        val brightnessOffset = adjustments.brightness * 1.5f

        // 2. Contrast (0.5 to 2.0)
        val contrastScale = adjustments.contrast
        val contrastTranslate = (-0.5f * contrastScale + 0.5f) * 255f

        // 3. Exposure (-100 to 100)
        val exposureFactor = (adjustments.exposure / 100f) * 50f

        val cmAdjust = ColorMatrix(
            floatArrayOf(
                contrastScale, 0f, 0f, 0f, brightnessOffset + contrastTranslate + exposureFactor,
                0f, contrastScale, 0f, 0f, brightnessOffset + contrastTranslate + exposureFactor,
                0f, 0f, contrastScale, 0f, brightnessOffset + contrastTranslate + exposureFactor,
                0f, 0f, 0f, 1f, 0f
            )
        )

        // 4. Saturation (0.0 to 2.0)
        val cmSat = ColorMatrix()
        cmSat.setSaturation(adjustments.saturation)
        cmAdjust.postConcat(cmSat)

        // 5. Temperature (Warm: orange shift, Cool: blue shift)
        if (adjustments.temperature != 0f) {
            val tempShift = adjustments.temperature * 0.4f
            val cmTemp = ColorMatrix(
                floatArrayOf(
                    1f, 0f, 0f, 0f, tempShift,
                    0f, 1f, 0f, 0f, 0f,
                    0f, 0f, 1f, 0f, -tempShift,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            cmAdjust.postConcat(cmTemp)
        }

        // 6. Preset Filter Matrices
        val cmPreset = getPresetFilterMatrix(filter)
        if (cmPreset != null) {
            cmAdjust.postConcat(cmPreset)
        }

        paint.colorFilter = ColorMatrixColorFilter(cmAdjust)
        canvas.drawBitmap(source, 0f, 0f, paint)

        // 7. Vignette Effect overlay
        if (adjustments.vignette > 5f) {
            val vignettePaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val radius = Math.max(source.width, source.height) * 0.75f
            val alphaFactor = (adjustments.vignette / 100f).coerceIn(0f, 0.85f)
            val vignetteShader = RadialGradient(
                source.width / 2f,
                source.height / 2f,
                radius,
                intArrayOf(
                    android.graphics.Color.TRANSPARENT,
                    android.graphics.Color.argb((alphaFactor * 255).toInt(), 0, 0, 0)
                ),
                floatArrayOf(0.4f, 1.0f),
                Shader.TileMode.CLAMP
            )
            vignettePaint.shader = vignetteShader
            canvas.drawRect(0f, 0f, source.width.toFloat(), source.height.toFloat(), vignettePaint)
        }

        return result
    }

    private fun getPresetFilterMatrix(filter: PhotoFilter): ColorMatrix? {
        return when (filter) {
            PhotoFilter.ORIGINAL -> null
            PhotoFilter.VIVID -> ColorMatrix(
                floatArrayOf(
                    1.2f, 0f, 0f, 0f, 10f,
                    0f, 1.2f, 0f, 0f, 10f,
                    0f, 0f, 1.2f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.CYBERPUNK -> ColorMatrix(
                floatArrayOf(
                    1.4f, 0f, 0.2f, 0f, 15f,
                    0f, 0.9f, 0f, 0f, -10f,
                    0.2f, 0f, 1.6f, 0f, 30f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.GOLDEN_HOUR -> ColorMatrix(
                floatArrayOf(
                    1.3f, 0.1f, 0f, 0f, 25f,
                    0f, 1.15f, 0f, 0f, 15f,
                    0f, 0f, 0.8f, 0f, -20f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.FILM_NOIR -> {
                val cm = ColorMatrix()
                cm.setSaturation(0f)
                val highContrast = ColorMatrix(
                    floatArrayOf(
                        1.4f, 0f, 0f, 0f, -20f,
                        0f, 1.4f, 0f, 0f, -20f,
                        0f, 0f, 1.4f, 0f, -20f,
                        0f, 0f, 0f, 1f, 0f
                    )
                )
                cm.postConcat(highContrast)
                cm
            }
            PhotoFilter.EMERALD -> ColorMatrix(
                floatArrayOf(
                    0.8f, 0f, 0f, 0f, -15f,
                    0f, 1.35f, 0f, 0f, 25f,
                    0f, 0.2f, 1.1f, 0f, 10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.RETRO_90S -> ColorMatrix(
                floatArrayOf(
                    1.1f, 0f, 0.1f, 0f, 15f,
                    0f, 1.0f, 0.1f, 0f, 10f,
                    0f, 0f, 0.9f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.PASTEL -> ColorMatrix(
                floatArrayOf(
                    0.95f, 0.1f, 0.1f, 0f, 35f,
                    0.1f, 0.95f, 0.1f, 0f, 30f,
                    0.1f, 0.1f, 0.95f, 0f, 35f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.WARM_SUNSET -> ColorMatrix(
                floatArrayOf(
                    1.35f, 0f, 0f, 0f, 30f,
                    0.1f, 1.05f, 0f, 0f, 10f,
                    0f, 0f, 0.75f, 0f, -30f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.CINEMATIC -> ColorMatrix(
                floatArrayOf(
                    1.1f, 0f, 0f, 0f, 10f,
                    0f, 1.0f, 0.1f, 0f, 5f,
                    0.1f, 0.2f, 1.3f, 0f, 20f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.DRAMA -> ColorMatrix(
                floatArrayOf(
                    1.3f, 0f, 0f, 0f, -10f,
                    0f, 1.3f, 0f, 0f, -10f,
                    0f, 0f, 1.3f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                )
            )
            PhotoFilter.MONOCHROME -> {
                val cm = ColorMatrix()
                cm.setSaturation(0f)
                cm
            }
        }
    }

    /**
     * Rotates bitmap by angle (degrees: 90, 180, 270)
     */
    fun rotateBitmap(source: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix()
        matrix.postRotate(degrees)
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    /**
     * Flips bitmap horizontally or vertically
     */
    fun flipBitmap(source: Bitmap, horizontal: Boolean, vertical: Boolean): Bitmap {
        val matrix = Matrix()
        val sx = if (horizontal) -1f else 1f
        val sy = if (vertical) -1f else 1f
        matrix.postScale(sx, sy)
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    /**
     * Crops bitmap to specified aspect ratio
     */
    fun cropToAspectRatio(source: Bitmap, ratioX: Float, ratioY: Float): Bitmap {
        if (ratioX <= 0f || ratioY <= 0f) return source

        val targetRatio = ratioX / ratioY
        val sourceRatio = source.width.toFloat() / source.height.toFloat()

        var cropWidth = source.width
        var cropHeight = source.height
        var startX = 0
        var startY = 0

        if (sourceRatio > targetRatio) {
            // Source is wider than target
            cropWidth = (source.height * targetRatio).toInt()
            startX = (source.width - cropWidth) / 2
        } else {
            // Source is taller than target
            cropHeight = (source.width / targetRatio).toInt()
            startY = (source.height - cropHeight) / 2
        }

        cropWidth = cropWidth.coerceIn(1, source.width)
        cropHeight = cropHeight.coerceIn(1, source.height)
        startX = startX.coerceIn(0, source.width - cropWidth)
        startY = startY.coerceIn(0, source.height - cropHeight)

        return Bitmap.createBitmap(source, startX, startY, cropWidth, cropHeight)
    }

    /**
     * Generates a sample creative photo placeholder bitmap for testing/editing if no camera/file picked
     */
    fun createSamplePhotoBitmap(title: String = "INAM AI Sample Photo"): Bitmap {
        val width = 1080
        val height = 1080
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        val bgShader = RadialGradient(
            width * 0.5f,
            height * 0.35f,
            width * 0.8f,
            intArrayOf(
                android.graphics.Color.rgb(139, 92, 246),  // Violet
                android.graphics.Color.rgb(30, 27, 75),    // Deep Navy
                android.graphics.Color.rgb(15, 12, 32)     // Obsidian
            ),
            floatArrayOf(0f, 0.6f, 1f),
            Shader.TileMode.CLAMP
        )
        bgPaint.shader = bgShader
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // Geometric glowing circles & neon shapes
        val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(70, 6, 182, 212)
            style = Paint.Style.STROKE
            strokeWidth = 12f
        }
        canvas.drawCircle(width * 0.5f, height * 0.45f, 260f, circlePaint)

        val innerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(120, 236, 72, 153)
            style = Paint.Style.FILL
        }
        canvas.drawCircle(width * 0.5f, height * 0.45f, 180f, innerPaint)

        // Studio Lens Ring
        val lensPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.argb(200, 255, 255, 255)
            style = Paint.Style.STROKE
            strokeWidth = 6f
        }
        canvas.drawCircle(width * 0.5f, height * 0.45f, 120f, lensPaint)

        // Text
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.WHITE
            textSize = 52f
            textAlign = Paint.Align.CENTER
            isFakeBoldText = true
        }
        canvas.drawText("INAM AI STUDIO", width * 0.5f, height * 0.78f, textPaint)

        val subTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = android.graphics.Color.rgb(203, 213, 225)
            textSize = 34f
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("High Precision Neural Editor", width * 0.5f, height * 0.83f, subTextPaint)

        return bitmap
    }
}
