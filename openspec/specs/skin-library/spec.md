# Skin Library

## Purpose

The full-screen management screen that replaced the carousel: a vertical category tab strip beside a responsive card grid, dressed with the vanilla recipe-book art. Cards reorder across categories, rotate, open a detail overlay (rename, display name, model switch, delete, replay) and end with an add card opening the add-skin overlay.

## Requirements

### Requirement: The library screen shows a vertical category tab strip with an All skins tab

The library screen SHALL display a vertical tab strip on the left side of the window. The strip SHALL show an "All skins" tab as the first tab — a tab like the others: it scrolls with the strip and is never pinned to the screen — listing every skin in the skins folder with no configuration band, followed by one tab per category in category order. The strip SHALL always lay out at least five slots: "All skins" and "Uncategorized" in the first two positions and at least three category slots. Category slots without a real category SHALL render as ghost placeholders — visually recessed tabs that are not clickable, not selectable, not hover-highlighted, without tooltip, and never drop targets for card drags. The add-category entry SHALL sit directly after the last category slot — the sixth position when the three minimum category slots are shown — moving down as real categories fill the slots. Clicking a tab SHALL select it; right-clicking a tab SHALL also select it; hovering a tab SHALL show its name as a tooltip. The selected tab SHALL be visually distinct from the others and SHALL be clipped to the strip zone when scrolled out of it. The screen's chrome (tabs, page, cards, band) SHALL be dressed with the vanilla recipe-book sprites, with darkening baked into dedicated textures rather than applied at runtime over transparent regions.

#### Scenario: All skins is always first

- **WHEN** the library opens with any number of categories
- **THEN** the "All skins" tab appears before all category tabs in reading order and cannot be reordered or removed

#### Scenario: Selection by right click

- **WHEN** the user right-clicks a category tab
- **THEN** that category is selected, exactly as with a left click

#### Scenario: Tab strip overflows

- **WHEN** there are more categories than fit vertically in the strip
- **THEN** the strip scrolls (wheel over the strip) so every tab, All skins included, remains reachable; a selected tab scrolled out of the strip zone is clipped at the zone border

#### Scenario: Minimum five slots with no category

- **WHEN** the library opens with zero categories
- **THEN** the strip shows All skins, Uncategorized, three ghost category placeholder slots, and the add-category entry in the sixth position

#### Scenario: Placeholders shrink as categories grow

- **WHEN** one or two categories exist
- **THEN** the real category tabs occupy the first category slots and ghost placeholders fill the remaining slots up to three, with the add-category entry right after the last slot

#### Scenario: Placeholders are inert

- **WHEN** the user clicks, hovers, or drags a card over a ghost placeholder slot
- **THEN** nothing is selected or highlighted, no tooltip shows, and the drop is not accepted

### Requirement: Category tabs can be reordered by dragging with edge auto-scroll

Dragging a category tab beyond a small movement threshold SHALL enter a reorder drag: the dragged tab follows the cursor and an insertion gap opens between the other tabs. While the cursor is held near the top or bottom of the strip during a drag, the strip SHALL auto-scroll continuously, faster the closer to the edge, so tabs beyond the visible range can be crossed. Releasing the tab SHALL insert it at the gap position and persist the new category order. Releasing a tab that was pressed but never moved past the threshold SHALL select it instead of reordering.

#### Scenario: Drag reorders tabs

- **WHEN** the user drags a category tab downward past other tabs and releases
- **THEN** the category moves below those tabs, the other tabs shift accordingly, and the order persists across a restart

#### Scenario: Auto-scroll during drag

- **WHEN** the user holds a dragged tab near the bottom edge of an overflowing strip
- **THEN** the strip scrolls down continuously while the drag continues, and the insertion point updates as tabs scroll past

#### Scenario: Click without movement selects

- **WHEN** the user presses a tab and releases it without moving the cursor beyond the threshold
- **THEN** the tab is selected and the category order is unchanged

### Requirement: The category content area is a responsive vertically scrolling grid

The selected tab's skins SHALL be laid out as a grid inside the panel to the right of the tab strip, in reading order left-to-right then top-to-bottom. The number of columns SHALL adapt to the available width within bounded limits, and the grid SHALL be centered horizontally in the panel. The grid SHALL scroll vertically (mouse wheel), revealing and hiding full rows. Cards whose bounds lie fully outside the visible area SHALL NOT be rendered and SHALL NOT be interactive.

