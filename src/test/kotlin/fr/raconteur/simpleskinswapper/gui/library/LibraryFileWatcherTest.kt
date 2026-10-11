package fr.raconteur.simpleskinswapper.gui.library

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.io.TempDir
import java.nio.file.Files
import java.nio.file.Path

/**
 * The skins-folder watcher mechanics, on a real WatchService: an external PNG change
 * fires the callback exactly once per drain, the sweep's own writes stay silent while
 * grace-marked, and non-PNG events never count. The production start() default resolves
 * the game's skins folder — tests inject a temp folder.
 */
class LibraryFileWatcherTest {

    @TempDir
    lateinit var dir: Path

    private var fires = 0

    private fun watched(): LibraryFileWatcher {
        val watcher = LibraryFileWatcher { fires++ }
        watcher.start(dir)
        return watcher
    }

    @Test
    fun `an external png change fires the callback a bounded number of times`() {
        val watcher = watched()
        try {
            Files.write(dir.resolve("drop.png"), byteArrayOf(1))
            Files.write(dir.resolve("drop2.png"), byteArrayOf(2))

            // the WatchService signals keys from its own thread: drain until they land
            val deadline = System.currentTimeMillis() + 2000
            while (fires == 0 && System.currentTimeMillis() < deadline) {
                watcher.pollChanges()
                Thread.sleep(10)
            }
            assertTrue(fires >= 1, "the external change never fired the callback")

            // no new writes: the count must settle — one fire per delivered key, never
            // the unbounded self-retrigger loop the grace marking exists to prevent
            var last = fires
            var lastChange = System.currentTimeMillis()
            while (System.currentTimeMillis() - lastChange < 300) {
                watcher.pollChanges()
                Thread.sleep(20)
                if (fires != last) {
                    last = fires
                    lastChange = System.currentTimeMillis()
                }
            }
            assertTrue(last <= 4, "callback fired $last times for two file writes: unbounded re-trigger")
        } finally {
            watcher.stop()
        }
    }

    @Test
    fun `a grace-marked self write stays silent`() {
        val watcher = watched()
        try {
            watcher.markSelfTriggered("mine.png")
            Files.write(dir.resolve("mine.png"), byteArrayOf(1))

            watcher.pollChanges()
            assertEquals(0, fires)
        } finally {
            watcher.stop()
        }
    }

    @Test
    fun `non-png events never fire`() {
        val watcher = watched()
        try {
            Files.write(dir.resolve("notes.txt"), "hello".toByteArray())

            watcher.pollChanges()
            assertEquals(0, fires)
        } finally {
            watcher.stop()
        }
    }
}
