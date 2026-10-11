package fr.raconteur.simpleskinswapper.library

import fr.raconteur.simpleskinswapper.SimpleSkinSwapper
import fr.raconteur.simpleskinswapper.data.SkinLibraryEnv
import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path

/**
 * The external-drop half of the reconciliation: every PNG at the skins folder root that
 * no registry entry references is a drop (a manual file-manager copy, the SkinShuffle
 * import). Each drop is preserved FIRST — moved untouched into `User Files/`, the
 * invalid ones included, so nothing is ever retried — then decided from the preserved
 * bytes: a texture hash already present in the folder or the registry means a duplicate
 * (preserved, root file gone, no skin); a new texture becomes a hash-named file and a
 * default skin through [ingest], with the model from [detectModel] and the file base
 * name as display name. Non-PNG files are not this class's business. Returns every
 * filename it touched at the root so callers can silence their folder watchers.
 */
class DropSweep(
    private val env: SkinLibraryEnv,
    private val registry: SkinRegistry,
    private val namer: TextureNamer,
    private val preserve: (Path) -> Path,
    private val ingest: (png: ByteArray, model: String, name: String) -> SkinRecord?,
    private val detectModel: (png: ByteArray) -> String,
) {

    /** Processes every unreferenced root PNG; returns the root filenames touched
     *  (the removed drops and the created textures). */
    fun sweep(): List<String> {
        val referenced = registry.all().mapTo(HashSet()) { it.file }
        val root = env.skinsDir()
        val drops = (root.toFile().listFiles { _, name -> name.lowercase().endsWith(".png") } ?: emptyArray())
            .map { it.toPath() }
            .filterNot { it.fileName.toString() in referenced }
            .sortedBy { it.fileName.toString() }
        val touched = ArrayList<String>()
        for (drop in drops) {
            val name = drop.fileName.toString()
            val preserved = try {
                preserve(drop)
            } catch (e: IOException) {
                SimpleSkinSwapper.LOGGER.warn("DropSweep: could not preserve {}: {}", name, e.message)
                continue
            }
            touched.add(name)
            val bytes = try {
                Files.readAllBytes(preserved)
            } catch (e: IOException) {
                SimpleSkinSwapper.LOGGER.warn("DropSweep: could not read preserved {}: {}", name, e.message)
                continue
            }
            val value = TextureHashing.canonicalSkinPixels(bytes) ?: continue
            val hash = namer.fullHashHex(value)
            val isDuplicate = namer.existingFileNameFor(value) != null ||
                registry.all().any { it.textureHash == hash }
            if (isDuplicate) continue
            val record = ingest(bytes, detectModel(bytes), name.removeSuffix(".png")) ?: continue
            touched.add(record.file)
        }
        return touched
    }
}
