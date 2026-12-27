# Design: Support Minecraft 26.4

## Context

See proposal.md — Why. Current state: four Stonecutter targets (`1.21.11`, `26.1.2`, `26.2`, `26.3`), with `26.3` as active/VCS version (26.3 is the latest released drop). Per-version coordinates live in `stonecutter.properties.toml`; `mod.mc_dep` is expanded into `fabric.mod.json` during `processResources`. Verified availability for the 26.4 pre-release cycle (2026-11-29):

| Dep | Coordinate for 26.4 | Notes |
|---|---|---|
| Minecraft | `26.4-pre-2` | latest pre-release (Fabric meta); snapshot-10 was the last snapshot |
| Loader | `0.20.1` | stable, up from `0.19.5` on the 26.3 tree |
| Fabric API | `0.167.1+26.4` | published, declares `26.4-pre-1` |
| YACL | `3.9.11+26.4-fabric` | published, declares `26.4-pre-1` — first 26.4-line release; the 26.3 tree stays on `3.9.6+26.3` (its inert-slider bug was fixed upstream here) |
| ModMenu | `22.0.0-alpha.7` | declares `>=26.4-`, loader `>=0.19.2` — compiles and runs in the dev runtime, no compileOnly-only tree this cycle |

The known wrinkle of the 26.3 cycle (SDL windowing failing EGL on native Wayland → `SDL_VIDEODRIVER=x11` in the run config) carries over to any new tree by default; nothing new is expected there.

## Goals / Non-Goals

**Goals:**
- `./gradlew :26.4:build` and `:26.4:runClient` work against `26.4-pre-2`.
- The produced jar declares a Minecraft constraint that covers pre-releases and the 26.4 release.
- Zero changes to the other four targets' builds or behavior.

**Non-Goals:**
- Switching the active/VCS version (stays `26.3` until the 26.4 release).
- Tracking every pre-release; `deps.minecraft` only moves forward if a later one breaks the build.
- Bumping YACL on the older trees (`3.9.6` on 26.1/26.2/26.3 stays — per-tree pins are the established convention).

## Decisions

### D1 — Version key is `26.4`, not `26.4-pre-2`

`settings.gradle.kts` registers `26.4`, and `deps.minecraft = "26.4-pre-2"` carries the pre-release coordinate. This is exactly the `26.3-snapshot-9 → 26.3` cycle the project already ran: at release, one line flips to `deps.minecraft = "26.4"` and nothing else changes. It also keeps Stitcher conditionals clean — `//? if >=26.3` etc. parse the key, and `26.4` compares sanely, whereas a `26.4-pre-2` key would need renaming (and every conditional re-verified) at release.

*Alternative considered:* key `26.4-pre-2` — rejected: rename churn at release and uglier version comparisons.

### D2 — `mod.mc_dep = "~26.4-"`

Fabric's semver: `26.4-pre-2` is a pre-release of `26.4`. The range `~26.4-` (>= 26.4 including pre-releases, < 26.5) therefore matches pre-2 today **and** the final `26.4` release — one constraint for the whole cycle. This mirrors the existing 26.1/26.2/26.3 blocks (`~26.1`, `~26.2-`, `26.3`).

### D3 — Active version stays `26.3`

Project policy (DEV.md): the latest *drop* is the active/VCS version. A pre-release is not a drop. The IDE keeps type-checking 26.3; the 26.4 target is validated by `./gradlew build` and CI, which build all targets anyway. At 26.4 release, a separate commit flips `Set active project to 26.4` / `vcsVersion` (and `Reset active project` discipline applies).

### D4 — Follow-up on release is tracked as an explicit task

When 26.4 releases: bump `deps.minecraft` to `26.4` and switch the active/VCS version. Documented in `tasks.md` as a follow-up section so it isn't forgotten (same as the 26.3 change), and already covered by DEV.md's "Adding support for a new Minecraft drop" checklist.

### D5 — API deltas: replacement first, guard only on structural divergence

Per DEV.md and the `guards-to-replacements` change: pure symbol renames go into `stonecutter.gradle.kts` replacements (regex form with a never-match `"(?!)x"` direct pattern whenever the old token is a substring of the new one); `//?` guards stay reserved for structural deltas (call shapes diverging). The existing guard set (26.3 SDL file-dialog pair, `<26.3` `attackTime`) is not touched unless 26.4 reshapes those call sites.

## Implementation notes

- **Loom bumped 1.15-SNAPSHOT → 1.18.2** (`loomx.loom_version` in `gradle.properties`): mid-port, Mojang mutated the already-released 26.1/26.2 manifests (2026-11-25, minecraft2shell FreeType hotfix — lwjgl-freetype 3.4.1-mojang-2.15.0.3, published only on libraries.minecraft.net). Loom 1.15 never consulted that host for `org.lwjgl` artifacts, breaking the whole build; Loom 1.18 (the series the official 26.x templates use) resolves the patched manifests correctly. A vendored-artifacts workaround was tried and removed once the bump proved sufficient.

## Risks / Trade-offs

- [A later 26.4 pre-release breaks the build before release] → Accepted; we pin `26.4-pre-2` and bump deliberately rather than chasing pre-releases.
- [The 26.4 pre-releases changed a vanilla GUI/render API the mod uses] → The `:26.4:build` + dev client smoke test (library, wheel, config screens) catches this; deltas are wrapped per D5.
- [ModMenu 22.0.0-alpha is unstable] → Dev-runtime-only concern; if an alpha misbehaves, `modLocalRuntime` is dropped for this target (the 26.3-snapshot-9 fallback pattern) and the config screen stays reachable via the carousel's config button.

## Migration Plan

No user-facing migration. Rollback = revert the commit; other targets are untouched.
