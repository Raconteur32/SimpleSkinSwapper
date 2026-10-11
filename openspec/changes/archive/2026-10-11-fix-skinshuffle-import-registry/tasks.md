## 1. Shared groundwork

- [x] 1.1 Extract `library/UserFiles.kt` from `LibraryMigrator.preserveOriginal` (design D4) and rewire the migrator to it; verify `LibraryMigratorTest` passes untouched
- [x] 1.2 Add `TextureHashing.canonicalSkinPixels` (design D5): decode once, accept 64×64 and 64×32, null otherwise; unit-test it in the existing hashing test scope (valid 64×64, valid 64×32, 32×32 rejected, corrupt bytes rejected); verify `./gradlew test` passes

## 2. Core: drop sweep

- [x] 2.1 Create `library/DropSweep.kt` per design D2/D3: env + registry + namer + preserve + ingest + detectModel injected; unreferenced root PNGs processed preserve-first; duplicate → preserved + root file removed, no skin; new texture → preserved + hash-named texture + default skin; returns the touched filenames; verify the file exists
- [x] 2.2 Unit tests `DropSweepTest` (temp folders, real stores/lifecycle): valid 64×64 drop ingested with detected model and base name, original in `User Files`, root hash-named only; slim pixel layout detected; drop in a migrated library and after a pending legacy migration (migrate first, then sweep, one run); duplicate hash (existing texture, and existing texture under the other model) → preserved + removed, no second skin; verify `./gradlew test` passes
- [x] 2.3 Invalid-file tests: `.txt` file left untouched across runs; corrupt PNG bytes preserved in `User Files`, no skin, not retried on a second run; wrong-dimension PNG (e.g. 32×32) preserved, no skin; registry-referenced hash files and `User Files` contents never processed; verify `./gradlew test` passes

## 3. Reconcile wiring + shells

- [x] 3.1 Add the reconcile function (migrate → sweep → prune, design D1) in `LibraryServices`/facade layer with production wiring (real namer/lifecycle/preserve, `SkinUtils.detectSkinType` wrapped to catch all exceptions and default classic); verify it compiles with `./gradlew build -x test`
- [x] 3.2 Library screen: replace `migrateLegacyLibraryIfNeeded` with the reconcile in `init()`, mark the touched filenames on the watcher before the next drain (design D6); automated by `LibraryFileWatcherTest` (external change fires, grace-marked writes stay silent, bounded callbacks) — the grid refresh itself stays an in-game visual check
- [x] 3.3 Wheel screen: call the reconcile before building its wheels (a dropped skin therefore appears in the wheel at open — state verified by `SkinShuffleImportTest`'s reconcile sequence); verify `./gradlew build -x test` passes
- [x] 3.4 `SkinShuffleImporter` reduced to a Fabric shell (paths + logging) over the testable `library/SkinShuffleImport` core; end-to-end (staging → migrate → sweep → registry, source untouched, marker idempotent) automated in `SkinShuffleImportTest`; an in-game smoke test remains for the visual pass

## 4. Gates

- [x] 4.1 Run the code-review skill gates (detekt, jscpd, Konsist) and fix findings; verify `./gradlew build` is green
