## Why

The SkinShuffleImporter plants raw user-named PNGs at the root of `skins/` and relies on the one-shot legacy migration to ingest them. Since the registry model, that migration is gated on `skins.json` being absent — and `StartupSkinSync` (background thread started right after the import at client init) creates `skins.json` on the first launch. Result: imported SkinShuffle skins become permanent orphans — never ingested, invisible in the library, never cleaned up — and the `.sssimported` marker prevents any retry. The same gap already swallows manual drops: the spec says a manually dropped file is ignored, so users have no way to add skins by dropping files into the folder.

## What Changes

- New generic reconciliation of external files in the skins folder, replacing the ignored-drop behavior. Triggered when the library screen opens, when the wheel screen opens, and on external folder changes while the library screen is open (its existing watcher). The game runs no background watcher.
- For every root PNG not referenced by the registry: compute the canonical texture hash. If a texture with the same hash already exists, the original is preserved in `User Files/` and the root file removed — no new skin. Otherwise the original is preserved in `User Files/`, a hash-named texture is created and a default skin registered with the pixel-detected model and the file base name as display name.
- Invalid drops are handled gracefully: non-PNG files stay untouched; a PNG that does not decode or has non-skin dimensions (neither 64×64 nor 64×32) is preserved in `User Files/` with a warning, creating no skin.
- The SkinShuffleImporter itself keeps its copy-to-root + marker behavior unchanged; its drop now lands in the registry through the reconciliation. As a side effect, PNGs orphaned by the current bug on affected installs are recovered at the first library or wheel open.
- **BREAKING** (spec-level): manually dropped PNG files are no longer ignored — they become skins.

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `skin-library`: the SkinShuffle import now lands via the reconciliation at the first library or wheel open (no longer assumed to run at startup); the "manually dropped file is ignored" behavior is replaced by drop ingestion with dedup, preservation and default-skin creation.

## Impact

- `library/` — new drop-sweep core (plain JVM testable, same seams as `LibraryMigrator`); extraction of the `User Files/` preservation helper shared with `LibraryMigrator` (duplication gate); a dimension-validating canonical decode variant in `TextureHashing`.
- `gui/library/SkinLibraryScreen.kt` — the init-time reconciliation replaces `migrateLegacyLibraryIfNeeded` (migrate + sweep + prune); the watcher wiring stays, with self-trigger marking extended to sweep writes.
- `gui/SkinWheelScreen.kt` — reconciliation call at open.
- `gui/SkinShuffleImporter.kt` — unchanged or near-unchanged (marker/copy stay).
- Tests: new sweep unit tests (both library states, dedup, invalid files — non-PNG, corrupt PNG, wrong dimensions, model detection, User Files feeding, watcher grace); existing `LibraryMigratorTest` must keep passing after the helper extraction.
