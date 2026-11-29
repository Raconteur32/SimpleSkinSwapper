# Development

## Multi-version setup

All supported Minecraft versions are built from a single source tree using [Stonecutter](https://codeberg.org/stonecutter/stonecutter) (with [loom-back-compat](https://codeberg.org/KikuGie/loom-back-compat) selecting the right Fabric Loom variant per version: remap for 1.21.x, no-remap for the unobfuscated 26.x jars).

| Version key | Minecraft | Java | Notes |
|-------------|-----------|------|-------|
| `1.21.11`   | 1.21.11   | 21   | Mojang mappings applied by loom |
| `26.1.2`    | 26.1.2    | 25   | unobfuscated |
| `26.2`      | 26.2      | 25   | |
| `26.3`      | 26.3      | 25 | active/VCS version. ModMenu 21.0.0-beta.1 (declares 26.3-rc-1) runs in the dev runtime. The run config forces `SDL_VIDEODRIVER=x11` on Linux: the new SDL windowing fails EGL init on native Wayland (override by setting the var yourself) |
| `26.4`      | 26.4-pre-2 | 25 | pre-release target; `deps.minecraft` bumps to `26.4` at release, which also becomes the active/VCS version. The SDL note above applies (built `>=26.3`) |

## Common tasks

- `./gradlew build` — build **all** versions; jars land in `versions/<version>/build/libs/`
- `./gradlew :<version>:build` — build one version (e.g. `:1.21.11:build`)
- `./gradlew :<version>:runClient` — run a client for one version (run dir: `versions/<version>/run/`)
- `Set active project to <version>` (Gradle task) — switch the IDE/committed source to another version; commit such switches separately from real changes
- `Reset active project` — restore the source to the VCS version state before committing
- `scripts/hotspots.sh` — hotspot table (git churn × size × jscpd clones); run from the repo root
- Kotlin **warnings are errors** on every tree: after a MC version bump, a deprecation wave fails CI by design (drift alarm). Triage per warning — fix it, or `@Suppress` at the site with a justifying comment (never blanket).

## Changelog

`CHANGELOG.md` at the repo root, newest version first, written at release time (same commit as the version bump). One section per release, always the same shape:

```markdown
# <version>

- <one user-facing change per line>
```

Rules: user-facing changes only — refactors, build and CI work stay out. A fix to a feature introduced in the *same* release folds into that feature's line instead of getting its own "Fixed" entry. English, plain sentences, no subsections. The previous version's boundary is what actually shipped (the last Modrinth publish), not the version-bump commit: anything landed between the bump and the publish already belongs to the previous release.

## Atlas

`docs/atlas.md` is the regenerable map of the codebase: package dependencies, data flows,
screen/overlay lifecycles, version-guard matrix, hotspots and open questions. It carries an
"as of" commit header — **regenerate it** (agent pass over the source + hotspots run) after
any structural change (new package, screen, store, or refactor of the ones it documents) or
whenever a question needs answering, then commit the refreshed snapshot. The diagrams answer
"what/where"; the archived OpenSpec changes answer "why".

## Where things live

- `src/` — the single shared source tree (Kotlin; mixins in Java)
- `stonecutter.properties.toml` — per-version dependency coordinates (Minecraft, loader, Fabric API, modmenu, yacl) and the per-version `fabric.mod.json` constraints
- `stonecutter.gradle.kts` — Stonecutter configuration: active version and textual **replacements** for pure symbol renames between versions
- `build.gradle.kts` — the shared build script applied to every version project

## Version-specific code

Two mechanisms, used deliberately — replacements are the default, guards the exception:

1. **Replacements** in `stonecutter.gradle.kts` for pure symbol renames between version APIs — same signature, same arity, only names/spelling move. Rules follow `replace(<old form>, <new form>)` inside a `>=threshold` block: no-op on versions at/above the threshold (the VCS source only carries the new form) and new→old below it. Two forms:
   - **string** rules when each token is unambiguous (`.drawCenteredString(` ↔ `.centeredText(`, Fabric API FQNs, `KEYSYM` ↔ `KEYBOARD`…)
   - **regex** rules with a never-match `"(?!)x"` direct pattern whenever the old token is a substring of the new one (a string rule would rewrite the new token back on new targets) or a capture group is needed: `\.gui\.setScreen\(` → `.setScreen(`, `\.text\(` → `.drawString(`, `sendSystemMessage(args)` → `displayClientMessage(args, false)`, `GuiGraphicsExtractor` (word-boundary)…

2. **`//? if` comment conditionals** (Stitcher), reserved for structural deltas — different call shapes or whole divergent blocks. Currently exactly two clusters: the 26.3 SDL file-dialog pair (async callback vs sync return) and the `<26.3` `attackTime` line:
   ```kotlin
   //? if >=26.3 {
   openSkinFileDialog(onPicked)
   //?} else {
   /*val selected = openSkinFileDialog() ?: return
   onPicked(selected)
   *///?}
   ```
   The source is always valid Kotlin for the *active* version; other versions' code stays wrapped in `/* */` until Stonecutter processes it.

   Replacements also rewrite the text inside those commented branches (e.g. `.gui.screen()` becomes `.screen` inside an old-version comment) — harmless, comments don't compile.

CI builds every version on push (`.github/workflows/build.yml`) — the IDE only type-checks the active version, so cross-version breakage is caught there or by a local `./gradlew build`.

## Adding support for a new Minecraft drop

1. Add the version to `stonecutter { create(...) }` in `settings.gradle.kts`
2. Add its section to `stonecutter.properties.toml` (dependency coordinates, `mod.version`, `mod.mc_dep`, `mod.loader_dep`)
3. `./gradlew :<new>:build`, then express any new API deltas as a replacement first (pure renames); fall back to `//?` conditionals only when call shapes actually diverge