#### Scenario: Reading order

- **WHEN** a category holds N skins and the grid shows several rows
- **THEN** the skins follow the category's list order across each row from left to right, then row by row downward

#### Scenario: Wide and narrow windows

- **WHEN** the library opens on different window sizes or GUI scales
- **THEN** the column count adjusts within the bounded limits, the grid stays centered, and every card remains fully visible and usable

#### Scenario: Off-screen cards are not rendered

- **WHEN** the user scrolls the grid so cards move fully outside the visible panel
- **THEN** those cards are not rendered and do not respond to the mouse, and the client does not crash

### Requirement: Cards can be moved between categories by dropping on tabs

While a card is being dragged, category tabs SHALL act as drop targets and highlight under the cursor. Dropping a card on a category tab SHALL copy the card into that category (appended at the end of its list) while the source keeps its own reference; a category SHALL NOT hold two references to the same skin. Dropping on a view tab (All skins or Uncategorized) SHALL do nothing.

#### Scenario: Move a skin between categories

- **WHEN** the user drags a card from category A onto the tab of category B and releases
- **THEN** B gains a card for that skin and A keeps its own card

#### Scenario: Assign from All skins

- **WHEN** the user drags a card in the All skins view onto a category tab
- **THEN** the skin joins that category with a card and remains visible in All skins

#### Scenario: Dropping on a view tab does nothing

- **WHEN** a card is dropped on the All skins or Uncategorized tab
- **THEN** no reference changes

#### Scenario: A category never duplicates a reference

- **WHEN** a card for a skin already referenced by the target category is copied there
- **THEN** the target still holds exactly one card for that skin

### Requirement: Cards show their position and wheel membership

Each card SHALL display its position in the current list (1-based). Cards whose position falls within the selected category's wheel allocation (the first allocation × 10 entries) SHALL carry a marker in the category color; cards beyond the allocation SHALL be visually distinct from allocated ones. The markers SHALL update when the allocation or the order changes.

#### Scenario: Allocated cards are marked

- **WHEN** a category with allocation 1 and 25 skins is displayed
- **THEN** cards 1 through 10 show the allocation marker in the category color and cards 11 through 25 do not

#### Scenario: Order change updates markers

- **WHEN** a card is dragged from position 12 to position 5 in the same category
- **THEN** position numbers and allocation markers update to the new order

### Requirement: A collapsible config band inside the card zone configures the selected category

When a category tab is selected, a collapsible band SHALL appear at the top of the card viewport, closed by default, aligned on the same inner margins as the cards. It SHALL scroll away with the content like a card row and its expansion SHALL push the grid down inside the viewport; the screen layout SHALL stay constant between the All skins view and category views. Expanding it SHALL show: the 16 Minecraft dye colors as dye item icons laid out in an 8×2 grid, a stepper to change the wheel allocation (including 0), a field to rename the category, and a delete action. The category's tab SHALL display its dye's item icon instead of a flat color square. The selected dye SHALL be highlighted. Hovering a dye icon SHALL show the vanilla dye item name as tooltip. A category whose stored color matches no dye SHALL show no selection highlight. Deleting SHALL require an explicit confirmation prompt. At most one band SHALL be open at a time, and the All skins view SHALL show no band. Changes SHALL apply immediately to the cards and markers.

#### Scenario: Open and configure

- **WHEN** the user expands a category's band and picks another dye icon
- **THEN** the category color changes immediately in the band, the tab, and the cards' allocation markers

#### Scenario: Dye tooltip

- **WHEN** the user hovers a dye icon in the expanded band
- **THEN** the tooltip shows the dye's vanilla item name

#### Scenario: Legacy color without dye match

- **WHEN** a category whose stored color predates the dye palette is displayed with its band expanded
- **THEN** no dye icon is highlighted, the category keeps rendering with its stored color, and picking any dye icon updates it immediately

#### Scenario: Allocation stepper includes zero

- **WHEN** the user steps a category's allocation down to 0
- **THEN** no card in that category shows an allocation marker

