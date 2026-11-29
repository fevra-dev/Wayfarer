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
- **Blocked on login.** The dev client got `401 Unauthorized` because the saved Jagex session had
  expired. `~/.runelite/credentials.properties` **was deleted** and has to be written again: run
  `/Applications/RuneLite.app/Contents/MacOS/RuneLite --configure`, put `--insecure-write-credentials`
  in Client arguments and save, then press Play in the Jagex Launcher with RuneLite selected. This
  follows the RuneLite wiki from memory; that page could not be fetched this session. On
  2026-11-28 the Jagex Launcher would not log in.

**Next:** write the credentials file, run `./gradlew run`, and have the operator check:
1. The smallest resizable window, centred, with all four presets at 50%, 100% and 200%. They should be
   four distinct lengths, none touching the minimap or orbs, and only Godsword should stop growing past 100%.
2. A full window at 100%: it should look the same as before.
3. Fixed mode: the presets are now shorter. Check that Dagger's letters still fit at 128px.
4. A strip snapped or dragged in a small window should keep its size while it moves.

Then push, open a PR, and merge once CI passes. **Model:** Opus 5.5 medium.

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
