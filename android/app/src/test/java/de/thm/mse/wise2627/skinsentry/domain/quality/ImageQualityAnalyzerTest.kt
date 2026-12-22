package de.thm.mse.wise2627.skinsentry.domain.quality

import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import javax.imageio.ImageIO

@RunWith(Parameterized::class)
class ImageQualityAnalyzerTest(
    private val imagePath: String,
    private val expectedResult: ImageQualityResult,
) {

    companion object {

        @JvmStatic
        @Parameterized.Parameters(name = "{0} -> {1}")
        fun testCases(): List<Array<Any>> {
            val categories = mapOf(
                "ok" to ImageQualityResult.OK,
                "blurry" to ImageQualityResult.BLURRY,
                "too_dark" to ImageQualityResult.TOO_DARK,
                "too_bright" to ImageQualityResult.TOO_BRIGHT,
            )

            return categories.flatMap { (category, expected) ->
                (1..3).map { index ->
                    arrayOf<Any>(
                        "$category/$index.png",
                        expected,
                    )
                }
            }
        }
    }

    @Test
    fun classifiesImageCorrectly() {
        val resourcePath = "/quality/$imagePath"

        val input = requireNotNull(
            javaClass.getResourceAsStream(resourcePath),
        ) {
            "Testbild nicht gefunden: $resourcePath"
        }

        val image = input.use {
            requireNotNull(ImageIO.read(it))
        }

        val width = image.width
        val height = image.height

        val rgbPixels = image.getRGB(
            0,
            0,
            width,
            height,
            null,
            0,
            width,
        )

        val grayscalePixels = IntArray(rgbPixels.size) { index ->
            val pixel = rgbPixels[index]

            val red = (pixel shr 16) and 0xFF
            val green = (pixel shr 8) and 0xFF
            val blue = pixel and 0xFF

            (299 * red + 587 * green + 114 * blue + 500) / 1000
        }

        val actualResult = ImageQualityAnalyzer.analyze(
            pixels = grayscalePixels,
            width = width,
            height = height,
        )

        assertEquals(
            "Falsche Klassifizierung für $imagePath",
            expectedResult,
            actualResult,
        )
    }
}