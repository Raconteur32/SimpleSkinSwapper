# Support Minecraft 26.4 (pre-release cycle)

## Why

Minecraft 26.4 is in its pre-release phase (latest: `26.4-pre-2`, Deep Freeze drop, release expected in December). Adding a Stonecutter target now lets us catch API deltas on the pre-releases and ship day-one when 26.4 releases. Every shipped dependency already publishes for 26.4: Fabric API `0.167.1+26.4`, YACL `3.9.11+26.4-fabric`, and ModMenu `22.0.0-alpha.7` (declares `>=26.4-`, so it also runs in the dev runtime — no compileOnly-only tree this cycle).

## What Changes

- New Stonecutter version key `26.4` in `settings.gradle.kts` and `stonecutter.properties.toml`, built against `26.4-pre-2` initially; `deps.minecraft` bumps to `26.4` at release (single-line change, same pattern as the `26.2-rc-2 → 26.2` and `26.3-snapshot-9 → 26.3` cycles).
- `mod.mc_dep = "~26.4-"` in the new version block — the trailing `-` includes pre-releases and the final release, so the published jar stays loadable when 26.4 ships.
- Any new 26.4 API deltas wrapped in `//?` conditionals (structural), or a replacement entry if pure renames — per the DEV.md convention: replacement first, guard only when call shapes diverge.
- Docs: `README.md` supported-versions line, `DEV.md` version table, `.github/workflows/build.yml` version-list comment.

The active/VCS version stays `26.3` (project policy: latest *drop* is active; a pre-release is not a drop). It switches to `26.4` at release, as a separate commit.

## Capabilities

No spec-level behavior changes — this is build tooling (new build target, dependency coordinates). Same category as `support-mc-26-3` and `migrate-to-stonecutter`, which also set `skip_specs: true`.

### New Capabilities

(none)

### Modified Capabilities

(none)

## Impact

- **Build config**: `settings.gradle.kts`, `stonecutter.properties.toml`, possibly `stonecutter.gradle.kts` (new replacements if 26.4 renames symbols).
- **Source**: only if the 26.4 pre-releases changed APIs the mod uses (`//?` conditionals in `src/`).
- **Docs**: `README.md`, `DEV.md`, `.github/workflows/build.yml` comment.