#### Scenario: Deletion requires confirmation

- **WHEN** the user triggers the delete action
- **THEN** a confirmation prompt appears, and the category is only deleted after confirming; its skins become uncategorized

#### Scenario: All skins has no config

- **WHEN** the All skins tab is selected
- **THEN** no config band is displayed above the grid

### Requirement: Skin add, remove and delete flows are available on the screen

Skins SHALL be addable through the add-skin overlay while a category is selected or the All skins view is shown; no other import affordance SHALL be shown on the library screen. Adding SHALL deduplicate by texture value and land the new skin in the selected category (additively, copying semantics) or unassigned from All skins. Every deletion SHALL go through the shared confirmation popup: from the detail overlay's single delete control, or from the category delete control, all rendering the same popup component. From a category, the popup SHALL offer removing this card or deleting the skin everywhere, with the other-category count shown when the skin has other categories; from All skins, deleting everywhere with the occurrence count; from Uncategorized, deleting outright as it is referenced nowhere. Removing a card that is the skin's last category reference SHALL keep the skin in the library, unassigned from every category. Confirming the popup SHALL execute the deletion without committing any pending detail-panel edits, and canceling SHALL return to the prior state unchanged. Renaming SHALL edit display names only — the global skin name, plus a per-category name when opened from a category — never files. The detail overlay SHALL expose a single delete control; no instant remove-card button, no two-click arming, and no per-card delete affordance outside the detail overlay SHALL remain.

#### Scenario: Import lands in All skins

- **WHEN** the user adds a new skin through the add-skin overlay from the All skins view
- **THEN** the skin is created in the registry (reusing the texture when its value already exists), appears in All skins and Uncategorized, and is not referenced by any category

#### Scenario: Import from a category lands in that category

- **WHEN** the user adds a new skin through the add-skin overlay while a category is selected
- **THEN** the skin is appended to the selected category's list with a card, and appears in All skins as a member of that category

#### Scenario: Import deduplicates by texture value

- **WHEN** the user adds a skin whose texture value already exists in the library
- **THEN** the created skin references the existing texture file and no file is copied

#### Scenario: Delete always confirms through the shared popup

- **WHEN** the user triggers a deletion from the detail overlay's delete control or from a category's delete control
- **THEN** the same popup component opens with the context-dependent message and choices, and the deletion only happens on confirm

#### Scenario: Delete through the detail overlay

- **WHEN** the user confirms the deletion of a skin through the detail overlay's popup
- **THEN** the skin is removed everywhere at the chosen level, its texture file is deleted when no other skin references it, and every store entry follows

#### Scenario: Delete from a category offers both levels

- **WHEN** the user deletes a card from any category view
- **THEN** the popup offers removing this card and deleting everywhere, stating the other categories when the skin has any

#### Scenario: Delete at the last location keeps the skin in the library

- **WHEN** the user removes a card from the category view where the skin has no other categories
- **THEN** the popup still offers both removal and full delete, removal leaves the skin uncategorized (still in All skins), and only the full delete removes the skin itself

#### Scenario: Delete from All skins warns about occurrences

- **WHEN** the user deletes a skin from All skins that is referenced by categories
- **THEN** the popup states it will remove the occurrences in those categories

#### Scenario: Delete from Uncategorized is final

- **WHEN** the user deletes a skin from Uncategorized
- **THEN** the popup states the skin is referenced nowhere and deletes it everywhere on confirm

#### Scenario: Confirm discards pending panel edits

- **WHEN** the user has unsaved name edits or a pending model switch in the detail overlay and confirms the delete popup
- **THEN** the deletion executes, the panel closes without committing those edits, and no rename or switch lands

#### Scenario: Cancel keeps the panel state

- **WHEN** the user cancels the delete popup opened from the detail overlay
- **THEN** the popup closes and the panel remains open with its pending edits intact

#### Scenario: Category deletion uses the same component

- **WHEN** the user deletes a category through its config band
- **THEN** the confirmation is rendered by the same popup component as skin deletions, with its own message and buttons

#### Scenario: Renaming never touches files

- **WHEN** the user renames a skin from the detail panel
- **THEN** the display name (global or per-category) is stored in the registry and the texture file name is unchanged

