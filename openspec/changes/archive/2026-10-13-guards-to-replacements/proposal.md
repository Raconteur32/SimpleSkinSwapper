# Guards → Replacements

## Why

The single source tree carries ~40 `//? if` conditional blocks (78 directive lines) across 17 files. Analysis shows ~35 of them encode pure symbol renames between version APIs — the same class of divergence already handled textually by `stonecutter.gradle.kts` replacements. Guards put the divergence inside the code (every reader must mentally resolve both branches); replacements keep it outside, in one config file. Converting them makes the sources read as a single version flavor and shrinks the generated per-version diffs to the genuinely structural divergences.

## What Changes

- Extend the replacement rules in `stonecutter.gradle.kts` with the rename families currently expressed as guards:
  - `>=26.1`: `render` ↔ `extractRenderState`, `renderWidget` ↔ `extractWidgetRenderState`, `.text(` ↔ `.drawString(` (subsumes the narrow `Component`-prefixed rule, which is removed), `sendSystemMessage`/`sendOverlayMessage` ↔ `displayClientMessage(…, false/true)` (regex, capture group)
  - `>=26.2`: `client.setScreen` ↔ `client.gui.setScreen`, `client.screen` ↔ `client.gui.screen()` (regex — the old token is a substring of the new one, so a string rule would corrupt 26.2+ output)
  - `>=26.3`: `InputConstants.Type.KEYSYM` ↔ `KEYBOARD`, `RenderPipeline` package swap, `Util.getPlatform().openFile(…)` ↔ `Blaze3D.openPath(…)` + import swap
- Rewrite the guarded source files to keep only the newest-version form (VCS convention already used by replacements).
- Keep guards only for the genuinely structural divergences: the 26.3 SDL file-dialog cluster (async callback vs sync return, `SkinLibraryScreen.kt`) and the `attackTime` line removal (`SkinRenderer.kt`).
- Update `DEV.md` (replacement/guard contract) and the code-review skill conventions.

## Capabilities

### N/A (skip_specs)

No spec-level behavior change — the four mod jars must remain byte-equivalent modulo rebuild. Existing specs describe behavior that must remain true and serve as acceptance criteria.

## Impact

- **Code**: `stonecutter.gradle.kts`, 15 source files (Kotlin + Java mixins)
- **Docs**: `DEV.md`, `.opencode/skills/code-review/SKILL.md`
- **Risk**: replacements are global textual rewrites — mitigated by the validation oracle: the guarded `else` branches define the expected old-version output, so per-version jars must be identical before/after; any difference is traced to its origin before acceptance
