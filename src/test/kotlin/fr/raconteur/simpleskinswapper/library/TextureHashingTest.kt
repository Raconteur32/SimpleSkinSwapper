package fr.raconteur.simpleskinswapper.library

import org.junit.jupiter.api.Assertions.assertArrayEquals
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import javax.imageio.ImageIO

/** Canonical texture values: decode, skin-dimension gate, byte-for-byte determinism. */
class TextureHashingTest {

    private fun png(width: Int, height: Int, type: Int = BufferedImage.TYPE_INT_ARGB, paint: (BufferedImage) -> Unit = {}): ByteArray {
        val image = BufferedImage(width, height, type)
        paint(image)
        val out = ByteArrayOutputStream()
        ImageIO.write(image, "png", out)
        return out.toByteArray()
    }

    @Test
    fun `a 64x64 skin decodes to its canonical pixels`() {
        val bytes = png(64, 64) { it.setRGB(10, 10, 0xFF112233.toInt()) }
        val value = TextureHashing.canonicalSkinPixels(bytes)
        assertNotNull(value)
        assertEquals(64 * 64 * 4, value!!.size)
        // canonicalSkinPixels and canonicalPixels agree on an accepted skin
        assertArrayEquals(TextureHashing.canonicalPixels(bytes), value)
        // the painted pixel lands at its row-major slot
        assertEquals(0xFF112233.toInt(), readIntAt(value, 10, 10, 64))
    }

    @Test
    fun `a legacy 64x32 skin is accepted`() {
        val bytes = png(64, 32)
        val value = TextureHashing.canonicalSkinPixels(bytes)
        assertNotNull(value)
        assertEquals(64 * 32 * 4, value!!.size)
    }

    @Test
    fun `wrong dimensions are rejected`() {
        assertNull(TextureHashing.canonicalSkinPixels(png(32, 32)))
        assertNull(TextureHashing.canonicalSkinPixels(png(128, 128)))
        assertNull(TextureHashing.canonicalSkinPixels(png(64, 16)))
    }

    @Test
    fun `corrupt bytes are rejected`() {
        assertNull(TextureHashing.canonicalSkinPixels("not a png".toByteArray()))
        assertNull(TextureHashing.canonicalPixels("not a png".toByteArray()))
    }

    @Test
    fun `identical pixels from different encodings share one canonical value`() {
        // Same pixels, different image types: ImageIO encodes them with different PNG
        // color types (the "resave churn" the canonical value exists to absorb).
        val paint: (BufferedImage) -> Unit = { it.setRGB(3, 7, 0xFF445566.toInt()) }
        val a = png(64, 64, BufferedImage.TYPE_INT_ARGB, paint)
        val b = png(64, 64, BufferedImage.TYPE_4BYTE_ABGR, paint)
        assertEquals(
            TextureHashing.toHex(TextureHashing.sha256.digest(TextureHashing.canonicalSkinPixels(a)!!)),
            TextureHashing.toHex(TextureHashing.sha256.digest(TextureHashing.canonicalSkinPixels(b)!!)),
        )
    }

    private fun readIntAt(value: ByteArray, x: Int, y: Int, width: Int): Int {
        val i = (y * width + x) * 4
        return ((value[i].toInt() and 0xFF) shl 24) or
            ((value[i + 1].toInt() and 0xFF) shl 16) or
            ((value[i + 2].toInt() and 0xFF) shl 8) or
            (value[i + 3].toInt() and 0xFF)
    }
}
