plugins {
	id("dev.kikugie.stonecutter")
	kotlin("jvm") version "2.4.10" apply false
}

stonecutter active "26.3"

// Pure symbol renames between the version APIs, applied textually when generating
// the per-version sources. Written as replace(<old form>, <new form>) inside a
// >=threshold block: no-op on versions at/above the threshold (the VCS source only
// carries the new form) and new→old below it. Regex rules with a never-match
// "(?!)x" direct pattern are used whenever the old token is a substring of the new
// one — a string rule would rewrite the new token back on the new targets. Only
// structural deltas (different call shapes, async vs sync flows) remain as //?
// comment conditionals in the sources.
stonecutter parameters {
	replacements {
		// GuiGraphics was split into GuiGraphics/GuiGraphicsExtractor in 26.x.
		// Regex with explicit token boundaries and a no-op direct direction: the
		// plain string form would rewrite the GuiGraphics substring inside the
		// VCS-side GuiGraphicsExtractor tokens on 26.x targets.
		regex(current.parsed >= "26.1") {
			replace("(?!)x", "unused", "\\bGuiGraphicsExtractor\\b", "GuiGraphics")

			// Screen/Widget rendering renamed from render* to extract* in 26.x
			replace("(?!)x", "unused", "\\.text\\(", ".drawString(")
			// LocalPlayer messaging gained the sendSystem/sendOverlay split in 26.x
			// (the arg capture tolerates one nesting level, e.g. translatable(...);
			// no leading dot: PlayerMessaging calls them on the implicit receiver)
			replace("(?!)x", "unused", "\\bsendSystemMessage\\(((?:[^()]|\\([^()]*\\))*)\\)", "displayClientMessage($1, false)")
			replace("(?!)x", "unused", "\\bsendOverlayMessage\\(((?:[^()]|\\([^()]*\\))*)\\)", "displayClientMessage($1, true)")
		}

		string(current.parsed >= "26.1") {
			replace(".drawCenteredString(", ".centeredText(")

			// Screen/Widget rendering overrides renamed in 26.x
			replace(".render(", ".extractRenderState(")
			replace("fun render(", "fun extractRenderState(")
			replace(".renderWidget(", ".extractWidgetRenderState(")
			replace("fun renderWidget(", "fun extractWidgetRenderState(")

			// Fabric API renames
			replace("net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper", "net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper")
			replace("KeyBindingHelper.registerKeyBinding(", "KeyMappingHelper.registerKeyMapping(")
			replace("PayloadTypeRegistry.playC2S()", "PayloadTypeRegistry.serverboundPlay()")
			replace("PayloadTypeRegistry.playS2C()", "PayloadTypeRegistry.clientboundPlay()")

			// GUI render-state classes moved packages (the broad rule also covers the .pip subpackage)
			replace("net.minecraft.client.gui.render.state", "net.minecraft.client.renderer.state.gui")
			// Picture-in-picture GUI rendering renamed the submit methods
			replace("submitPicturesInPictureState", "addPicturesInPictureState")
			replace("submitBlitToCurrentLayer", "addBlitToCurrentLayer")
			replace("submitGuiElement", "addGuiElement")

			// Widget rendering pipeline renames
			replace("renderDefaultSprite", "extractDefaultSprite")
			replace("renderDefaultLabel", "extractDefaultLabel")
			replace("renderContents", "extractContents")
			replace("renderBackground", "extractBackground")
		}

		// Minecraft.screen/setScreen moved under Minecraft.gui in 26.2 — regex rules:
		// the new token contains the old one, so the string form would corrupt 26.2+.
		regex(current.parsed >= "26.2") {
			replace("(?!)x", "unused", "\\.gui\\.setScreen\\(", ".setScreen(")
			replace("(?!)x", "unused", "\\.gui\\.screen\\(\\)", ".screen")
		}

		string(current.parsed >= "26.3") {
			// InputConstants key-type constant renamed in 26.3
			replace("InputConstants.Type.KEYSYM", "InputConstants.Type.KEYBOARD")
			// RenderPipeline moved to the renderpearl pipeline package in 26.3
			replace("com.mojang.blaze3d.pipeline.RenderPipeline", "com.mojang.renderpearl.api.pipeline.RenderPipeline")
			// Screen opening: Util.getPlatform().openFile became Blaze3D.openPath (+ its import)
			replace("import net.minecraft.util.Util", "import com.mojang.blaze3d.Blaze3D")
		}

		regex(current.parsed >= "26.3") {
			replace("(?!)x", "unused", "Blaze3D\\.openPath\\((.*)\\.toPath\\(\\)\\)", "Util.getPlatform().openFile($1)")
		}
	}
}
