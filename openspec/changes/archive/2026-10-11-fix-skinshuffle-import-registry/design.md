## Context

`SkinShuffleImporter.importIfNeeded()` copies PNGs from `config/skinshuffle/skins/` to the `skins/` root at client init and writes `.sssimported`. Since the registry model, root PNGs are only ingested by `LibraryMigrator` — whose `isNeeded()` short-circuits when `skins.json` exists (LibraryMigrator.kt:43) — and the migration only fires from the library screen (SkinLibraryScreen.kt:129). `StartupSkinSync` creates `skins.json` on the first launch (StartupSkinSync.kt:94), so the import drop (and any manual drop) orphans as soon as the registry format exists. The decision recorded with the user: no global watcher, no startup-time ingestion — reconciliation runs at library-screen open, wheel-screen open, and on watcher events while the library screen is open. The lifecycle (`SkinLifecycle.createSkin`) provides canonicalize/dedup/hash-file/registry; `TextureNamer` maps existing files to full hashes; `LibraryMigrator.preserveOriginal` already implements the `User Files` preservation contract; `TextureHashing.canonicalPixels` decodes but does not validate skin dimensions; `SkinUtils.detectSkinType` uses plain `ImageIO` (no game classes) but only catches `IOException`.

## Goals / Non-Goals

**Goals:**

- One reconciliation path for every external file (manual drops, SkinShuffle copies): dedup by canonical hash, preservation in `User Files`, default skin with detected model and base name.
- Graceful handling of invalid files: non-PNG untouched; corrupt PNG or wrong dimensions preserved without a skin, never retried.
- Testable without the game: same seams as the library core.
- Retroactive recovery of PNGs orphaned by the current bug (they are unreferenced root files like any drop).

**Non-Goals:**

- A game-lifetime watcher (decided against: reconciliation happens at screen/wheel open only).
- Changing `SkinLifecycle.createSkin` validation for GUI imports (the dimension gate is the sweep's, not the lifecycle's).
- Reading model info from SkinShuffle's own metadata.
- Non-PNG file handling of any kind.

## Decisions

**D1 — A single reconcile function, called from the three triggers.** `reconcile()` = `migrator.migrate()` (no-op unless legacy data is pending) + drop sweep + `pruneMissingTextures()`. The library screen calls it in `init()` (replacing `migrateLegacyLibraryIfNeeded`); the wheel screen calls it before building its wheels; the library watcher keeps firing screen `init()` — so watcher events re-run the whole reconcile. Alternatives rejected: ingest inside `SkinShuffleImporter` (a privileged second path — the drop must flow like any drop); a startup-time reconcile (decided against with the user: ordering with the `StartupSkinSync` thread would become load-bearing again for no user-visible gain — the first screen or wheel open is immediate in practice). The importer's staging itself is a plain-JVM core (`library/SkinShuffleImport`: copy + marker, source untouched) behind the Fabric shell — same shell/core split as the rest of the change, so the whole flow is unit-tested.

**D2 — The sweep core lives in `library/` as a plain class.** `library/DropSweep.kt` takes: `SkinLibraryEnv`, `SkinRegistry`, `TextureNamer`, a `preserve: (Path) -> Path` preservation function, an `ingest: (png: ByteArray, model: String, name: String) -> SkinRecord?` (the lifecycle), and a `detectModel: (ByteArray) -> String` lambda. The GUI shells wire production implementations (`LibraryServices`, `SkinUtils.detectSkinType` wrapped to catch every exception and default classic — the current `IOException`-only catch would crash on a truncated image at `getRGB`). The core never touches `gui` — Konsist layering holds.

**D3 — Sweep order per file: preserve first, then decide.** Mirroring the migrator's phases: each unreferenced root file is moved to `User Files` first (no-overwrite `name (2).png` naming, extracted into a shared helper — see D4), then decoded/validated from the preserved copy. Consequences: a corrupt or wrong-dimension file is preserved once and leaves the root, so it is never retried; a duplicate is preserved (the user's bytes are kept) while the root copy disappears. Hash comparison uses the namer's existing-file map plus registry hashes — the preserved copy is out of the root and cannot collide with itself.

**D4 — Extract the `User Files` preservation into a shared helper.** `LibraryMigrator.preserveOriginal` moves to a small `library/UserFiles.kt` object (`preserve(env, original): Path`) used by both the migrator and the sweep — the alternative (a second near-identical loop) trips the jscpd duplication gate. The migrator's behavior is unchanged; `LibraryMigratorTest` must stay green untouched.

**D5 — Dimension gate as a decode-time check in `TextureHashing`.** A `canonicalSkinPixels(png): ByteArray?` variant: decodes once, accepts 64×64 and 64×32, returns null otherwise (same contract as `canonicalPixels`). The sweep uses it; `createSkin` keeps accepting anything decodable so GUI imports behave exactly as before. Rationale for gating drops at all: the reconciliation runs unattended on unvetted files, and a non-skin image in the registry renders broken wheels and previews with no UI to fix or remove it; the GUI flow has a preview and an explicit user action.

**D6 — Self-trigger marking for sweep writes.** The library watcher grace-marks its own writes per filename (`markSelfTriggered`). The sweep runs synchronously from screen `init()` — which the watcher callback invokes — so its moves/deletes land as queued events. The sweep returns the list of filenames it touched (or accepts a `mark: (String) -> Unit` callback) and the screen marks them before the next `pollChanges()` drain. Without this the sweep would re-trigger itself in a loop. The watched folder is a `start()` parameter (default: the game's skins path) so the watcher mechanics run under plain JVM tests.

## Risks / Trade-offs

- [Drops ingested only at screen/wheel open] → accepted with the user; a drop during plain gameplay lands at the next open (or next launch's first open). Documented in the spec wording.
- [Wrong-dimension images rejected where the GUI would accept them] → intentional asymmetry (D5); the preserved original stays in `User Files` so nothing is lost, and the log names the file.
- [Reconcile on every watcher event re-runs migrate+prune] → all three steps are cheap no-ops on a settled library (one `listFiles`, map lookups); the existing screen already re-inits on every event.
- [SkinShuffle copies preserved into `User Files` like manual drops] → consistent and harmless: `User Files` is the archive of everything ingested from outside; the SkinShuffle source folder keeps its own originals.

## Migration Plan

Self-contained code change; no persisted format changes (`skins.json`, categories files, marker, `User Files` layout all keep their shape). Affected installs recover their orphaned PNGs at the first library or wheel open after updating. Rollback = revert the commit.

## Open Questions

(none)
