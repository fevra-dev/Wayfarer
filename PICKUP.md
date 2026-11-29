# PICKUP — Wayfarer Compass

## START HERE

**State (2026-11-28):** `main` at `667c354`, clean apart from untracked `bin/` and `.serena/`, which
predate this work and were deliberately left alone. No open branches or worktrees.

**Last done:** PR #11, merged. It added three settings: **UI size** (Strip section), **Marker size**
(Markers) and **Icon size** (Map icons), each 50–200% and defaulting to 100%. At 100% the layout
is unchanged, pixel for pixel. CI `build` passed, there are 28 unit tests, and the operator
checked everything in-game.

**Next task: give the length presets smaller minimum lengths** (the follow-up named in PR #11).
- **Problem:** in the smallest resizable window, Longsword and Godsword end up nearly the same
  length, about 256px vs 268px `[estimated from screenshots, not measured in code]`. Longsword's own
  width is just under the space left of the minimap, and Godsword is cut down to that space.
- **Read first:** `src/main/java/com/wayfarer/StripLength.java`. Presets are
  `(share of view, min px, max px)`: Dagger .25/200/300, Scimitar .32/220/400, Longsword .40/240/480,
  Godsword .55/320/720. In a ~640px view the minimums win, so the four bunch together.
- **Approach:** lower the minimums so the shares decide the length in small views. Add a test that
  all four stay distinct in the smallest window, using a view of 640 and a room of 268.
  `lengthsStayDistinctAtEveryUiSize` in `StripLengthTest` currently checks only a large room.
- **Model:** Opus 5.5 medium. The change is a small, judgement-heavy constant change.
- **Done when:** the operator confirms in-game, in the smallest and a full window, that all four
  lengths look distinct and nothing reaches the minimap.

## How the sizing works (so it isn't re-derived)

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
