package fr.raconteur.simpleskinswapper

import org.slf4j.Logger
import org.slf4j.LoggerFactory

/** The single mod-wide slf4j logger, named after [SimpleSkinSwapper.MOD_ID]. Root-level
 *  (like SkinType, SkinTextureLoader) so every layer — including the dependency-free `data`
 *  leaf — can log without importing the Fabric init class; the const is inlined here, so
 *  this carries no runtime reference to the init class. Unit tests see slf4j-api only
 *  (NOP provider): log calls are safe, output is expected to vanish. */
object ModLog {
    @JvmField
    val LOGGER: Logger = LoggerFactory.getLogger(SimpleSkinSwapper.MOD_ID)
}