#### Scenario: No ghost confirm controls

- **WHEN** no confirmation is showing
- **THEN** no confirm or cancel button from a confirmation is visible or clickable anywhere on the screen

#### Scenario: Deleting an empty category

- **WHEN** the user clicks the delete control of an empty category's expanded config band
- **THEN** the delete confirmation opens instead of the add-skin overlay, and clicks in the rest of the empty card zone still open the add-skin overlay

### Requirement: Display names are view-resolved and independently stored

The library SHALL store the global skin display name and per-category card names as two independent values, and SHALL resolve the name a skin displays per view: inside a category's view, the card's category name takes priority when set, followed by the global display name, followed by the file base name; in the derived views (All skins, Uncategorized) and the wheel, the global display name applies, followed by the file base name. Editing one of the two names SHALL leave the other stored value untouched, and opening and closing the detail overlay without edits SHALL change no stored name.

#### Scenario: Category name takes priority in its category view

- **WHEN** a skin has both a global display name and a category name in some category, and that category's view is open
- **THEN** the skin's card shows the category name, while the All skins and Uncategorized views still show the global display name

#### Scenario: Global name applies when no category name is set

- **WHEN** a skin's card in a category carries no category name
- **THEN** the card shows the skin's global display name (or file base name when unset), like the derived views do

#### Scenario: Editing one name leaves the other intact

- **WHEN** the user renames only the category name from the detail overlay in a category view
- **THEN** the category name is stored for that card and the skin's global display name is unchanged (and vice versa)

#### Scenario: Closing the detail overlay without edits commits nothing

- **WHEN** the user opens the detail overlay on a skin whose card already carries a category name, inside that category's view, and closes it without editing any field
- **THEN** neither the global display name nor the category name changes anywhere in the library

### Requirement: The library adapts to GUI scale

The library screen SHALL remain fully usable at any GUI scale: the tab strip, grid, config band, and header/footer controls SHALL fit the logical window without overlapping or overflowing, with sensible minimum sizes for constrained layouts and unchanged preferred layout when space is sufficient.

#### Scenario: Small logical window

- **WHEN** the library opens at a small logical resolution (large GUI scale)
- **THEN** tabs, cards, and controls shrink or scroll within their minimum sizes and remain operable without overlap

#### Scenario: Normal GUI scales unchanged

- **WHEN** the library opens at a logical size large enough for the preferred layout
- **THEN** tabs, cells, and controls take their preferred dimensions

### Requirement: Clicking a skin card opens a detail overlay

A plain click on a skin card SHALL open a detail overlay: the card animates scaling up into a large rectangle inset from every screen edge, with the base screen still visible around it. The overlay SHALL show the skin preview in bulk on the right of a thin separator, and management controls on the left: file rename, display name, a wide/slim switch, a delete action, and a replay action that applies the skin and closes the screen. Clicking outside the panel or pressing ESC SHALL close the overlay; closing SHALL commit a pending file rename.

#### Scenario: Open from a plain click

- **WHEN** the user clicks a card body without dragging
- **THEN** the card scales up into the large detail rectangle and the base screen remains visible around it

#### Scenario: File rename propagates

- **WHEN** the user renames the skin from the detail overlay and confirms
- **THEN** the skin file is renamed on disk and every per-file store (type, display name, category membership) follows the new name

#### Scenario: Display name replaces the file name

- **WHEN** the user sets a display name for the skin
- **THEN** the card preview shows the display name instead of the file name; clearing it restores the file name

#### Scenario: Wide/slim switch

- **WHEN** the user activates the switch in the detail overlay
- **THEN** the square knob slides over the newly selected side (Steve for wide, Alex for slim) and the choice persists for the skin file

#### Scenario: Delete with confirmation

- **WHEN** the user presses delete once then confirms
- **THEN** the skin file is deleted, its store entries are cleaned, and the overlay closes

#### Scenario: Replay applies and leaves

- **WHEN** the user activates the replay action in the detail overlay
- **THEN** the skin is applied as the player's skin, the screen closes, and the feedback message shows the outcome

### Requirement: A trailing add card opens an add-skin overlay

