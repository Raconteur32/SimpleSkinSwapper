# Tasks: guards-to-replacements

## 1. Baseline snapshot

- [x] 1.1 `./gradlew build` over the four targets from the clean worktree; snapshot `simpleskinswapper-0.12.0-*.jar` (sha256) and the four `versions/<v>/build/generated/stonecutter/main` trees to `/tmp/opencode/sss-baseline`

## 2. Replacement rules

- [x] 2.1 Rewrite `stonecutter.gradle.kts`: add the `>=26.1` render/text/messaging rules, `>=26.2` screen rules, `>=26.3` KEYSYM/RenderPipeline/Blaze3D rules (D2/D3/D4); drop the narrow `Component`-prefixed text rule

## 3. Source conversion (keep newest form)

- [x] 3.1 Kotlin core: `PlayerMessaging.kt`, `SimpleSkinSwapperClient.kt`, `SectorFillRenderState.kt`, `SkinRenderer.kt` untouched (guard kept)
- [x] 3.2 GUI library: `SkinLibraryScreen.kt` (imports, openPath, setScreen ×2, extractRenderState ×3; SDL cluster kept), `SkinLibraryCard.kt`, `SkinDetailPanel.kt`, `SkinAddCard.kt`, `SkinAddPanel.kt`, `ConfirmPopup.kt`, `AbstractSkinOverlayPanel.kt`
- [x] 3.3 GUI wheel/config: `SkinWheelScreen.kt` (extractRenderState ×3, setScreen), `ServerCommandControllerElement.kt` (extractRenderState + screen), `EdgeSafeButtonWidget.kt`
- [x] 3.4 Java mixins: `MixinTitleScreen.java`, `MixinGameMenuScreen.java`, `MixinClientPlayNetworkHandler.java`
- [x] 3.5 Grep audit: zero remaining `//?` outside the two kept structural clusters; no live `.render(`/`fun render(`/`renderWidget(`/`drawString(`/`.gui.setScreen(`/`.gui.screen(`/`KEYSYM`/`blaze3d.pipeline.RenderPipeline` tokens left in VCS sources

## 4. Validation (acceptance)

- [x] 4.1 Rebuild all four targets; diff generated trees vs baseline — only guard-comment remnants may disappear; investigate anything else
- [x] 4.2 Compare the four jars vs baseline sha256; any mismatch → extract + per-entry diff, identify origin, fix or document
- [x] 4.3 `./gradlew detektAll` green
- [x] 4.4 Update `DEV.md` (replacement contract now covers render/text/screen/messaging/pipeline families; guards reserved for structural deltas) and the code-review skill conventions

## 5. Wrap-up

- [x] 5.1 Walk the changed scenarios (screen opening via wheel key / library button, chat messages, wheel + library rendering) on the active target via `./gradlew runClient` — manual visual pass
