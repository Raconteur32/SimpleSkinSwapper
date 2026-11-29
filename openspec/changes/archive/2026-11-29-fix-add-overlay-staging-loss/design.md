## Context

The add-skin overlay has two staging sources with asymmetric ownership today: the MC-name download writes the fetched bytes to the mod's staging file (`gameDir/.simpleskinswapper-add-staging.png`) and stages that path, while the file picker hands the picked path straight to `stage()` — so `stagedFile` aliases the user's original file. The panel's close contract treats `stagedFile` as disposable (`cleanupStaging()` deletes it on every non-confirm close: Cancel, Escape, click-away). Click routing makes the footer the likeliest trigger: the overlay's target rect stops 24 px above the screen bottom while the footer buttons sit from `height-22`, so a Done click lands outside the panel, hits the click-away close, and the staged (original) file is deleted. The footer buttons are vanilla `Button`s built inline in `initBandAndFooter` with no field references; overlays have no single open/close funnel (`pruneClosed()` runs per render frame).

## Goals / Non-Goals

**Goals:**
- Both staging sources converge on one convention: staged state always points at a mod-owned file inside the game directory.
- No close path can ever delete a file outside the game directory (defense in depth independent of the convention).
- The footer's affordance matches reality: buttons dim and go inert while an overlay panel is open.

**Non-Goals:**
- No change to the click-away-close behavior itself (it stays the panel's dismissal gesture).
- No gating change for the confirmation popup-only state (it already swallows all clicks screen-wide).
- No fix for the spec/code drift around the add overlay's file-name field (separate concern).

## Decisions

**Copy on pick, not an ownership flag.** The from-file callback reads the picked file's bytes, writes them to `stagingFile()`, and stages that path. Both sources then share one invariant (staged file = mod-owned staging file), so `cleanupStaging()` keeps its "temporary by design" semantics unchanged for the happy paths. Alternatives rejected: keeping the reference and never deleting (leaves the MC-name temp file behind on every cancel, and still deletes a library texture when the user picks a PNG that lives in `skins/`), or an `isTemporary` flag threaded through `stage()` (two conventions to keep straight at every future call site). Pick-read failure reuses the existing `addError` mechanism with the unreadable-skin message.

**Guard the delete by canonical path containment.** `cleanupStaging()` additionally refuses to delete any file whose canonical path is not inside the canonical game directory. This is cheap, static, and protects against future staging sources reintroducing the aliasing bug. Alternative rejected: matching the specific staging file name (too brittle if the staging location ever changes).

**Poll footer activity, don't funnel events.** The three footer buttons get field references and `active` is set from `overlays.anyOpen` in the screen's render pass (next to the existing `band.refreshWidgets()` / `grid.updateCardPositions()` polling, which already exists because overlays lack a close funnel). Vanilla `Button` renders inactive state dimmed, refuses clicks, and drops out of keyboard focus traversal — one flag covers the pointer and keyboard scenarios. Alternative rejected: hooking every overlay open/close transition (six+ code paths, pruneClosed among them, easy to miss one).

## Risks / Trade-offs

- [A file pick during an in-flight MC-name fetch overwrites the shared staging bytes] → benign: whichever source finishes/stages last owns the staging file, and the preview reloads through `stage()`; same last-writer-wins class of behavior as today.
- [Canonicalization cost per close] → negligible; `File.canonicalPath` on one path, only on overlay close.
- [Detekt ledger] → the render pass is already busy; the toggle is a two-line loop over a fixed array, no new long methods.
- [Stonecutter version trees] → both files are version-shared at the touched lines (the SDL dialog block in `SkinLibraryScreen` is version-gated but untouched); generated trees pick the change up automatically.

## Migration Plan

No persisted state, no protocol change — a plain rebuild. Rollback is reverting the commit.