Every skin list SHALL end with an add card: the idle card frame with a bare "+" glyph, no preview and no name, scrolling and shifting with the grid like a real card. Clicking it SHALL open an add-skin overlay with the same shell as the detail overlay: the bulk preview on the right of a thin separator and the management controls on the left. The left column SHALL start with the two skin sources — a native PNG file picker and a Minecraft-name download with an invalid-account feedback — then offer the file name, the display name and a wide/slim switch that overrides the auto-detected model, and end with add and cancel actions splitting the column evenly. Add SHALL stay disabled until a skin has been staged and the target file name does not collide. An empty category SHALL hide the add card, show a balanced two-line message, and open the add-skin overlay when the card zone is clicked.

#### Scenario: Add from file with confirmation

- **WHEN** the user picks a PNG through the add overlay and confirms
- **WHEN** the file name is free and the add action is enabled
- **THEN** the skin is copied into the skins folder, its display name and model type are stored, and the grid shows the new card

#### Scenario: Add stays gated

- **WHEN** no skin has been staged, the target name collides, or the name is empty
- **THEN** the add action stays disabled until the state changes

#### Scenario: Empty category invites adding

- **WHEN** a category holds no skin
- **THEN** no add card is shown, a two-line message explains dragging from All skins or clicking, and clicking the card zone opens the add-skin overlay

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

### Requirement: Card previews animate on hover and settle back smoothly

Library card previews SHALL hold a static neutral pose by default. While the mouse hovers a card, that card's preview SHALL play the limb walk animation. When the hover ends, the animated limbs SHALL return to the neutral pose through a smooth eased transition. Card previews SHALL NOT rotate on the card — rotation SHALL be available only in the detail overlay; a card being reorder-dragged SHALL not trigger hover animations on the cards beneath it.

#### Scenario: Hover animates a single card

- **WHEN** the mouse moves over a card
- **THEN** that card's preview plays the limb walk animation while other cards stay static

#### Scenario: Leaving settles smoothly

- **WHEN** the mouse leaves a previously hovered card
- **THEN** its limbs ease back to the neutral pose instead of snapping

#### Scenario: Reorder drag suppresses hover animation

- **WHEN** a card is reorder-dragged over other cards
- **THEN** the cards beneath it do not start their hover animations

### Requirement: A trailing add-category entry at the end of the tab strip creates categories

The tab strip SHALL end with an add-category entry, below the last category tab: it SHALL scroll with the strip like a tab, use the strip's background dressing, and be marked by a gray `#999999` outline with a centered "+" glyph. Hovering the entry SHALL brighten the outline. It SHALL NOT be rendered as a vanilla button. Clicking it SHALL immediately create a category, select it, and open its config band. The new category SHALL be named "New Category"; when that name is already taken by a live category, the name SHALL be incremented ("New Category 2", "New Category 3", …) until unused. Free-form renames of existing categories SHALL NOT be deduplicated. The screen footer buttons SHALL NOT overlap the entry's strip zone.

#### Scenario: Creating a category from the strip

- **WHEN** the user clicks the add-category entry at the end of the tab strip
- **THEN** a new category is created with the default name, its tab is selected, and its config band is open

#### Scenario: Entry appearance and hover

- **WHEN** the user views and hovers the add-category entry
- **THEN** it shows the strip background with a gray outline and centered "+", and the outline brightens while hovered

#### Scenario: Default name increment

- **WHEN** the user creates categories twice in a row without renaming the first
- **THEN** the first is named "New Category" and the second "New Category 2"

### Requirement: Skins are unique texture-model entries in a mod-managed registry

The library distinguishes three levels: a texture (a mod-managed file), a skin (the pair of one texture and one model, wide or slim, with a display name), and a card (a reference to a skin inside a category, optionally carrying a per-category name). The registry MUST NOT hold two skins with the same texture-model pair, and the skins folder MUST NOT hold two files with the same texture value.

#### Scenario: Importing a file whose texture already exists reuses it
- **WHEN** the user adds a skin from a file whose texture value is already present in the library
- **THEN** no new file is created and the new skin references the existing texture

#### Scenario: Creating a duplicate skin is refused
- **WHEN** the user creates a skin whose (texture, model) pair already exists in the registry
- **THEN** the creation fails without creating a texture or a card

