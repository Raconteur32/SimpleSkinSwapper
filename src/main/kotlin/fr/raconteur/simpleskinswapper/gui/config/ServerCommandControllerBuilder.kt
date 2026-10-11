package fr.raconteur.simpleskinswapper.gui.config

import dev.isxander.yacl3.api.Controller
import dev.isxander.yacl3.api.Option
import dev.isxander.yacl3.api.controller.ControllerBuilder
import fr.raconteur.simpleskinswapper.config.ServerCommandEntry

class ServerCommandControllerBuilder(private val option: Option<ServerCommandEntry>) :
    ControllerBuilder<ServerCommandEntry> {

    override fun build(): Controller<ServerCommandEntry> = ServerCommandController(option)

    companion object {
        @JvmStatic
        fun create(option: Option<ServerCommandEntry>): ServerCommandControllerBuilder =
            ServerCommandControllerBuilder(option)
    }
}
