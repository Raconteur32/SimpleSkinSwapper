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
		// 26.4 wave — 26.4 dropped the mouse/delta parameters from the whole extract*
		// render pipeline: GuiGraphicsExtractor now carries them (mouseX()/mouseY()/
		// partialTicks()). The VCS keeps the 26.3 forms (it IS the 26.3 source); every
		// swap below finds the 26.3 form on the 26.4 tree and writes the 26.4 one, and
		// no-ops on the older trees (whose text never contains the new form). Same
		// pattern for the texture API, the widget visibility accessors and the pipeline
		// package moves.
		string(current.parsed >= "26.4") {
			// --- Textures: DynamicTexture/TextureManager.register became
			// TextureResources.from2dImage + ExternalTextureProvider/registerProvider.
			replace(
				"import net.minecraft.client.renderer.texture.DynamicTexture",
				"import net.minecraft.client.renderer.texture.ExternalTextureProvider\nimport net.minecraft.client.renderer.texture.TextureResources"
			)
			replace("val texture = DynamicTexture(", "val texture = TextureResources.from2dImage(")
			replace(
				"client.textureManager.register(id, texture)",
				"client.textureManager.registerProvider(id, ExternalTextureProvider(texture))"
			)

			// --- RenderPipeline (the class) left renderpearl for blaze3d again in 26.4,
			// and the RenderPipelines registry moved under .renderer.pipeline while the
			// GUI pipelines became GuiPipeline constants (RenderPipelines keeps only the
			// parameter factories). The import swap covers every file that carried it:
			// all their GUI/GUI_TEXTURED uses resolve through GuiPipeline now. GuiPipeline
			// has no other occurrence in the source, so the below-threshold no-op is safe.
			replace("com.mojang.renderpearl.api.pipeline.RenderPipeline", "com.mojang.blaze3d.pipeline.RenderPipeline")
			replace("import net.minecraft.client.renderer.RenderPipelines", "import net.minecraft.client.gui.GuiPipeline")
			replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
			// The SectorFillRenderState pipeline() override: its abstract type switched to
			// GuiPipeline too — the whole-signature swap handles both at once.
			replace(
				"override fun pipeline(): RenderPipeline = RenderPipelines.GUI",
				"override fun pipeline(): GuiPipeline = GuiPipeline.DEFAULT"
			)

			// --- Widget visibility: the field went protected behind isVisible()/
			// setVisible() in 26.4 (26.3 only has the public field).
			replace(".visible = expandedNow && by + 24 >= screen.gridTop", ".setVisible(expandedNow && by + 24 >= screen.gridTop)")
			replace(".visible = expandedNow && by + 44 >= screen.gridTop", ".setVisible(expandedNow && by + 44 >= screen.gridTop)")
			replace(".visible = inCategory", ".setVisible(inCategory)")
		}

		// RenderPipeline (the class) left renderpearl for blaze3d again in 26.4, and the
		// RenderPipelines registry moved under .renderer.pipeline. String swaps: on the
		// matching trees the old form is found and rewritten to the new one; below the
		// threshold the new form is absent, so they no-op.
		string(current.parsed >= "26.4") {
			replace("com.mojang.renderpearl.api.pipeline.RenderPipeline", "com.mojang.blaze3d.pipeline.RenderPipeline")
			// The RenderPipelines import becomes the GuiPipeline import on every file that
			// carried it: all their GUI/GUI_TEXTURED uses resolve through GuiPipeline now.
			replace("import net.minecraft.client.renderer.RenderPipelines", "import net.minecraft.client.gui.GuiPipeline")
			// The GUI pipelines became GuiPipeline constants in 26.4 (RenderPipelines keeps
			// only the parameter factories). The VCS keeps the 26.3 forms — including the
			// SectorFillRenderState pipeline() override, whose abstract type switched to
			// GuiPipeline; the whole-signature swap handles both at once. GuiPipeline has
			// no other occurrence in the source, so the below-threshold no-op is safe.
			replace("RenderPipelines.GUI_TEXTURED", "GuiPipeline.TEXTURED")
			replace("override fun pipeline(): RenderPipeline = RenderPipelines.GUI", "override fun pipeline(): GuiPipeline = GuiPipeline.DEFAULT")
		}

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
			// Screen opening: Util.getPlatform().openFile became Blaze3D.openPath (+ its import)
			replace("import net.minecraft.util.Util", "import com.mojang.blaze3d.Blaze3D")
		}

		// RenderPipeline moved to the renderpearl pipeline package in 26.3 (regex, not a
		// string swap: the 26.4 wave swaps the same token the other way on its own trees,
		// and two string swaps over one token would fight over application order).
		regex(current.parsed >= "26.3") {
			replace("(?!)x", "unused",
				"com\\.mojang\\.renderpearl\\.api\\.pipeline\\.RenderPipeline",
				"com.mojang.blaze3d.pipeline.RenderPipeline")
		}

		regex(current.parsed >= "26.3") {
			replace("(?!)x", "unused", "Blaze3D\\.openPath\\((.*)\\.toPath\\(\\)\\)", "Util.getPlatform().openFile($1)")
		}
	}
}