#### Scenario: The last skin on a texture takes the file with it
- **WHEN** a skin is deleted and no other skin references its texture
- **THEN** the texture file is deleted from the skins folder

#### Scenario: A shared texture survives one of its skins
- **WHEN** a skin is deleted and another skin still references the same texture
- **THEN** the texture file remains
### Requirement: The model is pre-filled automatically at creation

The creation panel SHALL pre-select the model automatically and keep it user-editable: for an account import the model comes from the account's texture metadata, for a file import from pixel detection.

#### Scenario: Account import uses Mojang metadata
- **WHEN** the user imports a skin from an account name whose texture metadata declares a model
- **THEN** the creation panel opens with that model pre-selected

#### Scenario: File import falls back to detection
- **WHEN** the user imports a skin from a file
- **THEN** the creation panel opens with the pixel-detected model pre-selected

#### Scenario: The pre-filled model stays editable
- **WHEN** the user changes the pre-selected model before confirming
- **THEN** the skin is created with the chosen model
### Requirement: Texture files are mod-managed and external files are reconciled

Texture files SHALL be named after a hash of their content; identity comparisons SHALL always use the full hash, never the short file-name hash. On a short-hash collision between different values the name SHALL be lengthened until unique. The only non-hash-named PNGs allowed at the skins folder root are external files awaiting reconciliation; once processed they are preserved under `User Files` and the root holds only mod-managed hash-named textures. A texture file removed externally SHALL remove its skins and their cards everywhere.

#### Scenario: Short-hash collision lengthens the name
- **WHEN** two different texture values hash to the same short file name
- **THEN** the second file is stored under a longer hash-derived name, uniquely

#### Scenario: A dropped file ends up hash-named
- **WHEN** a PNG dropped into the skins folder has been processed by the reconciliation
- **THEN** the root holds no copy of it under its original name: the texture lives under a hash-derived name and the original under `User Files`

#### Scenario: An external deletion prunes the library
- **WHEN** a texture file is deleted outside the mod while skins reference it
- **THEN** those skins and every card referencing them disappear from all views
### Requirement: Uncategorized gathers skins with no category

A built-in Uncategorized view SHALL show exactly the skins referenced by zero categories; All skins SHALL still show every skin.

#### Scenario: An unassigned skin appears in Uncategorized
- **WHEN** a skin is referenced by no category
- **THEN** it has a card in Uncategorized and in All skins only

#### Scenario: Assigning to a category leaves Uncategorized
- **WHEN** a card is created for a skin in a category
- **THEN** the skin no longer appears in Uncategorized
### Requirement: Legacy libraries migrate once to the registry model

On first load with legacy data, the library SHALL turn existing files into registry entries and hash-named textures, preserve the original files untouched in a dedicated sub-folder, remap category lists to card references, and remap the persisted selected skin to the new skin identity. The migration SHALL run once and be marked as done.

#### Scenario: A legacy library migrates without losing files
- **WHEN** the library opens with legacy user-named files and category data
- **THEN** textures, registry entries, remapped categories and the preserved original files all exist, and a second load does not re-migrate

### Requirement: Files dropped into the skins folder are ingested

When the library screen opens, when the wheel screen opens, and when an external change is detected while the library screen is open, the mod SHALL reconcile the skins folder: every PNG file at its root that no registry entry references SHALL be processed. The reconciliation SHALL first run the legacy migration when it is still pending, then process the remaining files, then prune registry skins whose texture vanished. For each processed file the mod SHALL compute its canonical texture hash: when a texture with the same hash already exists in the skins folder, the file SHALL be preserved in the `User Files` sub-folder and removed from the root, creating no skin; otherwise the file SHALL be preserved in `User Files`, a hash-named texture with its bytes SHALL be created, and a default skin SHALL be registered for it with the pixel-detected model and the file base name as display name. A file that is not a PNG SHALL be left untouched. A PNG that does not decode, or whose dimensions are neither 64×64 nor 64×32, SHALL be preserved in `User Files` without creating a skin. The `User Files` sub-folder SHALL never be scanned. The SkinShuffle source folder is out of the reconciliation's scope.

#### Scenario: A drop is ingested with a detected model

