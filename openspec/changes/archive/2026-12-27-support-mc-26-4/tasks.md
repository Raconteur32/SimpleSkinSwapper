# Tasks: Support Minecraft 26.4

## 1. Register the 26.4 target

- [x] 1.1 Add `"26.4" to "26.4"` to `versions(...)` in `settings.gradle.kts` (keep `vcsVersion = "26.3"`).
- [x] 1.2 Add a `["26.4"]` block to `stonecutter.properties.toml`:
  - `deps.minecraft = "26.4-pre-2"`, `deps.fabric_loader = "0.20.1"`, `deps.fabric_api = "0.167.1+26.4"`
  - `deps.modmenu = "22.0.0-alpha.7"`, `deps.yacl = "3.9.11+26.4-fabric"`
  - `mod.version = "0.12.0-26.4"`, `mod.mc_dep = "~26.4-"`, `mod.loader_dep = ">=0.19.2"`

## 2. Build and fix API deltas

- [x] 2.1 Run `./gradlew :26.4:build`; express any 26.4 API breakage as a replacement in `stonecutter.gradle.kts` first (pure renames; regex form with a `"(?!)x"` never-match direct pattern when the old token is a substring of the new one), or a `//?` conditional when call shapes diverge — per DEV.md conventions.
- [x] 2.2 Run `./gradlew build` — all five targets (`1.21.11`, `26.1.2`, `26.2`, `26.3`, `26.4`) pass; `./gradlew detektAll` clean (no detekt ledger additions needed).

## 3. Dev runtime

- [x] 3.1 `./gradlew :26.4:runClient` — the client starts on 26.4-pre-2. (Known: `SDL_VIDEODRIVER=x11` run-config override required on this machine — carry over from the 26.3 tree if not inherited.)
- [x] 3.2 Smoke test in dev client: library screen opens and scrolls, skin wheel opens, config screen (YACL 3.9.11) opens and edits persist, menu buttons appear on title/pause screens, ModMenu 22.0.0-alpha.7 loads in the dev runtime.
- [x] 3.3 Verify the built jar's `fabric.mod.json` (in `versions/26.4/build/libs/`) has `"minecraft": "~26.4-"`.
- [x] 3.4 In-game pass on a real 26.4 instance (user): skin swap through the wheel and the library, external-drop ingestion, SkinShuffle import.

## 4. Docs

- [x] 4.1 Update `README.md` supported-versions line to include 26.4 (pre-release). (No-op: the dedicated line was dropped in the post-release cleanup; the intro line is generic — "1.21.11 and 26.x".)
- [x] 4.2 Update `DEV.md`: version table row for `26.4`.
- [x] 4.3 Update the version list in the `.github/workflows/build.yml` comment.

## 5. Follow-up at 26.4 release (not part of this change's completion)

- [x] 5.1 Watch for a 26.4 pre-release refresh (rc/final) that changes coordinates (Fabric API, ModMenu leaving alpha) and bump deliberately if the build breaks.
- [x] 5.2 When 26.4 releases: set `deps.minecraft = "26.4"`, switch active/VCS version to `26.4` in a separate commit (`Set active project to 26.4` + `vcsVersion`), update DEV.md table note. Done directly against 26.4.1: `deps.minecraft` → `26.4.1`, fabric_api → `0.170.1+26.4.1`, ModMenu → `22.0.0-rc.3`, YACL unchanged. The switch needed the `RenderPipeline` package rule rewritten as a single two-sided condition (`renderpearl` is 26.3-only).
