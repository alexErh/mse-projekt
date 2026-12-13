package de.thm.mse.wise2627.skinsentry.domain.quality

enum class ImageQualityResult {
    OK,
    BLURRY,
    TOO_DARK,
    TOO_BRIGHT,
}

/**
 * Prüft die Bildqualität anhand von Helligkeit und Schärfe.
 *
 * Erwartet ein Graustufenbild mit Pixelwerten von 0 bis 255.
 * Die Prüfung ist unabhängig von Android und der Benutzeroberfläche.
 */
object ImageQualityAnalyzer {

    const val MIN_MEAN_BRIGHTNESS = 35.0
    const val MAX_MEAN_BRIGHTNESS = 225.0

    const val DARK_PIXEL_THRESHOLD = 25
    const val BRIGHT_PIXEL_THRESHOLD = 245
    const val MAX_DARK_PIXEL_RATIO = 0.85
    const val MAX_BRIGHT_PIXEL_RATIO = 0.85

    const val MIN_LAPLACIAN_VARIANCE = 80.0

    fun analyze(
        pixels: IntArray,
        width: Int,
        height: Int,
    ): ImageQualityResult {
        require(width >= 3 && height >= 3)
        require(pixels.size.toLong() == width.toLong() * height)
        require(pixels.all { it in 0..255 })

        val meanBrightness = pixels.average()

        val darkPixelRatio = pixels.count {
            it <= DARK_PIXEL_THRESHOLD
        }.toDouble() / pixels.size

        val brightPixelRatio = pixels.count {
            it >= BRIGHT_PIXEL_THRESHOLD
        }.toDouble() / pixels.size

        if (
            meanBrightness <= MIN_MEAN_BRIGHTNESS ||
            darkPixelRatio >= MAX_DARK_PIXEL_RATIO
        ) {
            return ImageQualityResult.TOO_DARK
        }

        if (
            meanBrightness >= MAX_MEAN_BRIGHTNESS ||
            brightPixelRatio >= MAX_BRIGHT_PIXEL_RATIO
        ) {
            return ImageQualityResult.TOO_BRIGHT
        }

        val sharpness = calculateLaplacianVariance(
            pixels,
            width,
            height,
        )

        if (sharpness < MIN_LAPLACIAN_VARIANCE) {
            return ImageQualityResult.BLURRY
        }

        return ImageQualityResult.OK
    }

    /**
     * Berechnet die Schärfe anhand der Varianz des Laplace-Filters.
     */
    private fun calculateLaplacianVariance(
        pixels: IntArray,
        width: Int,
        height: Int,
    ): Double {
        var sum = 0.0
        var sumSquared = 0.0
        var count = 0

        for (y in 1 until height - 1) {
            for (x in 1 until width - 1) {
                val index = y * width + x

                val laplacian =
                    pixels[index - width] +
                            pixels[index + width] +
                            pixels[index - 1] +
                            pixels[index + 1] -
                            4 * pixels[index]

                sum += laplacian
                sumSquared += laplacian.toDouble() * laplacian
                count++
            }
        }

        val mean = sum / count

        return (sumSquared / count - mean * mean)
            .coerceAtLeast(0.0)
    }
}