- **WHEN** a slim-layout PNG named `my_skin.png` that matches no existing texture lies at the skins folder root and the library screen or the wheel opens
- **THEN** the original is preserved in `User Files`, a hash-named texture holds its bytes, and a skin is registered with the slim model and `my_skin` as display name, visible in All skins and Uncategorized

#### Scenario: A drop while the library screen is open appears live

- **WHEN** the user drops a new valid PNG into the skins folder while the library screen is open
- **THEN** the external change is detected, the file is ingested, and the new card appears without reopening the screen

#### Scenario: A duplicate texture drop creates no skin

- **WHEN** a dropped PNG's canonical hash matches a texture already present in the skins folder
- **THEN** the file is preserved in `User Files` and removed from the root, and no new skin, file, or registry entry results

#### Scenario: A non-PNG file is untouched

- **WHEN** a file whose name does not end in `.png` lies at the skins folder root
- **THEN** the reconciliation leaves it exactly where it is, in every run

#### Scenario: A corrupt PNG creates no skin

- **WHEN** a `.png`-named file at the root holds bytes that do not decode as an image
- **THEN** the file is preserved in `User Files` and no skin is created, and the next reconciliation does not retry it

#### Scenario: A wrong-dimension PNG creates no skin

- **WHEN** a dropped PNG decodes but its dimensions are neither 64×64 nor 64×32
- **THEN** the file is preserved in `User Files` and no skin is created

#### Scenario: Registry-managed files are never re-processed

- **WHEN** the reconciliation runs on a folder whose root holds only hash-named textures referenced by the registry
- **THEN** no file is moved, no skin is created, and the library is unchanged

#### Scenario: The preservation folder is never scanned

- **WHEN** the `User Files` sub-folder holds PNG files
- **THEN** the reconciliation never processes them, whatever the library state

#### Scenario: The drop deduplicates against a same-hash texture with a different model

- **WHEN** a dropped PNG's canonical hash matches an existing texture even though the library only holds that texture under another model
- **THEN** the drop is preserved and removed like any duplicate, and no second skin is created

### Requirement: The SkinShuffle import lands skins in the registry through the reconciliation

On first launch with a SkinShuffle skins folder present, the mod SHALL copy its PNG skins into the skins folder and mark the import as done, leaving the source folder untouched. The copied files SHALL have no privileged path: they land in the registry through the same reconciliation as manual drops, at the first library or wheel open — whatever the library's state at that moment. Each imported skin thus takes the pixel-detected model and its file base name as display name, and importing deduplicates by texture value without creating a second file.

#### Scenario: Import into a not-yet-migrated library

- **WHEN** the mod starts with legacy library data and a SkinShuffle skins folder not yet imported
- **THEN** the copied files and the legacy library land together in the registry at the first library or wheel open — the legacy migration and the drops are processed by the same reconciliation run

#### Scenario: Import into an already-migrated library

- **WHEN** the library is already in registry format when the import copies the SkinShuffle files
- **THEN** the reconciliation at the next library or wheel open ingests them as ordinary external drops: registry entries, originals in `User Files`, no user-named file left at the root

#### Scenario: Model is detected and name comes from the file

- **WHEN** an imported SkinShuffle PNG is a slim-layout skin named `my_skin.png`
- **THEN** the skin is registered with the slim model and `my_skin` as display name

#### Scenario: Duplicate texture is not re-imported

- **WHEN** an imported SkinShuffle PNG's texture value already exists in the library
- **THEN** the file is preserved in `User Files` and removed from the root, and no new skin results from it

#### Scenario: The source folder stays untouched

- **WHEN** the import completes
- **THEN** every file in the SkinShuffle skins folder is still present and unmodified

#### Scenario: The import runs once

- **WHEN** a later launch happens after a completed import, with the SkinShuffle folder still present
- **THEN** no import runs again and the library is unchanged
### Requirement: Unit tests cover the library core

The library core (registry, hashing and naming, texture lifecycle, migration, delete decision) SHALL run under plain JVM unit tests against throwaway folders, without requiring the game.

#### Scenario: The core test suite runs without the game
- **WHEN** the unit test task is executed
- **THEN** the core behaviors (dedup, lifecycle, naming, migration, delete decision) are exercised and pass

