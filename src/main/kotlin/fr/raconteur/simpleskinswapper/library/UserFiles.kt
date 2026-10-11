package fr.raconteur.simpleskinswapper.library

import java.nio.file.Files
import java.nio.file.Path

/**
 * The skins folder's `User Files` sub-folder: the archive of every original file the mod
 * ingested from outside (legacy library files, external drops). Preservation moves the
 * original there untouched — the folder's contract — never overwriting an existing namesake.
 */
object UserFiles {

    /** Sub-folder name under the skins dir holding preserved originals. */
    const val DIR_NAME = "User Files"

    /** Moves [original] into [skinsDir]'s `User Files` sub-folder, never overwriting an
     *  existing namesake; returns the preserved copy's path. */
    fun preserve(skinsDir: Path, original: Path): Path {
        val dir = skinsDir.resolve(DIR_NAME)
        Files.createDirectories(dir)
        val name = original.fileName.toString()
        var target = dir.resolve(name)
        var i = 2
        while (Files.exists(target)) {
            val base = if (name.endsWith(".png")) name.removeSuffix(".png") else name
            target = dir.resolve("$base ($i).png")
            i++
        }
        Files.move(original, target)
        return target
    }
}
