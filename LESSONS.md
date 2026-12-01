# Lessons

What went wrong, what fixed it, and what to do differently. Newest first. Words in *italics* are
explained in the glossary at the bottom.

---

## 2026-11-30 — Review fixes, and every old bug as a property test

**Bottom line:** checking each old fix against *every* input, not the one that was seen, found three
new bugs in an hour. All three were tiny, and none would have been found by looking.

### 1. Test the whole range, not the case you saw

- **What changed:** every bug fixed so far became a *property test*: a rule checked against every
  setting value (they are whole percents, so there are only 151 of each), or a stated grid where the
  input is a real number. The ledger is `BugPropertiesTest`; things the code assumed without saying
  are in `InvariantsTest`.
- **What it found:**

| Bug | How big | Cause |
|---|---|---|
| UI size sometimes didn't make the strip longer | 1px, in 45,701 of 1,216,304 cases | `width * scale / scale` came out one short (lesson 3) |
| A near dot's shadow sat 1px under the strip | Marker size 50-54% with Distance as size: 3,944 cases | the lane was sized for the dot, not the dot plus its shadow |
| A bearing came out as 360 instead of 0 | one value a hair below 360 | rounding; can't happen with real tile positions, fixed anyway |

- **When a property fails, measure before fixing.** The dot failure first read as "dots cover map
  icons again", the bug from 9e55514. Counting showed zero dots touching an icon. The real problem was
  smaller and different: a shadow past the strip's edge.

### 2. A fix can quietly undo an older fix

- **What happened:** the first fix for the shadow moved a dot up by its size. With *Shrink when zoomed
  out* on, size follows zoom, so zoom now moved dots. That was the exact bug 01f0de6 fixed.
- **What caught it:** the older fix had just become a property test, and it failed.
- **Fix:** move the dot by its *largest* size, which doesn't change with zoom.
- **Lesson:** a fix without a test is a fix the next change can undo without anyone knowing.

### 3. In floating point, `x * s / s` is not `x`

- Multiplying by a number and dividing by it again can land a hair under the original. Cutting off
  the fraction (`(int)`) then drops a whole pixel. If the answer should be exactly `x`, return `x`.

### 4. "A setting changed" doesn't mean the player changed it

- **What happened:** picking a theme reset the opacity slider. Switching RuneLite *profile* also sends
  "theme changed", with the new profile already loaded, so the plugin overwrote that profile's opacity.
  RuneLite only announces the profile switch afterwards, so the plugin can't tell the two apart.
- **Fix:** the slider moves only if it's still at the old theme's default, meaning the player never
  touched it. That rule works whoever made the change.
- **Found by:** a fresh reviewer reading RuneLite's own source, not by testing in-game.

### 5. A test can pass with the feature broken

- The old border test checked one point on the top edge. Squares with **no side borders** passed it.
  The new test measures each border's thickness on every edge.
- **How to tell:** break the code on purpose (a *mutation*) and run the test. 13 mutations were run
  for the new tests; all now fail. Two survived the first time, and each one survived for a reason:
  - **"Icon size does nothing" passed.** The test only checked that height never *shrinks*. It now
    also checks that 200% is taller than 50%.
  - **Moving dots into the icon lane passed.** The new shadow fix pulls any dot back into its lane,
    whatever the code above it does. Breaking the fix as well made the test fail.
- **When a mutation survives, find out why before calling the test useless.** "The test is weak" and
  "something else now guarantees it" look the same from outside.

---

## 2026-11-30 — Friend markers: see-through dots, and a setting nobody could see

**Bottom line:** the dots were faded on purpose in three ways, and in-game screenshots showed every
one of them costing colour. Fading is now only for the strip's ends and the first moment a dot appears.

### 1. A see-through dot is not the colour you picked

- **What happened:** dots were drawn at 47% to 90% strength depending on distance, and at 20% right
  next to you. On the brown Gielinor strip, white measured `#8C857C` (grey), and a friend's green went
  pale (`#316F25` alone, `#5E9E55` with a white dot under it).
- **Why:** a half-transparent dot is mixed with whatever is behind it: the strip, or another dot.
- **Fix:** dots are solid. Distance was already shown by height and size, so fading it as well
  only cost colour. The near-tile fade went too, after a second check showed close dots going dull.
