package fr.raconteur.simpleskinswapper.library

import java.io.IOException
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.StandardCopyOption

/**
 * One-shot staging of the SkinShuffle skins folder into the skins folder: every source
 * PNG is copied under its own name (existing destinations kept), then a marker file is
 * written so later launches skip the copy. The copied files carry no privilege — they
 * reach the registry through the ordinary reconciliation (drop sweep). The source folder
 * is never modified. Unit-tested in plain JVM; the Fabric shell only resolves the paths.
 */
class SkinShuffleImport(
    private val sourceDir: Path,
    private val targetDir: Path,
    private val markerFile: Path,
) {

    /** Copies the pending source PNGs; returns how many files were copied. No-op
     *  (0) when the source folder is missing or the marker file already exists.
     *  @throws IOException when the copy or the marker write fails mid-way. */
    fun importIfNeeded(): Int {
        if (!Files.isDirectory(sourceDir) || Files.exists(markerFile)) return 0
        Files.createDirectories(targetDir)
        var count = 0
        Files.list(sourceDir).use { files ->
            for (file in files.toList()) {
                if (!file.fileName.toString().lowercase().endsWith(".png")) continue
                val dest = targetDir.resolve(file.fileName)
                if (!Files.exists(dest)) {
                    Files.copy(file, dest, StandardCopyOption.COPY_ATTRIBUTES)
                    count++
                }
            }
        }
        Files.createFile(markerFile)
        return count
    }
}
