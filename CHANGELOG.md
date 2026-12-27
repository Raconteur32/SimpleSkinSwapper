# 0.13.1

- Fixed the SkinShuffle server plugin sometimes going undetected for a whole session (typically after a slow join), which forced a reconnect to see the new skin

# 0.13.0

- Minecraft 26.4 support
- Skin files dropped into the skins folder are now ingested instead of ignored: detected when the library or wheel opens, reconciled live while the library screen is open, with originals preserved in User Files/
- SkinShuffle-imported skins are no longer stranded as invisible orphans: they land in the registry through the same reconciliation
- Fixed the add-skin overlay deleting the picked skin's original file when the panel was closed without confirming (cancel, Escape, or clicking away): the overlay stages a mod-owned copy instead
- The library footer buttons (open folder, config, done) are now disabled while an overlay is open, so a stray click can't slip past the panel

# 0.12.0

- Skins can be reordered directly on the skin wheel: press a sector, drag it outward, the wheel reflows live, click to drop it in place
- New All skins wheel option (Never / Fallback / Always), with a cap on how many all-skins wheels appear when categories have slots
- The All skins and Uncategorized views are now reorderable by drag & drop, like category views
- The delete popup always offers both actions, even on a skin's last category: remove from category, or delete everywhere
- The add-skin panel flags skins that already exist and asks for confirmation before assigning a skin to a category card
- The mod's UI chrome now ships its# 0.13.1

- Fixed the SkinShuffle server plugin sometimes going undetected for a whole session (typically after a slow join), which forced a reconnect to see the new skin

# 0.13.0

- Minecraft 26.4 support
- Skin files dropped into the skins folder are now ingested instead of ignored: detected when the library or wheel opens, reconciled live while the library screen is open, with originals preserved in User Files/
- SkinShuffle-imported skins are no longer stranded as invisible orphans: they land in the registry through the same reconciliation
- Fixed the add-skin overlay deleting the picked skin's original file when the panel was closed without confirming (cancel, Escape, or clicking away): the overlay stages a mod-owned copy instead
- The library footer buttons (open folder, config, done) are now disabled while an overlay is open, so a stray click can't slip past the panel
  own textures: a resource pack can retheme the skin library without touching any vanilla asset
- Category names no longer change when the skin's global display name is edited
- Fixed the drag insertion gap opening in the wrong grid cell
- Fixed forward card drags in the library grid and the add card staying pinned
- The skin wheel keybind defaults to G