- **What it was for:** someone walking past you swings across the strip fast. The dots' speed limit
  (half a strip width a second, `MARKER_MAX_DEG_PER_SEC`) already handles that without dimming, so
  watch for it before adding anything.
- **How it was found:** reading the pixel colours out of the operator's screenshots, not by eye.

### 2. Removed: "Range follows zoom"

- **What it did:** zooming the camera in cut how far away things got dots, to about a third of Range.
- **Why it went:** it was off by default, so the operator couldn't tell what it did. It duplicated
  Range, and a note in the code said it might do nothing in one of the two window modes, which was
  never checked. Less, but better.
- **Saved settings:** none needed migrating. Anyone who had it on now gets their full Range.
- **If it comes back:** it's in git history (`CompassMath.zoomedRange` and its test). Check that zoom
  works in both resizable and fixed mode first.

---

## 2026-11-30 — Themes (PR #14) and planning the friend marker

**Bottom line:** two questions were settled by checking the source, not by memory or by more code.
One saved a colour clash before any code existed; the other turned a "bug" into one sentence of help.

### 1. A game fact you remember is not a game fact

**Bottom line:** any colour that means something in the game has to come from the game.

- **What happened:** the plan for clan markers said "blue, like the minimap". The OSRS wiki says blue
  means *same team cape*; clan members are orange, and chat-channel members purple.
- **Why it mattered:** orange is already this plugin's threat colour (attackable NPCs). Clan markers
  in "the minimap's colour" would have looked exactly like monsters.
