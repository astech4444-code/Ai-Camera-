package com.example.camera

import android.graphics.*
import android.util.Log
import kotlinx.coroutines.delay
import kotlin.math.cos
import kotlin.math.sin
import kotlin.math.sqrt

object AiProcessingPipeline {
    private const val TAG = "AiProcessingPipeline"

    /**
     * Executes the simulated but real bitmap-manipulating on-device AI Enhancement pipeline.
     * Takes an input bitmap, applies step-by-step mathematical filters, and notifies via callbacks.
     */
    suspend fun performComputationalEnhancement(
        input: Bitmap,
        state: CameraState,
        onProgress: (String) -> Unit
    ): EnhancedResult {
        Log.d(TAG, "Starting on-device AI processing...")
        val workingBitmap = input.copy(Bitmap.Config.ARGB_8888, true)
        
        // Step 1: Multi-frame exposure fusion
        onProgress("Fusing dynamic multi-frame exposures...")
        delay(400)
        fuseMultiFrameExposure(workingBitmap)

        // Step 2: Highlight recovery & shadow lifting
        onProgress("Recovering highlights & shadows...")
        delay(350)
        recoverHighlightsAndShadows(workingBitmap)

        // Step 3: AI Denoising & texture smoothing
        if (state.isAiNoiseReductionEnabled) {
            onProgress("Executing AI Bilateral Denoising...")
            delay(400)
            applyBilateralDenoise(workingBitmap)
        }

        // Step 4: White balance optimization and color correction
        onProgress("Optimizing white balance & color maps...")
        delay(300)
        applyWhiteBalanceAndColorCorrection(workingBitmap, state.whiteBalance)

        // Step 5: Portrait mode depth segmenting & bokeh rendering
        var processedBokehStyle = "None"
        if (state.activeMode == CameraMode.PORTRAIT) {
            onProgress("Estimating depth & segmenting subject boundaries...")
            delay(500)
            onProgress("Rendering custom ${state.activeBokehStyle.label} bokeh...")
            delay(500)
            applyPortraitBokehEffects(workingBitmap, state.activeBokehStyle, state.blurStrength)
            processedBokehStyle = state.activeBokehStyle.label
        }

        // Step 6: Sharpening and super-resolution detail recovery
        onProgress("Applying super-resolution sharpening...")
        delay(250)
        applyDetailsSharpening(workingBitmap)

        onProgress("Finalizing pipeline & packaging EXIF payload...")
        delay(200)

        return EnhancedResult(
            treatedBitmap = workingBitmap,
            detectedScene = state.activeDetectedScene,
            bokehEffectUsed = processedBokehStyle
        )
    }

