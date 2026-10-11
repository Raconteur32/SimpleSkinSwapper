package fr.raconteur.simpleskinswapper.gui.library

import fr.raconteur.simpleskinswapper.SkinType
import fr.raconteur.simpleskinswapper.data.FabricSkinLibraryEnv
import fr.raconteur.simpleskinswapper.gui.SkinUtils
import fr.raconteur.simpleskinswapper.library.DropSweep
import fr.raconteur.simpleskinswapper.library.LibraryServices
import fr.raconteur.simpleskinswapper.library.SkinLifecycle
import fr.raconteur.simpleskinswapper.library.SkinRecord
import fr.raconteur.simpleskinswapper.library.UserFiles

/**
 * One reconciliation pass over the skins folder, run at every library-screen open,
 * wheel-screen open, and watcher event while the library screen is open: the legacy
 * migration when still pending, then the external-drop sweep (manual drops and the
 * SkinShuffle import land here), then pruning of skins whose texture vanished. Returns
 * the root filenames the sweep touched so folder watchers can stay quiet.
 */
object LibraryReconcile {

    @JvmStatic
    fun run(): List<String> {
        LibraryServices.migrator.migrate()
        val touched = DropSweep(
            env = FabricSkinLibraryEnv,
            registry = LibraryServices.registry,
            namer = LibraryServices.namer,
            preserve = { UserFiles.preserve(FabricSkinLibraryEnv.skinsDir(), it) },
            ingest = { png, model, name -> LibraryServices.lifecycle.createSkin(png, model, name) },
            detectModel = ::detectedModel,
        ).sweep()
        for (id in SkinLifecycle.pruneMissingTextures()) SkinCategories.removeEverywhere(id)
        return touched
    }

    // Deliberate total guard: a decode hiccup on one drop must never block reconciliation.
    @Suppress("TooGenericExceptionCaught")
    private fun detectedModel(png: ByteArray): String = try {
        if (SkinUtils.detectSkinType(png) == SkinType.SLIM) SkinRecord.MODEL_SLIM else SkinRecord.MODEL_CLASSIC
    } catch (_: Exception) {
        SkinRecord.MODEL_CLASSIC
    }
}
