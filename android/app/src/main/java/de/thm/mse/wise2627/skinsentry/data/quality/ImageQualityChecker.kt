package de.thm.mse.wise2627.skinsentry.data.quality

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import de.thm.mse.wise2627.skinsentry.domain.quality.ImageQualityAnalyzer
import de.thm.mse.wise2627.skinsentry.domain.quality.ImageQualityResult
import java.io.File
import java.io.IOException
import kotlin.math.roundToInt

/**
 * Lädt ein Foto aus dem App-Cache und bereitet es
 * für die Qualitätsprüfung vor.
 */
object ImageQualityChecker {

    private const val MAX_IMAGE_SIZE = 512

    fun check(file: File): ImageQualityResult {
        val bounds = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }

        BitmapFactory.decodeFile(file.absolutePath, bounds)

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            throw IOException("Ungültige Bilddatei")
        }

        val megapixels =
            bounds.outWidth.toLong() * bounds.outHeight / 1_000_000.0

        Log.i(
            "SkinSentryQualityTiming",
            "IMAGE_SIZE id=${file.name} " +
                    "width=${bounds.outWidth} " +
                    "height=${bounds.outHeight} " +
                    "megapixels=$megapixels",
        )

        val longestSide = maxOf(
            bounds.outWidth,
            bounds.outHeight,
        )

        var sampleSize = 1

        while (longestSide / (sampleSize * 2) >= MAX_IMAGE_SIZE) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val bitmap = BitmapFactory.decodeFile(
            file.absolutePath,
            options,
        ) ?: throw IOException("Bild konnte nicht geladen werden")

        try {
            val scale = minOf(
                1.0,
                MAX_IMAGE_SIZE.toDouble() /
                        maxOf(bitmap.width, bitmap.height),
            )

            val width = (bitmap.width * scale).roundToInt()
            val height = (bitmap.height * scale).roundToInt()

            if (width < 3 || height < 3) {
                throw IOException("Bild ist zu klein")
            }

            val scaledBitmap = Bitmap.createScaledBitmap(
                bitmap,
                width,
                height,
                true,
            )

            try {
                val rgbPixels = IntArray(width * height)

                scaledBitmap.getPixels(
                    rgbPixels,
                    0,
                    width,
                    0,
                    0,
                    width,
                    height,
                )

                val grayscalePixels = IntArray(rgbPixels.size) { index ->
                    val pixel = rgbPixels[index]

                    val red = (pixel shr 16) and 0xFF
                    val green = (pixel shr 8) and 0xFF
                    val blue = pixel and 0xFF

                    (299 * red + 587 * green + 114 * blue + 500) / 1000
                }

                return ImageQualityAnalyzer.analyze(
                    pixels = grayscalePixels,
                    width = width,
                    height = height,
                )
            } finally {
                if (scaledBitmap !== bitmap) {
                    scaledBitmap.recycle()
                }
            }
        } finally {
            bitmap.recycle()
        }
    }
}