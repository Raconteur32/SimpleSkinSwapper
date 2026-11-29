## 1. Staging safety (SkinAddPanel)

- [x] 1.1 In the from-file callback, copy the picked file's bytes into `stagingFile()` and stage that path (keep the picked file's base name as the suggested display name); on read failure set `addError` to the unreadable-skin message and stage nothing. Verify: picking a PNG stages a preview from the copy and the original file mtime/content is untouched.
- [x] 1.2 Add the containment guard to `cleanupStaging()`: delete only when the file's canonical path is inside the canonical game directory. Verify: `./gradlew compileKotlin` passes and a cancel with a staged copy still removes the staging file.

## 2. Footer gating (SkinLibraryScreen)

- [x] 2.1 Hold field references to the three footer buttons built in `initBandAndFooter` and toggle their `active` from `overlays.anyOpen` in the render pass (next to the existing per-frame widget polling). Verify: with an overlay open the buttons render dimmed, ignore clicks, and are skipped by keyboard focus traversal (Tab).
- [x] 2.2 Verify buttons recover when the last overlay closes: after closing the add/detail panel, Done closes the screen and open-folder/config respond again.

## 3. Behavior verification

- [x] 3.1 Manual pass over the delta scenarios: cancel / Escape / click-away (Done) with a staged from-file pick keeps the original; picking a PNG from `skins/` and canceling leaves the library texture and its skin intact; confirming an add still lands the skin and leaves the original; MC-name staging still discards its download copy on cancel.
- [x] 3.2 Run the gates: `./gradlew compileKotlin` and `./gradlew detekt` clean; no detekt ledger additions needed.