- **What to do:** check the wiki, or a screenshot from the game, before choosing a colour that copies
  the game. Even then, RuneLite gave no exact value (it keeps the game's own dot images), so sample a
  real screenshot for the exact colour.

### 2. Not every glitch on screen is yours to fix

**Bottom line:** first find out whose code draws the thing that looks wrong.

- **What happened:** choosing a theme changes the opacity setting, but the slider on screen didn't
  move until the panel was reopened.
- **Cause:** RuneLite's settings panel (1.13.8) never listens for settings changing, which we
  confirmed by reading its compiled code with *javap*. Forcing it to redraw would need *reflection*,
  which hub plugins are not allowed to use.
- **Fix:** one sentence in the setting's description: reopen the panel to see the new value.

---

## 2026-11-28 — Adding UI size (PR #11)

**Bottom line:** it took six rounds to get the size setting right, and every bug was caught by the
operator's screenshots, not by the tests. The tests checked the arithmetic, while the bugs were in
what a player would see. Each lesson below became a test that fails on the old behaviour.

### 1. One limit for everything makes everything the same

**Bottom line:** when every length option is cut to the same ceiling, the options stop being
different.

- **What happened:** to stop the strip getting too long, every length was limited to Godsword's
  width at 125%. At 200%, Longsword and Godsword then hit that limit and came out exactly the same
  length.
- **Fix:** grow every length by the same factor, and stop growing it past 125%. Lengths keep their
  proportions to each other.
- **Test:** `lengthsStayDistinctAtEveryUiSize`.

### 2. Measure the obstacle; don't guess it as a percentage

**Bottom line:** the minimap is a fixed size, so a limit set as a share of the window is wrong at
some window sizes.

- **What happened:** the strip was limited to a share of the game view's width. That worked in a
  big window. In a small window the minimap takes up more of the width, and the strip ran under
  the orbs.
- **Fix:** read where the minimap actually is on screen (its *widget* bounds) each frame, and stop
  8px short of it.
- **Test:** `neverLongerThanTheRoomBesideTheMinimap`.

### 3. Shrink the whole thing, not one dimension

**Bottom line:** making the strip shorter without making its letters smaller crams them.

- **What happened:** in a small window the strip was cut shorter, but the letters stayed at 200%.
  "NW" and "NE" pressed against the ends.
- **Fix:** when the strip doesn't fit, shrink all of it — letters, dots, icons and length — by the
  same amount. It looks like the large-window version, only smaller. (The Rams answer: no special
  case such as hiding ticks, just keep the proportions.)
- **Test:** `aStripTooBigForTheRoomShrinksWholeNotJustShorter`.

### 4. Every setting must visibly do something

**Bottom line:** fixing lesson 1 by fitting all lengths to the longest one created a range where
the slider did nothing.

- **What happened:** in the smallest window, Godsword already filled the space at 80%. Because all
  lengths were fitted to Godsword, moving UI size from 80% to 125% changed nothing at all for
  Dagger and Scimitar.
- **Fix:** each length fits only itself. The trade-off, chosen with the operator: in the smallest
  window the longer lengths may meet at the minimap's edge.
- **Test:** `uiSizeGrowsALengthThatFitsEvenInASmallWindow`. Run against the old code, it reports
  Dagger stuck at 152px across the whole range.
- **Takeaway:** two goals ("lengths always different" and "the slider always works") can conflict.
  Say so and let the operator choose, rather than quietly picking one.

### 5. Don't resize something the player placed

**Bottom line:** an overlay that changes size as you drag it feels broken, even when the reason is
sound.

- **What happened:** the minimap check was extended to strips the player had dragged. The strip
  then grew and shrank depending on where it was dropped.
- **Fix:** fit to the minimap only when the plugin chooses the position, which is when the strip is
  centred. A placed strip keeps its size, like every other RuneLite overlay.

### 6. Check the expected number before trusting the test

**Bottom line:** twice, a failing test was the test's own arithmetic, not the code.

- **What happened:** one test expected Dagger to be 300px when 25% of 1183 is 295. Another lost a
  pixel (549 instead of 550) because a fraction was rounded down before a division, not after.
- **Fix:** work the expected value out step by step. Keep fractions until the last step.

### 7. Passing tests are not a working feature

**Bottom line:** all the unit tests passed in every round, including the rounds with visible bugs.

- **Why:** the tests checked the formulas as written. None of them asked the question a player
  asks: "do these four options look different, and does this slider change anything?"
- **What worked:** screenshots of every length, at the smallest and largest size, in the smallest
  and a full window. Each bug was then turned into a test of what the player sees, and confirmed
  to fail on the broken version before it was kept.
- **Next time:** before calling a visual setting done, write the "does the player see a difference"
  test first, and ask for the screenshot grid up front.

---

## Ideas for future checks

| Idea | Why |
|---|---|
| A test that every size setting changes the output at every step of its slider | Partly done 2026-11-30: UI size (`uiSizeAlwaysGrowsAStripThatFits`) and lane sizes (200% > 50%). Not yet every step for Marker and Icon size |
| A test that every preset in a list stays distinct across window sizes | Done 2026-11-30: `withRoomToSpareEachLengthIsLongerThanTheLast`, every view to 4000px and every UI size |
| Pull the minimap-hidden check, crowd dedupe and "don't resize a placed strip" out of the overlay | So they can get property tests too; listed in `BugPropertiesTest` as not yet covered |

---

## Glossary

| Term | Meaning |
|---|---|
| Overlay | Something RuneLite draws on top of the game, such as this compass strip |
| Widget | A piece of the game's own interface, such as the minimap or an orb, with a known position on screen |
| Resizable mode | The game layout where the window can change size and the minimap sits over the top-right corner of the game view |
| Preset | One of the fixed length choices: Dagger, Scimitar, Longsword, Godsword |
| Fit factor | A number of at most 1 that the whole strip is multiplied by so it fits the space available |
| Dead zone | A range of a setting where moving it changes nothing on screen |
| Rams | Dieter Rams, the designer whose principle "less, but better" guides this plugin's look |
| javap | A tool that comes with Java and lists what a compiled class contains, so you can check what a library does without its source code |
| Alpha | How solid a colour is drawn, from 0 (invisible) to 255 (solid). Anything in between mixes with what is behind it |
| Reflection | A Java feature that lets code reach into another class's private parts at run time. RuneLite forbids it in hub plugins |
| Property test | A test that checks a rule ("the strip never gets shorter") against every input in a range, not one example |
| Invariant | Something that must always be true, like "a bearing is between 0 and 360" |
| Counterexample | One input that breaks a rule. Finding one proves the rule wrong; not finding one over a whole finite range proves it right for that range |
| Mutation | Breaking the code on purpose to check that a test notices. If the test still passes, it isn't testing what it claims |
| Floating point | How computers store numbers with fractions. Most fractions are stored slightly off, so maths on them can land a hair away from the exact answer |
| Profile | A saved set of RuneLite settings. Switching profile swaps every setting at once |