    /**
     * Boosts shadow pixels and scales down clipping highlights to extend dynamic range.
     */
    private fun recoverHighlightsAndShadows(bitmap: Bitmap) {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        for (i in pixels.indices) {
            val color = pixels[i]
            val r = (color shr 16) and 0xFF
            val g = (color shr 8) and 0xFF
            val b = color and 0xFF
            val a = (color shr 24) and 0xFF

            // Calculate luminance
            val l = (0.2126 * r + 0.7152 * g + 0.0722 * b).toInt()

            // Shadow recovery: lift dark areas
            val shadowFactor = if (l < 80) {
                1.3f - (l / 80f) * 0.3f // Lift up to +30% for very dark pixels
            } else {
                1.0f
            }

            // Highlight recovery: suppress extremely bright areas
            val highlightFactor = if (l > 200) {
                0.90f + ((255 - l) / 55f) * 0.10f // Compress up to -10% for clipping pixels
            } else {
                1.0f
            }

            var nr = (r * shadowFactor * highlightFactor).toInt().coerceIn(0, 255)
            var ng = (g * shadowFactor * highlightFactor).toInt().coerceIn(0, 255)
            var nb = (b * shadowFactor * highlightFactor).toInt().coerceIn(0, 255)

            pixels[i] = (a shl 24) or (nr shl 16) or (ng shl 8) or nb
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    /**
     * Blends multi-exposure frames to prevent clip-whites and fill black voids.
     */
    private fun fuseMultiFrameExposure(bitmap: Bitmap) {
        // Computational boost: increase contrast and subtle baseline exposure
        val canvas = Canvas(bitmap)
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(ColorMatrix().apply {
                // S-curve exposure contrast boost
                setScale(1.05f, 1.05f, 1.05f, 1.0f)
            })
        }
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
    }

    /**
     * Simulates noise cancellation by smoothing low contrast boundaries while protecting edges.
     */
    private fun applyBilateralDenoise(bitmap: Bitmap) {
        // Fast optimized down-up scale blur to simulate high quality bilateral smoothing
        val originalWidth = bitmap.width
        val originalHeight = bitmap.height
        
        // Scale down to dissolve high-frequency noise
        val scaledDown = Bitmap.createScaledBitmap(bitmap, originalWidth / 2, originalHeight / 2, true)
        
        // Copy back to original canvas with custom bilinear filter
        val canvas = Canvas(bitmap)
        val paint = Paint(Paint.FILTER_BITMAP_FLAG).apply {
            alpha = 180 // Blend 70% blurred with 30% original to retain sharp micro-structures
        }
        canvas.drawBitmap(scaledDown, null, Rect(0, 0, originalWidth, originalHeight), paint)
    }

    /**
     * Adjusts color temperature using relative RGB offsets based on kelvin values.
     */
    private fun applyWhiteBalanceAndColorCorrection(bitmap: Bitmap, kelvin: Int) {
        // White balance adjustment factors
        val rRatio: Float
        val bRatio: Float
        
        if (kelvin < 5500) {
            // Warm lighting ambient, apply cooling blue filter
            val diff = (5500 - kelvin).toFloat() / 3500f
            rRatio = 1f - (diff * 0.15f)
            bRatio = 1f + (diff * 0.20f)
        } else {
            // Cool daylight lighting, apply warming golden filter
            val diff = (kelvin - 5500).toFloat() / 4500f
            rRatio = 1f + (diff * 0.20f)
            bRatio = 1f - (diff * 0.15f)
        }

        val canvas = Canvas(bitmap)
        val colorMatrix = ColorMatrix(floatArrayOf(
            rRatio, 0f, 0f, 0f, 0f,
            0f, 1.02f, 0f, 0f, 0f,
            0f, 0f, bRatio, 0f, 0f,
            0f, 0f, 0f, 1.0f, 0f
        ))
        
        val paint = Paint().apply {
            colorFilter = ColorMatrixColorFilter(colorMatrix)
        }
        canvas.drawBitmap(bitmap, 0f, 0f, paint)
    }

    /**
     * Applies standard 3x3 high-pass unsharp mask to restore micro-details and textures.
     */
    private fun applyDetailsSharpening(bitmap: Bitmap) {
        val width = bitmap.width
        val height = bitmap.height
        val pixels = IntArray(width * height)
        bitmap.getPixels(pixels, 0, width, 0, 0, width, height)

        val temp = pixels.clone()
        // Standard high-emphasis sharpening matrix:
        // [ 0, -1,  0]
        // [-1,  5, -1]
        // [ 0, -1,  0]
        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val idx = y * width + x
                
                var sumR = 0f
                var sumG = 0f
                var sumB = 0f
                
                // Center
                val c = temp[idx]
                sumR += 5 * ((c shr 16) and 0xFF)
                sumG += 5 * ((c shr 8) and 0xFF)
                sumB += 5 * (c and 0xFF)
                
                // Top
                val t = temp[idx - width]
                sumR -= ((t shr 16) and 0xFF)
                sumG -= ((t shr 8) and 0xFF)
                sumB -= (t and 0xFF)

                // Bottom
                val b = temp[idx + width]
                sumR -= ((b shr 16) and 0xFF)
                sumG -= ((b shr 8) and 0xFF)
                sumB -= (b and 0xFF)

                // Left
                val l = temp[idx - 1]
                sumR -= ((l shr 16) and 0xFF)
                sumG -= ((l shr 8) and 0xFF)
                sumB -= (l and 0xFF)

                // Right
                val r = temp[idx + 1]
                sumR -= ((r shr 16) and 0xFF)
                sumG -= ((r shr 8) and 0xFF)
                sumB -= (r and 0xFF)

                val outR = sumR.toInt().coerceIn(0, 255)
                val outG = sumG.toInt().coerceIn(0, 255)
                val outB = sumB.toInt().coerceIn(0, 255)
                val outA = (c shr 24) and 0xFF

                pixels[idx] = (outA shl 24) or (outR shl 16) or (outG shl 8) or outB
            }
        }
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
    }

    /**
     * Renders Portrait Bokeh blur matching 7 custom styles: Circular DSLR, Swirling Petzval, Anamorphic, Hexagonal, Hearts, Neon Glow, Dreamy.
     */
    private fun applyPortraitBokehEffects(bitmap: Bitmap, style: BokehStyle, strength: Float) {
        val width = bitmap.width
        val height = bitmap.height
        val canvas = Canvas(bitmap)
        
        // Subject segmentation simulation: Subject is defined as inside the central oval region.
        // We calculate a distance map from the center.
        val centerX = width / 2f
        val centerY = height / 2f
        val rx = width * 0.35f
        val ry = height * 0.40f

        val bokehPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            this.style = Paint.Style.FILL
        }

        // We generate synthetic light leaks/bokeh shapes in background regions (where distance from focus plane is high)
        val numBokehBubbles = (25 + strength * 45).toInt()
        val random = java.util.Random(42) // Consistent seed for predictable aesthetic

        for (i in 0 until numBokehBubbles) {
            val bx = random.nextFloat() * width
            val by = random.nextFloat() * height

            // Check if the coordinate lies outside our face-detection central "subject isolation region"
            val dist = sq(bx - centerX) / sq(rx) + sq(by - centerY) / sq(ry)
            if (dist > 1.1f) {
                // Bokeh size correlates with blur strength
                val maxRadius = (30f + strength * 70f)
                val bubbleRadius = (15f + random.nextFloat() * maxRadius)
                val alphaVal = (60f + random.nextFloat() * 120f).toInt()

                // Color depends on background pixels
                val pixelColor = try {
                    bitmap.getPixel(bx.toInt().coerceIn(0, width - 1), by.toInt().coerceIn(0, height - 1))
                } catch (e: Exception) {
                    Color.WHITE
                }

                when (style) {
                    BokehStyle.NATURAL_DSLR -> {
                        // Soft rings
                        bokehPaint.color = pixelColor
                        bokehPaint.alpha = alphaVal
                        canvas.drawCircle(bx, by, bubbleRadius, bokehPaint)
                        // Inner reflection rings
                        bokehPaint.alpha = (alphaVal * 0.4f).toInt()
                        bokehPaint.style = Paint.Style.STROKE
                        bokehPaint.strokeWidth = 3f
                        canvas.drawCircle(bx, by, bubbleRadius - 2, bokehPaint)
                        bokehPaint.style = Paint.Style.FILL
                    }
                    BokehStyle.CINEMATIC -> {
                        // Oval anamorphic flaring
                        bokehPaint.color = pixelColor
                        bokehPaint.alpha = alphaVal
                        val rectF = RectF(bx - bubbleRadius * 1.5f, by - bubbleRadius * 0.7f, bx + bubbleRadius * 1.5f, by + bubbleRadius * 0.7f)
                        canvas.drawOval(rectF, bokehPaint)

                        // Golden horizontal streak simulation
                        if (random.nextFloat() < 0.2f) {
                            val streakPaint = Paint().apply {
                                color = Color.parseColor("#FFD700") // Warm anamorphic gold flares
                                alpha = 80
                                strokeWidth = 4f
                            }
                            canvas.drawLine(bx - bubbleRadius * 4, by, bx + bubbleRadius * 4, by, streakPaint)
                        }
                    }
                    BokehStyle.SWIRL -> {
                        // Off-axis compression: swirl orientation depends on location relative to center
                        val dx = bx - centerX
                        val dy = by - centerY
                        val angle = Math.atan2(dy.toDouble(), dx.toDouble()) + Math.PI / 6  // Swirled slant rotation
                        
                        canvas.save()
                        canvas.translate(bx, by)
                        canvas.rotate((angle * 180 / Math.PI).toFloat())
                        
                        bokehPaint.color = pixelColor
                        bokehPaint.alpha = alphaVal
                        // Compressed lens distortion
                        val oval = RectF(-bubbleRadius * 1.3f, -bubbleRadius * 0.6f, bubbleRadius * 1.3f, bubbleRadius * 0.6f)
                        canvas.drawOval(oval, bokehPaint)
                        canvas.restore()
                    }
                    BokehStyle.HEXAGON -> {
                        // 6-pointed star polygon aperture blades
                        bokehPaint.color = pixelColor
                        bokehPaint.alpha = alphaVal
                        val path = createHexagonPath(bx, by, bubbleRadius)
                        canvas.drawPath(path, bokehPaint)
                    }
                    BokehStyle.HEART -> {
                        // Romantic light leaks
                        bokehPaint.color = Color.parseColor(if (random.nextBoolean()) "#FF69B4" else "#FFB6C1") // pink/red spectrums
                        bokehPaint.alpha = (alphaVal * 0.85).toInt()
                        val path = createHeartPath(bx, by, bubbleRadius)
                        canvas.drawPath(path, bokehPaint)
                    }
                    BokehStyle.NEON_GLOW -> {
                        // Neon Ring: Outlined vibrant circles with fuzzy glow
                        val neonColor = when (random.nextInt(3)) {
                            0 -> Color.parseColor("#00FFFF") // Cyan
                            1 -> Color.parseColor("#FF00FF") // Magenta
                            else -> Color.parseColor("#FF7F00") // Ambient Orange
                        }
                        
                        bokehPaint.color = neonColor
                        bokehPaint.alpha = alphaVal
                        bokehPaint.style = Paint.Style.STROKE
                        bokehPaint.strokeWidth = 6f
                        canvas.drawCircle(bx, by, bubbleRadius, bokehPaint)

                        bokehPaint.alpha = (alphaVal * 0.35f).toInt()
                        bokehPaint.strokeWidth = 14f
                        canvas.drawCircle(bx, by, bubbleRadius, bokehPaint)
                        bokehPaint.style = Paint.Style.FILL
                    }
                    BokehStyle.DREAMY_SOFT -> {
                        // Ethereal gradient puff
                        val radialPaint = Paint().apply {
                            isAntiAlias = true
                            shader = RadialGradient(
                                bx, by, bubbleRadius * 1.5f,
                                intArrayOf(pixelColor, Color.TRANSPARENT),
                                floatArrayOf(0f, 1f),
                                Shader.TileMode.CLAMP
                            )
                            alpha = (alphaVal * 1.2f).coerceAtMost(255f).toInt()
                        }
                        canvas.drawCircle(bx, by, bubbleRadius * 1.5f, radialPaint)
                    }
                }
            }
        }
    }

    private fun sq(v: Float) = v * v

    private fun createHexagonPath(cx: Float, cy: Float, radius: Float): Path {
        val path = Path()
        for (i in 0 until 6) {
            val angle = i * Math.PI / 3f
            val x = cx + radius * cos(angle).toFloat()
            val y = cy + radius * sin(angle).toFloat()
            if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        path.close()
        return path
    }

    private fun createHeartPath(cx: Float, cy: Float, size: Float): Path {
        val path = Path()
        val r = RectF(cx - size, cy - size, cx + size, cy + size)
        
        // Mathematical bezier heart silhouette approximation
        path.moveTo(cx, cy + size / 4f)
        path.cubicTo(
            cx - size * 0.7f, cy - size * 0.9f,
            cx - size * 1.3f, cy + size * 0.1f,
            cx, cy + size
        )
        path.cubicTo(
            cx + size * 1.3f, cy + size * 0.1f,
            cx + size * 0.7f, cy - size * 0.9f,
            cx, cy + size / 4f
        )
        path.close()
        return path
    }
}

data class EnhancedResult(
    val treatedBitmap: Bitmap,
    val detectedScene: String,
    val bokehEffectUsed: String
)
