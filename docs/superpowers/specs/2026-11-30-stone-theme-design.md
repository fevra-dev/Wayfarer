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
  | Surface | `#0F0C08`, near-black warm brown | chosen to clear contrast: 4.63:1 (see below). The wiki's darkest brown, `@ebony-brown #1b1612`, gives 4.27 and fails |
  | Letters (all eight) | `#FFFF00`, OSRS chat yellow | the game's text colour `[documented: OSRS UI convention]` |
  | Outline (1px, follows shape) | `#736559`, the wiki's `@taupe-brown` | OSRS Wiki dark-mode palette `[documented]`. It agrees with the in-game chat-button bevel sampled from a screenshot, `#776754` `[measured]` |
  | Ticks | `#B79D7E`, the wiki's `@kharid-sand` | OSRS Wiki dark-mode palette `[documented]`. It is drawn at the existing tick alpha |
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

## Sources

- OSRS Wiki, `RuneScape:Theme` (revision 19 April 2026, read 2026-11-30, CC BY-NC-SA 3.0; hex values only are used as reference). Dark mode: `@ebony-brown #1b1612`, `@mocha-brown #28221d`, `@cacao-brown #312a25`, `@sable-brown #3e362f`, `@taupe-brown #736559`, `@kharid-sand #b79d7e`. Light mode, for **Parchment** later: `--body-main #e2dbc8`, `--body-light #d8ccb4`, `--body-mid #d0bd97`, `--body-dark #b8a282`, `--body-border #94866d`, `--button-dark #18140c`, `--button-border #3c352a`, `--osrsw-brown #605443`, `--link-color #936039`.
- `RuneScape:Colour_codes` is a generic web colour list with no in-game UI colours, so nothing from it is used.

## Tests

- Classic's palette equals the pre-theme constants (regression pin).
- Every theme's letters clear 4.5:1 at 54% opacity over `#E8E4DC`, computed in the test with WCAG
  relative luminance, so a future theme cannot ship unreadable.

## Left to the builder

- The exact tick colour.
- Whether the outline is drawn inset by half a pixel so it isn't clipped at the strip's edge.
