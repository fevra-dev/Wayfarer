# PICKUP — Wayfarer Compass

## START HERE

**State (2026-11-30, late night):** `main` at `deb9d7a`. **PR #20** (`theme-review-fixes`, head
`beb31ab`, pushed) holds everything from tonight: the themes review fixes, `BugPropertiesTest`,
`InvariantsTest`, LESSONS, the settings order (merged in from `settings-order`), the full Scroll
rollers restored, and the README theme gallery. 67 tests. **Operator in-game check 2026-11-30:
"all looks good overall"** (screenshots of all four themes became the README images).
**PR #21** (`settings-order`) is superseded by #20 (which has its commits plus the later order
tweak): close it unmerged. Its worktree `../Wayfarer-settings-order` can then be removed.

Settings order, final (operator-approved): **Strip** Theme, Background opacity, Shape, Length,
UI size, Centre on game view (look, form, size, placement); **Markers** the eight types with
colours; **Marker display** Range, Distance as height, Distance as size, Shrink when zoomed out,
Marker size; **Map icons**. Positions and sections only, no key renames.

**Next:**
1. #20 and #21 are merged. **README reorder** on `readme-order`: one-line description (README,
   hub properties, GitHub repo description all match), sections reordered (read the strip, what it
   doesn't do, themes, settings, how it behaves). Merge once CI is green. The final Strip order (UI
   size after Length) has not been seen in-game; it only moved positions.
