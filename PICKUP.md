# PICKUP — Wayfarer Compass

## START HERE

**State (2026-11-30, later):** branch `themes-stone` off `main` (`c09f0e7`, which merged PR #13). Four
commits: spec and plan, `CompassTheme`, the Theme setting, and the outline fix. **Not pushed.** 34 tests
pass. Untracked `bin/` and `.serena/` predate this work; `.superpowers/` is in `.git/info/exclude`.

**In progress: the Stone theme. Built, unit-tested and reviewed. Not yet checked in-game.**
- Plan: `docs/superpowers/plans/2026-11-30-stone-theme.md`. Spec:
  `docs/superpowers/specs/2026-11-30-stone-theme-design.md`.
- A fresh reviewer found one Important issue, now fixed (`3d68b50`): the stroked outline spilled past
  the strip. The outline is now a ring cut from the fill (`StripShape.outline`).
- **Correction:** Background opacity defaults to **42%**, not 54%. 54% is the level the setting's
  description recommends. The contrast test checks 54%. At 42%, both themes are about 3.2:1 over
  light stone (not a regression).
- Deferred minors (fix in a later tidy-up):
  - The contrast test blends at 0.54, but the overlay draws at 137/255.
  - The `CompassTheme` Javadoc overstates "the lightest brown".
  - Stale comments: `WayfarerOverlay` (~line 388, "SNOW_WHITE labels, Default 54%") and the
    `Palette` class doc ("one accent: AMBER").

**Next:** the operator's in-game check (`./gradlew run`):
1. Classic is unchanged, with no outline.
2. Stone in Pill, Square and Pointed: the outline is unbroken, with no halo at 50% and 200% UI size.
3. Stone's yellow letters are readable over fog, sand and pale stone, and in a dark cave.
4. Marker colours are unchanged when switching theme.
5. The yellow and orange match the game's chat yellow and title orange.

Then: push (the operator runs it; the hook blocks the agent), open a PR, merge, and start **Parchment**
(brainstorm its opacity floor; the wiki light palette is in the Stone spec's Sources).

**Follow-up (harness, not this repo):** `~/Apps/WORKFLOW/scripts/contrast-sweep.py` accepted
`--from 40 --to 80` (meaning 4000-8000%) without refusing. It printed **negative** contrast ratios
and exited 1 ("none clear") instead of 2 ("could not check") `[measured 2026-11-30]`. It should
refuse alpha outside 0..1 with exit 2.

**Login (dev client):** use the Jagex Accounts panel (the white **X**, third icon from the top of
the sidebar) → "Add Jagex Account" → pick a character → Play Now. Don't use
`credentials.properties`. The Jagex Launcher can't run on this Intel Mac (the installer is arm64
only), so use the panel. It worked on 2026-11-30.

## Theme notes (measured 2026-11-30, so they aren't re-derived)

- The 54% default opacity was measured against unrecorded scenery. Working backwards, the worst
  case is light stone at about `#E8E4DC`: Classic's white gives 4.57:1 there. Use that sample for
  every theme.
- With OSRS yellow `#FFFF00` at 54%: the strip must be about as dark as `#0F0C08` (`#14120F`
  already fails at 4.42). The game's real button stone, `#2B2825`, gives 3.74, so it can't be the
  strip colour. OSRS orange `#FF981F` reaches about 1.6:1 as text, so it is used only for the caret line.
- Colours sampled from the in-game chat buttons (from a scaled screenshot, so approximate): face
  `#565151`, bevel `#776754`, dark edge `#2B2825`.
- Each theme decides its surface, letters, ticks, outline and caret. Player-set marker colours
  always win.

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
