package fr.raconteur.simpleskinswapper.library

import fr.raconteur.simpleskinswapper.data.SkinLibraryEnv
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.awt.image.BufferedImage
import java.io.ByteArrayOutputStream
import java.nio.file.Files
import java.nio.file.Path
import javax.imageio.ImageIO

/** The SkinShuffle staging: copies pending source PNGs once, marks done, keeps the
 *  source folder and existing destinations intact — then the ordinary reconciliation
 *  (migrate + sweep) carries the copied files into the registry like any drop. */
class SkinShuffleImportTest {

    @TempDir
    lateinit var dir: Path

    private val sourceDir: Path get() = dir.resolve("skinshuffle")
    private val targetDir: Path get() = dir.resolve("skins")
    private val markerFile: Path get() = sourceDir.resolve(".sssimported")

    private fun importer() = SkinShuffleImport(sourceDir, targetDir, markerFile)

    private fun writeSource(name: String, bytes: ByteArray): ByteArray {
        Files.createDirectories(sourceDir)
        Files.write(sourceDir.resolve(name), bytes)
        return bytes
    }

    private fun tinyPng(color: Int): ByteArray {
        val image = BufferedImage(4, 4, BufferedImage.TYPE_INT_ARGB)
        image.setRGB(1, 1, color)
        val out = ByteArrayOutputStream()
        ImageIO.write(image, "png", out)
        return out.toByteArray()
    }

    private fun skinPng(): ByteArray {
        val image = BufferedImage(64, 64, BufferedImage.TYPE_INT_ARGB)
        image.setRGB(50, 19, 0xFFFFFFFF.toInt())
        val out = ByteArrayOutputStream()
        ImageIO.write(image, "png", out)
        return out.toByteArray()
    }

    @Test
    fun `the drop copies pending pngs once and marks done`() {
        val a = tinyPng(0xFF112233.toInt())
        val b = tinyPng(0xFF445566.toInt())
        writeSource("A.png", a)
        writeSource("B.png", b)
        writeSource("notes.txt", "hello".toByteArray())

        assertEquals(2, importer().importIfNeeded())

        assertEquals(a.toList(), Files.readAllBytes(targetDir.resolve("A.png")).toList())
        assertEquals(b.toList(), Files.readAllBytes(targetDir.resolve("B.png")).toList())
        assertFalse(Files.exists(targetDir.resolve("notes.txt")))
        assertTrue(Files.exists(markerFile))
        // the source folder is untouched (plus the marker the import writes there)
        assertEquals(setOf("A.png", "B.png", "notes.txt", ".sssimported"), sourceDir.toFile().listFiles()!!.map { it.name }.toSet())
        assertEquals(a.toList(), Files.readAllBytes(sourceDir.resolve("A.png")).toList())

        // a later launch does not copy again
        assertEquals(0, importer().importIfNeeded())
    }

    @Test
    fun `existing destinations are kept`() {
        val existing = tinyPng(0xFF999999.toInt())
        Files.createDirectories(targetDir)
        Files.write(targetDir.resolve("A.png"), existing)
        writeSource("A.png", tinyPng(0xFF112233.toInt()))
        writeSource("B.png", tinyPng(0xFF445566.toInt()))

        assertEquals(1, importer().importIfNeeded())

        assertEquals(existing.toList(), Files.readAllBytes(targetDir.resolve("A.png")).toList())
        assertTrue(Files.exists(targetDir.resolve("B.png")))
    }

    @Test
    fun `a missing source folder is a no-op`() {
        assertEquals(0, importer().importIfNeeded())
        assertFalse(Files.exists(targetDir))
    }

    @Test
    fun `the staged drop reaches the registry through the reconciliation`() {
        val env = SkinLibraryEnv { targetDir }
        val registry = SkinRegistry(env)
        val namer = TextureNamer(env, TextureHashing.sha256)
        val lifecycle = TextureLifecycle(env, registry, namer)
        val new = writeSource("New.png", skinPng())
        writeSource("Dup.png", new)
        writeSource("Junk.png", "not a png".toByteArray())
        assertEquals(3, importer().importIfNeeded())

        // the production reconcile sequence at library/wheel open
        LibraryMigrator(
            env, registry, SkinCardStore(env), TextureHashing.sha256, colorToDye = { "white" },
        ).migrate()
        DropSweep(
            env, registry, namer,
            preserve = { UserFiles.preserve(targetDir, it) },
            ingest = { png, model, name -> lifecycle.createSkin(png, model, name) },
            detectModel = { SkinRecord.MODEL_CLASSIC },
        ).sweep()

        val skins = registry.all()
        assertEquals(1, skins.size)
        // the sweep processes drops sorted: "Dup.png" comes first and becomes the skin,
        // "New.png" (same texture) is preserved as a duplicate — deterministic either way
        assertEquals("Dup", skins.single().name)
        assertEquals(listOf(skins.single().file), rootPngs())
        val userFiles = targetDir.resolve(UserFiles.DIR_NAME)
        assertTrue(Files.exists(userFiles.resolve("New.png")))
        assertTrue(Files.exists(userFiles.resolve("Dup.png")))
        assertTrue(Files.exists(userFiles.resolve("Junk.png")))
        assertTrue(Files.exists(markerFile))
    }

    private fun rootPngs() = (targetDir.toFile().listFiles { _, n -> n.lowercase().endsWith(".png") } ?: emptyArray())
        .map { it.name }.sorted()
}
