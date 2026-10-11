package fr.raconteur.simpleskinswapper.library

import fr.raconteur.simpleskinswapper.data.SkinLibraryEnv
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.awt.image.BufferedImage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path
import javax.imageio.ImageIO

/** External drops: preserved first, deduplicated by texture hash, ingested as default
 *  skins with a detected model — invalid files preserved without a skin, never retried. */
class DropSweepTest {

    @TempDir
    lateinit var dir: Path

    /** Shared component graph, mirroring the production wiring (one live registry). */
    private inner class Graph(hasher: Hasher = TextureHashing.sha256) {
        val env = SkinLibraryEnv { dir }
        val registry = SkinRegistry(env)
        val namer = TextureNamer(env, hasher)
        val lifecycle = TextureLifecycle(env, registry, namer)

        fun sweep(detect: (ByteArray) -> String = ::pixelDetector): DropSweep = DropSweep(
            env, registry, namer,
            preserve = { UserFiles.preserve(dir, it) },
            ingest = { png, model, name -> lifecycle.createSkin(png, model, name) },
            detectModel = detect,
        )
    }

    private fun pngBytes(
        width: Int, height: Int, type: Int = BufferedImage.TYPE_INT_ARGB,
        paint: (BufferedImage) -> Unit = {},
    ): ByteArray {
        val image = BufferedImage(width, height, type)
        paint(image)
        val out = ByteArrayOutputStream()
        ImageIO.write(image, "png", out)
        return out.toByteArray()
    }

    private fun writeDrop(name: String, bytes: ByteArray): ByteArray {
        Files.write(dir.resolve(name), bytes)
        return bytes
    }

    private fun writeSkinDrop(name: String, slim: Boolean = false): ByteArray =
        writeDrop(name, pngBytes(64, 64) { image ->
            if (slim) image.setRGB(50, 19, 0x00000000) else image.setRGB(50, 19, 0xFFFFFFFF.toInt())
        })

    private fun rootPngs() = (dir.toFile().listFiles { _, n -> n.lowercase().endsWith(".png") } ?: emptyArray())
        .map { it.name }.sorted()

    private fun userFiles() = dir.resolve(UserFiles.DIR_NAME)

    @Test
    fun `a valid drop is ingested with base name and preserved original`() {
        val graph = Graph()
        val bytes = writeSkinDrop("My Skin.png")

        val touched = graph.sweep().sweep()

        val skins = SkinRegistry(SkinLibraryEnv { dir }).all()
        assertEquals(1, skins.size)
        val skin = skins.single()
        assertEquals("My Skin", skin.name)
        assertEquals(SkinRecord.MODEL_CLASSIC, skin.model)
        assertTrue(skin.file.matches(Regex("[0-9a-f]{8}\\.png")), skin.file)
        // root holds only the hash-named texture, the original is preserved untouched
        assertEquals(listOf(skin.file), rootPngs())
        assertEquals(bytes.toList(), Files.readAllBytes(userFiles().resolve("My Skin.png")).toList())
        assertTrue(Files.exists(dir.resolve(skin.file)))
        // the caller learns both touched names: the removed drop and the created texture
        assertEquals(listOf("My Skin.png", skin.file), touched)
    }

    @Test
    fun `a slim pixel layout is detected`() {
        val graph = Graph()
        writeSkinDrop("Alex.png", slim = true)

        graph.sweep().sweep()

        val skin = SkinRegistry(SkinLibraryEnv { dir }).all().single()
        assertEquals(SkinRecord.MODEL_SLIM, skin.model)
    }

    @Test
    fun `migrate then sweep processes a legacy library and drops in one run`() {
        val graph = Graph()
        // legacy library file (any decodable size) + an external drop
        writeDrop("Legacy.png", pngBytes(4, 4))
        writeSkinDrop("Dropped.png")

        LibraryMigrator(
            SkinLibraryEnv { dir }, graph.registry, SkinCardStore(SkinLibraryEnv { dir }),
            TextureHashing.sha256, colorToDye = { "white" },
        ).migrate()
        graph.sweep().sweep()

        val skins = SkinRegistry(SkinLibraryEnv { dir }).all()
        assertEquals(2, skins.size)
        assertEquals(2, rootPngs().size)
        assertTrue(Files.exists(userFiles().resolve("Legacy.png")))
        assertTrue(Files.exists(userFiles().resolve("Dropped.png")))
    }

    @Test
    fun `a duplicate texture drop creates no skin`() {
        val graph = Graph()
        val bytes = writeSkinDrop("One.png")
        graph.sweep().sweep()
        val skin = SkinRegistry(SkinLibraryEnv { dir }).all().single()
        val textureBytes = Files.readAllBytes(dir.resolve(skin.file))

        writeDrop("Two.png", bytes)
        val touched = graph.sweep().sweep()

        assertEquals(1, SkinRegistry(SkinLibraryEnv { dir }).all().size)
        assertEquals(listOf(skin.file), rootPngs())
        // the existing texture's bytes are untouched by the refused re-import
        assertEquals(textureBytes.toList(), Files.readAllBytes(dir.resolve(skin.file)).toList())
        assertTrue(Files.exists(userFiles().resolve("Two.png")))
        assertEquals(listOf("Two.png"), touched)
    }

