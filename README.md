# Wayfarer Compass

A Skyrim-style compass strip for RuneLite.

![Wayfarer Compass in game](docs/hero.jpg)

A heading tape sits at the top of the game view. A fixed amber caret marks where your camera points,
and the directions (N, NE, E, SE, S, SW, W, NW) slide beneath it as you turn. Nearby players, NPCs,
drops and landmarks ride along underneath, each in its own direction, so you can tell at a glance
what's around you and which way it is.

## What it shows

**Dots**, in the middle row, in the minimap's own colours, each with the minimap's thin dark shadow:

| Dot | Meaning |
|---|---|
| White | Another player |
| Green | A player on your friends list |
| Orange | A member of your clan |
| Purple | A member of the chat channel you're in |
| Blue | A player wearing the same team cape as you |
| Cyan | An NPC you can attack (the minimap draws every NPC yellow; cyan is the one colour it doesn't use) |
| Yellow | Any other NPC |
| Red | Items on the ground, such as drops (one dot per tile, like the minimap) |

A player in more than one group shows as the closest: friend, then clan, then chat channel, then team cape.

**Map icons**, in the bottom row: the same bank, altar and shop icons your minimap draws, pointing the
way to each one.

Only things that already appear on your minimap are marked.

### How it behaves

- **Near and far.** By default, distant dots sit higher in their row, like things on the horizon.
  Dots are solid at any distance, so their colour holds over every theme.
- **Calm movement.** Dots glide rather than jump, and never cross more than half the strip in a
  second. Turning your camera still moves everything instantly.
- **Crowds.** A crowd standing on one spot shows as one dot, not a growing blob.
- **Passing through.** When someone runs straight through you, their dot fades back in on the other
  side instead of sliding the long way round.
- **Rows come and go.** Each row only exists while something uses it. Turn off every dot type and
  the icons move up under the letters; turn the icons off too and you get a slim directions-only strip.

## Settings

### Strip

| Setting | Default | What it does |
|---|---|---|
| Theme | Wayfarer | *Wayfarer* is minimal and see-through. *Gielinor*, *Stone* and *Scroll* match the game's own interface. Choosing one moves Background opacity to suit it (Wayfarer 42%, the others solid), unless you've set opacity yourself |
| Background opacity | 42% | How solid the strip is. Over very bright fog or pale stone the letters are easier to read at 54% or above |
| UI size | 100% | Scales the whole strip, 50% to 200%. Length grows with it up to 125%; beyond that only letters, markers and icons grow. Where the minimap leaves too little room, the whole strip shrinks to fit, keeping its proportions |
| Shape | Pill | *Pill*, *Square* or *Pointed* ends |
| Length | Scimitar | *Dagger*, *Scimitar*, *Longsword* or *Godsword*, shortest to longest |
| Centre on game view | On | Pins the strip to the true top centre. RuneLite's own top-centre spot sits a little left of centre, because it centres on the area beside the minimap |

The four themes, each shown with a different shape and length, all at 100% UI size:

![Stone theme, Square shape, Dagger length](docs/theme-stone.png)

*Stone, Square, Dagger.*

![Scroll theme, Scimitar length](docs/theme-scroll.png)

*Scroll, Scimitar. The wooden rollers sit at both ends whatever the shape.*

![Gielinor theme, Pointed shape, Longsword length](docs/theme-gielinor.png)

*Gielinor, Pointed, Longsword.*

![Wayfarer theme, Pill shape, Godsword length](docs/theme-wayfarer.png)

*Wayfarer, Pill, Godsword.*

![Background opacity from see-through to nearly solid](docs/opacity.png)

*Background opacity, from see-through to nearly solid.*

### Markers

| Setting | Default | What it does |
|---|---|---|
| Players, Friends, Clan, Chat channel, Team cape, Monsters, Other NPCs, Ground items | On | Each kind of dot has its own switch and colour picker (with transparency). Friends, Clan, Chat channel and Team cape work with Players off; switch one off and those players show as the next group they belong to |

### Marker display

| Setting | Default | What it does |
|---|---|---|
| Range | 30 tiles | How far away something can be and still get a dot (4 to 50) |
| Distance as height | On | Distant dots sit higher in their row |
| Distance as size | Off | Distant dots draw smaller |
| Shrink when zoomed out | Off | Like looking down from higher up: the further out you zoom, the smaller every dot |
| Marker size | 100% | Size of the dots, 50% to 200%, on top of UI size. The strip grows taller to fit larger dots |

### Map icons

| On by default | Off by default |
|---|---|
| Banks (and the Grand Exchange) | Rare trees, Transport, Skilling, Minigames |
| Altars | Slayer masters, Quests, Dungeons |
| Shops | Services (tutors, estate agent, makeovers) |

Icons reach your full Range. **Icon size** (50% to 200%, on top of UI size) sets how big they draw; the strip grows taller to fit larger icons.

The **Reset** button at the bottom of the settings panel puts everything back to the defaults. To move
the strip, turn off **Centre on game view**, then hold Alt (Option on a Mac) and drag, the way RuneLite
moves any overlay; Alt+right-click puts it back.

## What it doesn't do

It only draws. It never moves your camera, clicks, or sends anything to the game, and it shows nothing
your minimap doesn't already show.

## Building

Needs Java 11. Run `./gradlew build` to build and test, or `./gradlew run` to launch a development
client with the plugin loaded.

## License

BSD 2-Clause. See [LICENSE](LICENSE).
