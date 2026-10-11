package fr.raconteur.simpleskinswapper.gui

import fr.raconteur.simpleskinswapper.SimpleSkinSwapper
import fr.raconteur.simpleskinswapper.library.SkinShuffleImport
import net.fabricmc.loader.api.FabricLoader
import java.io.IOException

/** Fabric shell over [SkinShuffleImport]: resolves the real paths and logs. */
object SkinShuffleImporter {
    private val SOURCE_DIR = FabricLoader.getInstance().gameDir
        .resolve("config").resolve("skinshuffle").resolve("skins")
    private val MARKER_FILE = SOURCE_DIR.resolve(".sssimported")
    private val TARGET_DIR = FabricLoader.getInstance().gameDir
        .resolve("skins")

    @JvmStatic
    fun importIfNeeded() {
        try {
            val count = SkinShuffleImport(SOURCE_DIR, TARGET_DIR, MARKER_FILE).importIfNeeded()
            if (count > 0) SimpleSkinSwapper.LOGGER.info("SkinShuffleImporter: imported {} skin(s).", count)
        } catch (e: IOException) {
            SimpleSkinSwapper.LOGGER.warn("SkinShuffleImporter: import failed: {}", e.message)
        }
    }
}
