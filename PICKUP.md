# PICKUP — Wayfarer Compass

## START HERE

**State (2026-11-28):** branch `smaller-min-lengths`, one commit ahead of `main` (`e445cfa`), not
pushed and no PR yet. Untracked `bin/` and `.serena/` predate this work and were deliberately left
alone. No worktrees.

**In progress: smaller minimum lengths. Built and unit-tested. Not yet checked in-game.**
- **What changed:** `StripLength.viewFor(view, room)` sizes every preset against
  `min(view, room / 0.55)`, which is the width at which Godsword's share exactly fills the room
  beside the minimap. The minimums dropped to Dagger 120, Scimitar 150, Longsword 190 and
  Godsword 240, so the shares set the length in that view. `WayfarerOverlay.render` now calls
  `room()` once per frame and passes it to both `viewFor` and `fit`.
- **Why the handover's first plan was not enough:** lowering the minimums alone would not have
  separated Longsword from Godsword, because Longsword's share (0.40 x 640 = 256px) was already
  setting its length. It would have stayed 256 vs 268, and three presets would have merged from 125%
  up `[measured: model script, then unit test]`. The operator chose the room cap.
- **Expected on screen** `[modelled, not seen in-game]`: in the smallest window at 100%,
  121 / 155 / 194 / 267px (was 200 / 220 / 256 / 268). Full windows are unchanged. In fixed mode
  (512px view) the lengths change from 200/220/240/320 to 128/163/204/281.
- **Tests:** 29 pass. The new `allFourStayDistinctInTheSmallestWindow` requires each preset to be
  at least 8% longer than the one before it, at view 640 / room 268 and UI size 50-200%. It failed
  before the fix ("Godsword 268.0 vs Longsword 256.0 at 1.0x"). It also fails if Longsword's old
  240 minimum is restored, so both halves of the change are needed.
- **Login: use the dev client's Jagex account panel, not a credentials file.** The RuneLite wiki
  (`runelite.wiki.git`, `Using-Jagex-Accounts.md`, read 2026-11-28 `[documented]`) says: launch in
  developer mode, click the Jagex auth button in the sidebar, choose "Add Jagex Account", log in in
  the pop-up window, pick a character, then press "Play Now". Later launches only need the last two steps.
  It calls `~/.runelite/credentials.properties` the legacy method and recommends deleting it. The
  earlier `--insecure-write-credentials` steps here came from memory and were out of date. On
  2026-11-28 the login screen just said "download launcher", and the 22:10 run never got past `LOGIN_SCREEN`.
  That message is normal until a character is picked. The panel is the white **X** icon, third from the
  top of the sidebar, tooltip "Jagex Accounts" (`JagexAuthPlugin`, a developer-only plugin in client
  1.13.8). The log shows it running at 22:18:45 `[measured]`.
  - **The Jagex Launcher cannot run on this Mac.** The Mac is Intel (`uname -m` gives `x86_64`) and the
    installer's binary is `arm64` only (`file` on `Jagex Launcher Installer.app/Contents/MacOS/*`),
    so updating macOS won't help (13.7.8, and the installer's minimum is 12) `[measured]`. Use the
    dev client's panel instead.
  - **Jagex reported downtime on 2026-11-28.** The operator found a support article titled "28 NOV
    Downtime" (support.runescape.com article 53510390987409), but it returned 403 to an automated
    fetch, so what was affected is unknown `[unread]`. If login still fails after it is resolved, try
    "Add Jagex Account" and then "Use Legacy Account" in the panel, and note what each one does.

**Next:** run `./gradlew run`, log in through the Jagex account panel, and have the operator check:
1. The smallest resizable window, centred, with all four presets at 50%, 100% and 200%. They should be
   four distinct lengths, none touching the minimap or orbs, and only Godsword should stop growing past 100%.
2. A full window at 100%: it should look the same as before.
3. Fixed mode: the presets are now shorter. Check that Dagger's letters still fit at 128px.
4. A strip snapped or dragged in a small window should keep its size while it moves.

Then push, open a PR, and merge once CI passes. **Model:** Opus 5.5 medium.

## Queued after this: compass themes

Operator request, 2026-11-28: themes for the compass, **starting with an Old School RuneScape style
theme**. Not designed yet — start with `superpowers:brainstorming` (open design space), on its own
branch off `main` once `smaller-min-lengths` has merged.

What exists today `[measured: grep]`:
- Every colour lives in `Palette.java` as `static final` constants (Braun-style warm neutrals, one
  accent: `AMBER` for the caret). About 10 `Palette.` references across `src/main/java`.
- Labels already use the RuneScape fonts (`FontManager.getRunescapeBoldFont()` / `getRunescapeFont()`
  in `WayfarerOverlay.java:356`).
- Marker colours are player-configurable defaults; a theme must decide whether it overrides them.

Open questions for the brainstorm (questions, not decisions):
1. Is a theme only a palette swap, or does it also change shape (e.g. a stone/bevelled frame like the
   OSRS interface, sprite-based ends)? Palette-only is a small refactor of `Palette` into a per-theme
   value; frame art means sprites via `SpriteManager` or bundled PNGs (keep them small — AGENTS.md).
2. Should the OSRS theme reuse the game's own interface sprites through `SpriteManager`, so it
   follows the player's resource pack? `[assumed]` that the stone-border sprites are reachable by
   `SpriteID` gameval constants — check before designing around it.
3. Does the current Braun palette become the "Wayfarer" default theme, with OSRS as the second?
4. Config: one `@ConfigItem` enum `theme`, with the existing per-marker colour overrides still
   winning over the theme? (New key, so no migration needed — but don't rename existing keys.)
5. Contrast: re-run the 4.5:1 label check (`contrast-sweep.py`) for each theme over bright and dark
   scenery, since the OSRS brown/gold may not clear it where `SNOW_WHITE` does.

## How the sizing works (so it isn't re-derived)

- `StripLength.viewFor(view, room)` is the view a preset is sized against: the game view, narrowed
  to `room / 0.55` when Godsword's share would not fit beside the minimap. The overlay passes its
  result to both calls below.
- `StripLength.width(view, uiSize)` is the drawn width before scaling. It grows the preset with UI
  size up to `MAX_GROWTH` (1.25), after which only letters, markers and icons grow.
- `StripLength.fit(view, uiSize, room)` is a factor of at most 1 that **shrinks the whole strip**,
  letters included, so it fits in `room`. Each preset fits **itself**. This was chosen on purpose:
  fitting all four to Godsword kept them distinct but froze UI size between 80% and 125% in small
  windows.
- `WayfarerOverlay.room()` measures the space left of the minimap and orbs (`MAP_CONTAINER` and
  `ORBS` widgets in both resizable layouts) **only when centred**. A strip the player snapped or
  dragged keeps its size, because fitting it made it resize as it was dragged.
- Marker and icon rows scale with their own setting: `MARKER_LANE` and `ICON_LANE` multiplied by
  the setting.

## Decisions made with the operator (don't reopen without cause)

1. Above 125%, length stops growing and only the contents keep growing. This keeps all four
   lengths distinct at large sizes.
2. In small windows, UI size always has a visible effect. In return, the longer presets may meet
   at the minimap's edge.
3. When the strip is too big, shrink the whole strip rather than only its length (the "Rams fix"),
   so it doesn't get cramped.
4. A strip the player placed is never resized because of where it sits.

## Testing reminder

Only the operator can verify in-game (AGENTS.md). Launch with `./gradlew run`, then ask for
screenshots at 50% and 200% in both the smallest and a full window.
