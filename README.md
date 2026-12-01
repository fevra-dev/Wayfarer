# Wayfarer Compass

A compass along the top of the game view. It turns with your camera and points to what's nearby: players, NPCs, ground items, banks and shops.

![Wayfarer Compass in game](docs/hero.jpg)

## Reading the strip

Top to bottom, the strip has three rows.

**Directions.** A fixed amber caret marks where your camera points. The directions (N, NE, E, SE, S,
SW, W, NW) slide beneath it as you turn.

**Dots**, in the minimap's own colours, each placed in the direction of what it marks:

| Dot | Meaning |
|---|---|
| White | Another player |
| Green | A player on your friends list |
| Orange | A member of your clan |
| Purple | A member of the chat channel you're in |
| Blue | A player wearing the same team cape as you |
| Cyan | An NPC you can attack |
| Yellow | Any other NPC |
| Red | Items on the ground, such as drops |

A player in more than one group shows as the closest: friend, then clan, then chat channel, then team cape.

**Map icons**: the same bank, altar and shop icons your minimap draws, pointing the way to each one.

Only things that already appear on your minimap are marked.

## What it doesn't do

It only draws. It never moves your camera, clicks, or sends anything to the game, and it shows nothing
your minimap doesn't already show.

## Themes

*Wayfarer* is minimal and see-through. *Gielinor*, *Stone* and *Scroll* match the game's own interface.
Each is shown here with a different shape and length, at 100% UI size.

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

## Settings

In the same order as the settings panel.

### Strip

| Setting | Default | What it does |
|---|---|---|
| Theme | Wayfarer | The strip's look. Choosing one moves Background opacity to suit it (Wayfarer 42%, the others solid), unless you've set opacity yourself |
| Background opacity | 42% | How solid the strip is. Raise it if the letters are hard to read over bright ground |
| Shape | Pill | *Pill*, *Square* or *Pointed* ends |
| Length | Scimitar | *Dagger*, *Scimitar*, *Longsword* or *Godsword*, shortest to longest |
| UI size | 100% | Scales the whole strip, 50% to 200% |
| Centre on game view | On | Pins the strip to the true top centre of the game view |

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
| Marker size | 100% | Size of the dots, 50% to 200%, on top of UI size |

### Map icons

| On by default | Off by default |
|---|---|
| Banks (and the Grand Exchange) | Rare trees, Transport, Skilling, Minigames |
| Altars | Slayer masters, Quests, Dungeons |
| Shops | Services (tutors, estate agent, makeovers) |

**Icon size** (50% to 200%, on top of UI size) sets how big they draw.

**Moving the strip.** Turn off *Centre on game view*, then hold Alt (Option on a Mac) and drag, the way
RuneLite moves any overlay. Alt+right-click puts it back.

**Reset**, at the bottom of the settings panel, puts everything back to the defaults.

## How it behaves

- **Near and far.** By default, distant dots sit higher in their row, like things on the horizon.
  Dots are solid at any distance, so their colour holds over every theme.
- **Calm movement.** Dots glide rather than jump, and never cross more than half the strip in a
  second. Turning your camera still moves everything instantly.
- **Crowds.** A crowd standing on one spot shows as one dot, not a growing blob. Ground items show one
  dot per tile, like the minimap.
- **Passing through.** When someone runs straight through you, their dot fades back in on the other
  side instead of sliding the long way round.
- **Rows come and go.** Each row only exists while something uses it. Turn off every dot type and
  the icons move up under the letters; turn the icons off too and you get a slim directions-only strip.
- **Room to grow.** Larger markers or icons make the strip taller to fit them. Length grows with UI
  size up to 125%; beyond that only letters, markers and icons grow. Where the minimap leaves too
  little room, the whole strip shrinks to fit, keeping its proportions.
- **True centre.** RuneLite's own top-centre spot sits a little left of centre, because it centres on
  the area beside the minimap. *Centre on game view* uses the middle of the game view instead.
- **Monster cyan.** The minimap draws every NPC yellow. Cyan is the one colour it doesn't use, so
  attackable NPCs get it.

## Building

Needs Java 11. Run `./gradlew build` to build and test, or `./gradlew run` to launch a development
client with the plugin loaded.

## License

BSD 2-Clause. See [LICENSE](LICENSE).
