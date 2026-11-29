## ADDED Requirements

### Requirement: Staged add sources are mod-owned copies

The add-skin overlay SHALL stage skins only through a mod-owned staging file inside the game directory. Picking a PNG through the native file picker SHALL copy the picked file's bytes into the mod's staging file before the skin is shown as staged; the picked file itself SHALL NOT be modified, moved, or deleted by the overlay. Any overlay close that is not a successful Add — the cancel control, the Escape key, or a click outside the panel — SHALL discard only the mod-owned staging file and SHALL NOT delete any file outside the game directory. A successful Add SHALL write the skin into the skins folder through the registry and SHALL leave the source file (the user's original) untouched.

#### Scenario: Canceling a from-file pick keeps the original

- **WHEN** the user picks a PNG from their computer in the add overlay and closes it with cancel, Escape, or a click outside the panel
- **THEN** no skin is created and the picked file still exists, unmodified, at its original location

#### Scenario: Done during a staged pick discards the staging copy only

- **WHEN** a skin is staged from a file and the user clicks outside the overlay panel (for example the footer Done button)
- **THEN** the overlay closes, no skin is created, and the only file removed is the mod-owned staging copy inside the game directory

#### Scenario: A file picked from the skins folder survives cancel

- **WHEN** the user stages a PNG that already lives in the skins folder and cancels the add overlay
- **THEN** the library texture file is still present, the existing skin is unaffected, and only the mod-owned staging copy is discarded

#### Scenario: Confirming an add never consumes the source

- **WHEN** the user stages a skin from a file and confirms the add
- **THEN** the skin lands in the skins folder as a registry-managed texture, the staging copy is dropped, and the picked original remains where it was

#### Scenario: The MC-name source keeps its staging behavior

- **WHEN** the user stages a skin from a Minecraft username and closes the overlay without confirming
- **THEN** the downloaded staging copy inside the game directory is discarded as before

### Requirement: Footer buttons are inactive while an overlay is open

While a detail or add-skin overlay panel is open, the three library footer buttons (open folder, config, done) SHALL be inactive: they SHALL not respond to clicks or keyboard focus and SHALL render dimmed. When the last overlay closes, the buttons SHALL return to their normal active rendering and behavior.

#### Scenario: Done is inert behind the add overlay

- **WHEN** the user clicks the Done footer button while the add-skin overlay is open
- **THEN** the footer button performs no action; the only effect is the overlay's own click-away close, and the screen stays open

#### Scenario: Buttons recover when the overlay closes

- **WHEN** the last overlay panel closes (add, detail, or the confirmation popup path over a panel)
- **THEN** the three footer buttons render normally again and Done closes the screen as usual

#### Scenario: Footer buttons are unreachable by keyboard while an overlay is open

- **WHEN** the user cycles keyboard focus while an overlay panel is open
- **THEN** no inactive footer button receives focus; focus navigation stays on the overlay's own controls
