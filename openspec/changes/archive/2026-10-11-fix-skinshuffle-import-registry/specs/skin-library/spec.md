## ADDED Requirements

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

## REMOVED Requirements

### Requirement: Texture files are mod-managed hash-named files

**Reason**: Its "a manually dropped file is ignored" clause is abrogated — external drops are now ingested by the reconciliation.
**Migration**: Replaced by "Texture files are mod-managed and external files are reconciled" (ADDED below), which carries over hash naming, collision handling and external-deletion pruning unchanged.

## ADDED Requirements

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