2. **Clan, chat-channel and team-cape dots** not yet seen live; the operator will check with a clanmate.
3. Not covered by a property yet (listed in `BugPropertiesTest`'s Javadoc): minimap-hidden check,
   crowd dedupe, "don't resize a placed strip". Each needs pulling out of the overlay first.

**Themes review (done, 2026-11-30).** Reviewer pass over `c09f0e7..897874f`; one real bug: a
RuneLite profile switch overwrote Background opacity, because `ConfigManager.switchProfile` loads
the new profile, then posts a `ConfigChanged` per differing key, and `ProfileChanged` only after
`[measured: client 1.13.8 sources, lines 206-242]`. Operator chose fix (a): the slider follows a
theme change only while at the previous theme's default. Also: rollers clipped to the shape
(operator's choice), one fill shape instead of three, geometry cached per size, ring tests that
measure thickness (two mutants that passed the old tests now fail), and Pointed needs
width >= height `[measured: widest failing width = height-1 or -2 at every height 18-74]`, with
today's margin one pixel (75 vs 74) pinned by `StripLengthTest`.

**Operator notes, 2026-11-30:** hover text approved ("happy with the hover text"). UI size feels
best at **105% on a 14" MacBook Retina**. The default stays 100%, since one screen shouldn't set it
for all; switch the `uiSize` default in `WayfarerConfig` if the operator asks.

**Friend-marker facts (merged).** Friend green `#00FF00` sampled from the minimap (control: a player
dot in the same crop read `#FFFFFF`). Contrast vs the old `#20C020`: Gielinor 8.76 vs 4.94, Stone
5.69 vs 3.20, Wayfarer at 42% over light ground 2.57 vs 1.45, Scroll 1.55 vs 1.14 `[measured]`.

**Clan-marker facts (merged in #17).** Groups: friend > clan > chat > team > player; a group switched
off falls through to the next. Defaults are the minimap's own sprite colours, read from the wiki's
PNGs (`?format=original`; the default URL serves lossy WebP): white `#FEFEFE`, red `#FE0C0C`,
yellow `#FCFC02`, purple `#AA00BE` (chat channel), team blue `#136EF7`, green `#00FF00`
(screenshot), clan orange `#FF8A00` (`Minimap_clan_chat_marker.png`, saved by the operator because
both wikis 403 scripted downloads and spoofing a browser was refused). The 2017 sprite named
"clan marker" is purple because friends chat was called clan chat then `[documented, OSRS wiki]`.
Monsters are cyan `#00E0E0` (operator's pick: clan took orange; cyan is the widest free hue).
Every dot has the game's 1px `#000001` shadow, confirmed in a Scroll screenshot. **Watch:** purple
and blue are weak on Stone (1.28, 1.71:1) and Gielinor (1.98, 2.64) `[measured]`.

**Friend-marker history (merged, kept so it isn't re-derived).** Operator in-game check 1 (2026-11-30): markers were see-through (alpha 230 falling to 120 with distance), so white read grey on Gielinor (`#8C857C` measured) and a friend's green went pale over a stranger's white dot at the same spot (`#316F25` alone vs `#5E9E55`). Operator chose solid dots, fading only at the strip ends; the distance fade is gone. The near-tile fade (`nearFade`) was kept at first; **operator check 2** found close dots dull, so it was removed too. Dots are now solid apart from the strip-end and fade-in fades. Watch for close passers-by flicking across the strip, which is what it existed to quiet. *Range follows zoom* was removed at the operator's request (LESSONS 2026-11-30, friend markers). The flicker the near-fade quieted is already limited by the marker speed cap; nothing added, operator to report if it shows. The green was then sampled from a minimap crop the operator sent.

**Done: themes (Wayfarer / Gielinor / Stone / Scroll). Merged; the notes below are history.**
- The design is revision 2, at the end of `docs/superpowers/specs/2026-11-30-stone-theme-design.md`. The
  operator picked it from local mockups (`concepts/theme-mockups.html`; `concepts/` is in
  `.git/info/exclude`).
- Choosing a theme sets Background opacity to the theme's default (Wayfarer 42, the others 100). This
  is done in `WayfarerPlugin.onConfigChanged`, and switching theme resets it.
- Scroll's letters are 3.19:1. That was the operator's choice; the test allows 3:1 for Scroll only.
- Revision 2 was built inline after the reviewed revision 1, with no separate plan. **Next session:** run
  one fresh `reviewer` pass over `main..themes-stone` before the PR, then the in-game check:
  1. Wayfarer is identical to the old look.
  2. Each theme moves the slider (Wayfarer to 42, the others to 100).
  3. Gielinor, Stone and Scroll in Pill, Square and Pointed: borders and rollers are clean at 50% and
     200% UI size.
  4. Stone's dark ticks are visible.
  5. Scroll's letters are readable enough.
- **Operator in-game check, 2026-11-30: all four themes "look amazing".** Findings:
  - The opacity slider doesn't redraw until the settings panel is reopened. RuneLite 1.13.8's
    `ConfigPanel` has no config-change listener (`[measured: javap]`), so a plugin can't refresh it
    without reflection. The operator accepted this, and the Theme description now says to reopen
    the panel. Expected behaviour, not a bug.
  - Square + Scroll: the strip's square corners stick out past the rounded rollers. The operator
    accepted it as is.
- **In progress: friend marker, on branch `friend-marker` (decided with the operator 2026-11-30).**
  `Player.isFriend()` exists in API 1.13.8 `[measured: javap]`.
  1. A "Friends" checkbox (same control as Players), on by default, plus a "Friend colour" picker.
     It works even with Players off, which gives a friends-only view.
  2. The same Wilderness and PvP-world hiding as Players (`PvpAreas.hidesPlayers`).
  3. A friend gets the friend colour instead of the player colour. Friends are drawn after players and
     before monsters, so a threat is still never buried.
  4. Default colour: the minimap's friend green. RuneLite's Minimap plugin has no default colours
     (`friendColor()` etc. are abstract in `MinimapConfig`, so the game's own sprites are used
     `[measured: javap, client 1.13.8]`), and the OSRS wiki gives no hex. So sample a screenshot
     taken in-game, then check the colour on all four themes.
  5. Make the colour-or-none choice a pure function, and write its test first.
- **Queued after that: clan markers.** The operator thought clan was blue, but the OSRS wiki
  (Minimap, "Markers" table) says: green = friend, **purple = chat-channel member, orange = clan
  member, blue = same team cape**, white = player `[documented]`. The wiki's image filenames pair
  purple/orange the other way round, so confirm in-game. **Show the operator before building:** clan
  orange would clash with this plugin's monster marker (`SIGNAL_ORANGE`), which is chosen to stand
  out as the threat colour. The API has `isClanMember()` and `isFriendsChatMember()`. Same PvP hiding.
- Deferred minors from review 1: done on `theme-doc-tidy`. The `CompassTheme` Javadoc one no
  longer applied, because revision 2 rewrote that Javadoc.

**Fixed (strip-over-hitsplats): hitsplats and health bars drew over the strip** (operator screenshot, Scroll theme, 2026-11-30: a goblin's blue hitsplat and a health bar sat on top of the icon row). Cause is ours: `WayfarerOverlay` uses `OverlayLayer.ABOVE_SCENE` (`WayfarerOverlay.java:202`, unchanged since the first commit). Candidate fix: `OverlayLayer.UNDER_WIDGETS`, which should draw after hitsplats and health bars but still under the minimap, chat and side panels `[assumed: from RuneLite's layer names, not tested]`. Check in-game: a hitsplat under the strip, the strip still under open interfaces (bank, chat), and that dragging and snapping still work. One-line change, so `/scope` then implement.

**Follow-up (harness, not this repo): the pre-push gate silently skips pushes from a git worktree.**
`core.hooksPath` is the relative `.githooks`, which git resolves per worktree, and `.githooks/` is
untracked, so `../Wayfarer-settings-order` has no hooks and its push printed no gate at all
`[measured 2026-11-30: rev-parse --git-path hooks -> .githooks; ls -> No such file]`. The gate was
then run by hand for that push (ref line on stdin, `deb9d7a..e00f82c`, 2 commits, passed). Fix
belongs in the harness: an absolute hooksPath, or the worktree skill copying/linking `.githooks`.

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
5. Scroll's rollers are full rounded rolls at both ends on every shape, standing past a Pill or
   Pointed outline. Cutting them to the shape was built and tried in-game; the operator kept the
   full rolls because they read as a scroll (2026-11-30).

## Testing reminder

Only the operator can verify in-game (AGENTS.md). Launch with `./gradlew run`, then ask for
screenshots at 50% and 200% in both the smallest and a full window.
