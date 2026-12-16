package com.example.domain.importer

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import java.io.File
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

/**
 * Memory-safe bitmap decoding and OCR preprocessing pipeline:
 * optional margin crop -> grayscale -> contrast enhancement -> integral-image adaptive threshold.
 */
object ImagePreprocessor {

    fun decodeSampledBitmap(file: File, maxDimensionPx: Int = 2048): Bitmap? {
        if (!file.exists() || !file.isFile) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimensionPx)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return runCatching { BitmapFactory.decodeFile(file.absolutePath, opts) }.getOrNull()
    }

    fun decodeSampledBitmap(bytes: ByteArray, maxDimensionPx: Int = 2048): Bitmap? {
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimensionPx)
        val opts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        return runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) }.getOrNull()
    }

    fun calculateInSampleSize(width: Int, height: Int, maxDimensionPx: Int): Int {
        if (width <= 0 || height <= 0) return 1
        var inSampleSize = 1
        val maxSide = max(width, height)
        while (maxSide / inSampleSize > maxDimensionPx) {
            inSampleSize *= 2
        }
        return inSampleSize.coerceAtLeast(1)
    }

    fun preprocess(
        source: Bitmap,
        cropMarginsPercent: Float = 0f,
        contrast: Float = 1.45f,
        adaptiveOffset: Int = 12
    ): Bitmap {
        val safeCrop = cropMarginsPercent.coerceIn(0f, 0.25f)
        val workingBitmap: Bitmap
        val createdCrop: Boolean

        if (safeCrop > 0.005f && source.width >= 40 && source.height >= 40) {
            val cropX = (source.width * safeCrop).roundToInt().coerceIn(0, source.width / 3)
            val cropY = (source.height * safeCrop).roundToInt().coerceIn(0, source.height / 3)
            val cropW = (source.width - cropX * 2).coerceAtLeast(1)
            val cropH = (source.height - cropY * 2).coerceAtLeast(1)
            workingBitmap = Bitmap.createBitmap(source, cropX, cropY, cropW, cropH)
            createdCrop = true
        } else {
            workingBitmap = source
            createdCrop = false
        }

        val width = workingBitmap.width.coerceAtLeast(1)
        val height = workingBitmap.height.coerceAtLeast(1)
        val pixels = IntArray(width * height)
        workingBitmap.getPixels(pixels, 0, width, 0, 0, width, height)
        if (createdCrop && workingBitmap != source) {
            workingBitmap.recycle()
        }

        // Grayscale + contrast enhancement
        val gray = IntArray(pixels.size)
        for (i in pixels.indices) {
            val c = pixels[i]
            val r = (c ushr 16) and 0xFF
            val g = (c ushr 8) and 0xFF
            val b = c and 0xFF
            val lum = (0.299f * r + 0.587f * g + 0.114f * b)
            val contrasted = ((lum - 128f) * contrast + 128f).roundToInt().coerceIn(0, 255)
            gray[i] = contrasted
        }

        // 2D integral image (summed-area table) for O(1) adaptive local mean thresholding
        val stride = width + 1
        val integral = LongArray(stride * (height + 1))
        for (y in 0 until height) {
            var rowSum = 0L
            val yOffset = y * width
            val intRow = (y + 1) * stride
            val prevIntRow = y * stride
            for (x in 0 until width) {
                rowSum += gray[yOffset + x]
                integral[intRow + x + 1] = integral[prevIntRow + x + 1] + rowSum
            }
        }

        val radius = (min(width, height) / 28).coerceIn(6, 24)
        for (y in 0 until height) {
            val y1 = (y - radius).coerceAtLeast(0)
            val y2 = (y + radius).coerceAtMost(height - 1)
            val row1 = y1 * stride
            val row2 = (y2 + 1) * stride
            val yOffset = y * width

            for (x in 0 until width) {
                val x1 = (x - radius).coerceAtLeast(0)
                val x2 = (x + radius).coerceAtMost(width - 1)
                val area = (x2 - x1 + 1) * (y2 - y1 + 1)
                val sum = integral[row2 + x2 + 1] -
                    integral[row1 + x2 + 1] -
                    integral[row2 + x1] +
                    integral[row1 + x1]
                val localMean = (sum / area).toInt()
                val value = if (gray[yOffset + x] < localMean - adaptiveOffset) 0xFF000000.toInt() else 0xFFFFFFFF.toInt()
                pixels[yOffset + x] = value
            }
        }

        return Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888).apply {
            setPixels(pixels, 0, width, 0, 0, width, height)
        }
    }
}
