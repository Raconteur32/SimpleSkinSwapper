## Why

The add-skin overlay stages the user's original PNG **by reference** (the native file picker returns the source path) while its close path deletes the staged file as if it were a mod-owned temporary. Any close that is not a successful Add — Cancel, ESC, or a click outside the panel (the footer Done button being the most tempting target, since it sits just below the overlay's bottom edge) — therefore deletes a file anywhere on the user's disk without creating the skin. The footer buttons also stay rendered as active while an overlay is open, which invites exactly that misclick.

## What Changes

- The "from file" source copies the picked PNG's bytes into the mod-owned staging file (`gameDir/.simpleskinswapper-add-staging.png`, the same convention the "from MC name" download already uses) before staging; the user's original file is never referenced as staged state.
- `cleanupStaging()` gains a guard: it only ever deletes a file inside the game directory, so no future staging path can delete user data outside the mod's zone.
- While a detail/add overlay panel is open, the three footer buttons (open folder, config, done) are disabled and rendered dimmed; they recover when the last overlay closes.

## Capabilities

### New Capabilities

(none)

### Modified Capabilities

- `skin-library`: the add-skin overlay requirement gains staging-ownership semantics (staged state is always a mod-owned copy; closing without Add never deletes a user file) and the footer requirement gains overlay gating (footer buttons inactive while an overlay is open).

## Impact

- `gui/library/SkinAddPanel.kt` — staging path (copy on pick), cleanup guard.
- `gui/library/SkinLibraryScreen.kt` — footer button enable/disable tied to overlay state.
- No protocol, registry, or persistence changes; no version-specific (stonecutter) logic touched.
