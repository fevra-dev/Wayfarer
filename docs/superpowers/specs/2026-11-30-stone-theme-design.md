# Stone theme — design (approved 2026-11-30)

## Intent

The operator wants compass themes that match Old School RuneScape's look. Scope for now is a
**recolour only**: no new art, no frame sprites, no title or end-cap icons. Stone ships first, and
Parchment follows as a separate pull request.

## Approaches considered

1. **Stone only, first** (chosen). It is dark like Classic, so the existing readability work (54%
   default opacity, 1px text shadow) still applies.
2. Stone and Parchment together. Parchment is a light strip with dark letters, which turns the
   contrast rules upside down and needs its own opacity floor, measured again. That is about twice
   the work, so it was deferred to the next pull request.
3. Parchment only. Same cost as option 2, and less like the game's own interface.

## Design

- **Config:** a new `@ConfigItem` `theme` (enum `CompassTheme`) with `CLASSIC` (the default) and
  `STONE`. It is a new key, so no migration is needed. No existing key changes.
- **Palette per theme:** surface, letters, ticks, outline (optional) and caret. `CLASSIC` keeps
  today's exact values (`WARM_BLACK`, `SNOW_WHITE`, `PAPER`, no outline, `AMBER`).
- **Stone values:**

  | Role | Colour | Source |
  |---|---|---|
  | Surface | `#0F0C08`, near-black warm brown | chosen to clear contrast (see below) |
  | Letters (all eight) | `#FFFF00`, OSRS chat yellow | the game's text colour `[documented: OSRS UI convention]` |
  | Outline (1px, follows shape) | `#776754`, bevel brown | sampled from the chat-button bevel in an in-game screenshot `[measured, from a scaled screenshot, so approximate]` |
  | Ticks | stone grey-brown, final value chosen in-game | the builder's call |
  | Caret | `#FF981F`, OSRS orange | the game's title colour `[documented]` |

- **Markers:** the player-set marker colours are unchanged in every theme.
- **Hierarchy:** bold for N/E/S/W, regular for the intercardinals, as now.

## Contrast evidence `[measured, 2026-11-30, contrast-sweep.py]`

The 54% default had been measured against unrecorded scenery samples. Working backwards, the worst
case is light stone at about `#E8E4DC`: Classic's white on warm black gives 4.57:1 there, which
matches the recorded 4.52.

At 54%, over `#E8E4DC`, with `#FFFF00` letters:

| Surface | Ratio |
|---|---|
| `#0A0907` (Classic) | 4.75 |
| `#14120F` | 4.42 ✗ |
| `#2B2825` (the game's button stone) | 3.74 ✗ |

So the strip has to stay near-black, and the stone character comes from the trim and the letters.
`#FF981F` reaches about 1.6:1 as text, so it is used only for the caret line.

## Tests

- Classic's palette equals the pre-theme constants (regression pin).
- Every theme's letters clear 4.5:1 at 54% opacity over `#E8E4DC`, computed in the test with WCAG
  relative luminance, so a future theme cannot ship unreadable.

## Left to the builder

- The exact tick colour.
- Whether the outline is drawn inset by half a pixel so it isn't clipped at the strip's edge.
