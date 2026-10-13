# Design: guards-to-replacements

## Context

Stonecutter 0.9.7 offers two rewrite mechanisms. Confirmed from its sources (decompiled `ReplacementContainer`/`RegexReplacementExecutor` + template lexer):

- `string { replace(from, to) }` with a version predicate: on `>=threshold` it rewrites `from → to`; on `<threshold` the reverse (`to → from`). Exactly one token per direction — no word boundaries.
- `regex { replace(directPattern, directReplacement, reversePattern, reverseReplacement) }`: the predicate picks which pair applies (true → direct on new versions, false → reverse on old). Replacement strings support `$N` capture groups (template `InsertionPlace` + JFlex `$<digit>` lexer). Convention already used in this repo: direct = `"(?!)x"` never-match no-op, VCS written in newest form.

Replacements apply to every generated source file, Kotlin and Java alike (existing Fabric-API FQN rules already rewrite mixins).

## Goals / Non-Goals

- Goals: move all pure-rename divergences from `//?` guards to `stonecutter.gradle.kts`; zero behavioral change.
- Non-Goals: touching the structural divergences (SDL file dialogs, `attackTime`); changing replacement direction conventions; making the build "smarter" — same four targets, same output.

## Decisions

### D1: VCS stays written in the newest-version flavor
Every rule follows `replace(<old form>, <new form>)` inside a `>=threshold` block: no-op on new targets, new→old on older ones. Same shape as the existing rules (DEV.md contract).

### D2: regex whenever the old token is a substring of the new one
`client.gui.setScreen(` contains `.setScreen(` — a string rule would rewrite the new form back into `gui.gui.setScreen(` on 26.2+. For those, regex rules with never-match direct side: `\.gui\.setScreen\(` → `.setScreen(`, `\.gui\.screen\(\)` → `.screen`. Same trap analysis done for every string rule: `fun render(` / `.render(` / `fun extractRenderState(` families have no substring overlap; `InputConstants.Type.KEYSYM`/`KEYBOARD` and the two FQNs are unique tokens.

### D3: `.text(` rule subsumes the narrow `Component` rule
The existing `.drawString(client.font, Component` ↔ `.text(client.font, Component` rule is dropped, replaced by regex `\.text\(` → `.drawString(`. Verified safe: every live `.text(` call in the VCS is a GuiGraphics draw (receivers `client.font`/`font`); `centeredText` is unaffected (capital T, own rule); `Component.nullToEmpty(...)` arguments pass through untouched and 1.21.x `drawString(Font, Component, …)` accepts them (already proven by the generated 1.21.11 tree). One regex covers all receivers instead of per-receiver string rules.

### D4: messaging regex tolerates one nesting level
`sendSystemMessage`/`sendOverlayMessage` calls keep their current shapes (the mixin call spans two lines with a nested `translatable(...)`). Pattern `((?:[^()]|\([^()]*\))*)` captures balanced-one-level args; replacement re-injects `$1` before `, false)` / `, true)` — byte-identical to today's else branches.

### D5: guards stay where code shape differs
Kept as `//?` guards: SDL imports + `pickSkinFile` + async `openSkinFileDialog` (26.3) and `s.attackTime` (`<26.3`). A replacement that deletes a line or swaps whole function signatures would be more obscure than the guard it removes.

### D6: validation oracle = jar identity
Before any edit, the four jars and the four generated trees are snapshotted. After conversion, jars must match the snapshot; any mismatch is investigated (extract + per-entry diff) before acceptance. Generated-tree diffs are the fast origin-finder (expected: only guard-comment remnants disappear). Whitespace-only source deltas do not affect jars — jar identity is the contract, tree diffs are diagnostics.

## Risks / Trade-offs

- [Future `.render(`/`.text(` calls on 26.x APIs get silently rewritten] → accepted; this is the existing "pure symbol renames" contract, now documented more broadly in DEV.md. Code review still checks touched guards/replacements.
- [Replacements also rewrite comments/strings] → verified none of the new search tokens appear in live comments; the only in-comment hit (`.text(` mention in a `SkinLibraryCard` comment) is cosmetic and version-agnostic.
- [Build non-determinism could mask or fake a diff] → jar comparison falls back to per-entry content diff (extract + CRC) before concluding; zip metadata deltas are called out as non-semantic.

## Migration Plan

1. Snapshot baseline (jars sha256 + generated trees tar).
2. Rewrite `stonecutter.gradle.kts`; strip converted guards from the 15 source files keeping the newest form.
3. Rebuild all four targets; diff trees (diagnostic) and jars (acceptance).
4. `detektAll` green; update DEV.md + code-review skill.

Rollback: revert the commits; no data, format, or wire change involved.