    @Test
    fun `a prefix-colliding drop lengthens its name and never rewrites the existing texture`() {
        // Digests depend only on canonical byte 0 (bytes 0..3) and byte 1 (byte 4): any
        // two values sharing the first pixel's blue channel collide on the 8-hex prefix
        // but differ in full — the second must land on a lengthened name, without
        // touching the first texture's file or bytes.
        val colliding = Hasher { input ->
            byteArrayOf(input[0], 0, 0, 0, input.getOrElse(1) { 0 }, 0, 0, 0)
        }
        val graph = Graph(colliding)
        val first = writeDrop("A.png", pngBytes(64, 64) { it.setRGB(0, 0, 0x01FF0000.toInt()) })
        val second = writeDrop("B.png", pngBytes(64, 64) { it.setRGB(0, 0, 0x01AA0000.toInt()) })

        graph.sweep().sweep()

        val skins = SkinRegistry(SkinLibraryEnv { dir }).all().sortedBy { it.name }
        assertEquals(2, skins.size)
        assertEquals("01000000.png", skins[0].file)
        assertEquals("01000000aa.png", skins[1].file)
        assertEquals(2, rootPngs().size)
        // the first texture's file still holds its original bytes
        assertEquals(first.toList(), Files.readAllBytes(dir.resolve("01000000.png")).toList())
        assertEquals(second.toList(), Files.readAllBytes(dir.resolve("01000000aa.png")).toList())
    }

    @Test
    fun `a same-hash redrop never rewrites the texture file`() {
        val graph = Graph()
        val bytes = writeSkinDrop("One.png")
        graph.sweep().sweep()
        val file = SkinRegistry(SkinLibraryEnv { dir }).all().single().file
        val before = Files.getLastModifiedTime(dir.resolve(file))

        writeDrop("Two.png", bytes)
        graph.sweep().sweep()

        assertEquals(before, Files.getLastModifiedTime(dir.resolve(file)))
        assertEquals(bytes.toList(), Files.readAllBytes(dir.resolve(file)).toList())
    }

    @Test
    fun `a duplicate hash is refused even when the detector wants the other model`() {
        val graph = Graph()
        val bytes = writeSkinDrop("One.png")
        graph.sweep().sweep()

        // same texture re-dropped, the (mis-detecting) detector asks for slim: the
        // texture-level dedup wins, no second skin on the shared texture
        writeDrop("Two.png", bytes)
        graph.sweep(detect = { SkinRecord.MODEL_SLIM }).sweep()

        val skins = SkinRegistry(SkinLibraryEnv { dir }).all()
        assertEquals(1, skins.size)
        assertEquals(SkinRecord.MODEL_CLASSIC, skins.single().model)
        assertEquals(1, rootPngs().size)
    }

    @Test
    fun `a non-png file is untouched across runs`() {
        val graph = Graph()
        Files.write(dir.resolve("notes.txt"), "hello".toByteArray())

        graph.sweep().sweep()
        graph.sweep().sweep()

        assertEquals("hello", Files.readString(dir.resolve("notes.txt")))
        assertTrue(SkinRegistry(SkinLibraryEnv { dir }).all().isEmpty())
        assertFalse(Files.exists(userFiles().resolve("notes.txt")))
    }

    @Test
    fun `a corrupt png is preserved without a skin and not retried`() {
        val graph = Graph()
        writeDrop("junk.png", "not a png".toByteArray())

        val touched = graph.sweep().sweep()
        assertEquals(0, SkinRegistry(SkinLibraryEnv { dir }).all().size)
        assertTrue(rootPngs().isEmpty())
        assertTrue(Files.exists(userFiles().resolve("junk.png")))
        assertEquals(listOf("junk.png"), touched)

        // second run: the preserved copy is out of the root, nothing happens again
        val touchedAgain = graph.sweep().sweep()
        assertTrue(touchedAgain.isEmpty())
        assertEquals(0, SkinRegistry(SkinLibraryEnv { dir }).all().size)
    }

    @Test
    fun `a wrong-dimension png is preserved without a skin`() {
        val graph = Graph()
        writeDrop("tiny.png", pngBytes(32, 32))

        graph.sweep().sweep()

        assertTrue(SkinRegistry(SkinLibraryEnv { dir }).all().isEmpty())
        assertTrue(rootPngs().isEmpty())
        assertTrue(Files.exists(userFiles().resolve("tiny.png")))
    }

    @Test
    fun `registry textures and user files are never processed`() {
        val graph = Graph()
        graph.lifecycle.createSkin(writeSkinDrop("In Library.png"), SkinRecord.MODEL_CLASSIC, "In Library")
        // a foreign file parked where preservation keeps originals, plus an unrelated user file
        val insideUserFiles = userFiles().resolve("Archived.png")
        Files.createDirectories(userFiles())
        Files.write(insideUserFiles, pngBytes(64, 64))
        val file = Files.readAllBytes(insideUserFiles)

        val touched = graph.sweep().sweep()

        assertTrue(touched.isEmpty())
        assertEquals(1, SkinRegistry(SkinLibraryEnv { dir }).all().size)
        assertEquals(1, rootPngs().size)
        assertEquals(file.toList(), Files.readAllBytes(insideUserFiles).toList())
    }

    /** The production model detection: pixel (50, 19) transparent means slim. */
    private fun pixelDetector(png: ByteArray): String {
        val image = ImageIO.read(ByteArrayInputStream(png))
        val alpha = (image.getRGB(50, 19) ushr 24) and 0xFF
        return if (alpha == 0) SkinRecord.MODEL_SLIM else SkinRecord.MODEL_CLASSIC
    }
}