### Requirement: Card drags reorder the current view

Pressing anywhere on a card and moving SHALL start the card's reorder drag: the card follows the cursor, an insertion gap shows where it will land, and on release the current view's order updates and persists — the category's card list in a category view, the registry order in the All skins and Uncategorized views. There SHALL be no dedicated grab handle or rotation zone on the card. A press released without real movement SHALL open the detail overlay instead. During any drag, the hover walk animation SHALL not apply to the dragged card nor to the cards beneath it.

#### Scenario: Press and move reorders

- **WHEN** the user presses a card and moves beyond a small threshold in a category view
- **THEN** the card follows the cursor as a reorder drag, an insertion gap shows, and releasing between two cards moves the card there and persists the order

#### Scenario: Press and release opens the detail

- **WHEN** the user presses a card and releases without real movement
- **THEN** the detail overlay opens for that card

#### Scenario: No rotation on the card

- **WHEN** the user drags on a card's preview area
- **THEN** the card reorders instead of rotating, and only the detail overlay's preview rotates

#### Scenario: Dragging in a derived view reorders the registry order

- **WHEN** the user presses a card in the All skins or Uncategorized view and moves beyond a small threshold
- **THEN** the card follows the cursor as a reorder drag, an insertion gap shows, and releasing between two cards updates the registry order so the card lands at that displayed position, persisted across restarts

### Requirement: Derived views follow and reorder the registry order

The All skins view SHALL display skins in registry order and the Uncategorized view SHALL display the same order filtered to the skins referenced by zero categories. Reordering in either view SHALL update the registry order itself and persist it; it SHALL NOT change any category's membership. Because a derived view shows only a subset of the registry, a reorder SHALL be applied relative to the displayed cards: a card released between two displayed cards SHALL land immediately before the displayed card at the insertion position, and a card released past the last displayed card SHALL land immediately after the last displayed card of that view — the relative order of the skins not displayed SHALL only change as a side effect of the dragged card's move.

#### Scenario: Reordering in All skins persists

- **WHEN** the user drags a card between two cards in the All skins view
- **THEN** the registry order places the dragged skin at that displayed position and the order survives a restart

#### Scenario: Uncategorized reorder is relative to the filtered view

- **WHEN** the registry holds four skins of which two are uncategorized, and the user drags the second uncategorized card to the first displayed position in Uncategorized
- **THEN** the dragged skin comes immediately before the other uncategorized skin in the registry order, regardless of how many categorized skins separate them in the full list

#### Scenario: Drop past the last displayed card is relative

- **WHEN** the user releases a dragged card beyond the last card of a derived view
- **THEN** the dragged skin lands immediately after the last skin displayed in that view, and skins displayed after it before the drag remain after it

#### Scenario: Derived-view reorder does not touch category membership

- **WHEN** a card is reordered in the All skins or Uncategorized view
- **THEN** no category gains or loses a card reference and the category views keep their own order

### Requirement: The skin wheel always renders at least five slots

Each rendered skin wheel SHALL always present at least five sectors, regardless of how many skins it holds. Sectors beyond the wheel's real skins SHALL be rendered as empty filler: visually dimmed, without a skin preview, not hover-highlighted, not selectable, and excluded from the selection hit-test and tooltips. A wheel SHALL never render with fewer than five sectors. A category with a wheel allocation but no skins SHALL contribute no wheel at all. Scrolling between wheels and selecting a real slot by mouse angle at rest SHALL work unchanged.

#### Scenario: A sparse wheel keeps five slots

- **WHEN** a wheel holds fewer than five skins
- **THEN** it renders exactly five sectors: the real skins' sectors plus dimmed, inert filler sectors

#### Scenario: Filler slots are inert

- **WHEN** the user rests the mouse over a filler sector of a wheel at rest
- **THEN** nothing is selected or highlighted and no tooltip shows; clicking does nothing

#### Scenario: Full wheels are unchanged

- **WHEN** a wheel holds five or more skins
- **THEN** it renders one sector per skin exactly as before (up to the allocation's ten per wheel)

#### Scenario: Empty wheels stay hidden

- **WHEN** a category has a wheel allocation but no skins
- **THEN** that category contributes no wheel to the screen
