# Stone Theme Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Add a "Theme" setting with Classic (today's look, unchanged) and Stone (an OSRS-style recolour).

**Architecture:** A new `CompassTheme` enum carries each theme's five strip colours. The overlay reads them from `config.theme()` instead of the fixed `Palette` constants. Marker colours stay in config and are untouched.

**Tech Stack:** Java 11, RuneLite client API, JUnit 4, Gradle.

**Spec:** `docs/superpowers/specs/2026-11-30-stone-theme-design.md`

## Global Constraints

- Java 11. No reflection. `AGENTS.md` applies.
- New config key `theme`, in group `wayfarercompass`. No existing key or group is renamed.
- The default is `CLASSIC`, and it must render exactly as before: same surface, letter, tick and caret colours and alphas, and **no outline**.
- Stone values: surface `#0F0C08`, letters `#FFFF00`, ticks `#B79D7E`, outline `#736559`, caret `#FF981F`.
- Every theme's letter colour clears **4.5:1** over `#E8E4DC` with the surface blended at **54%** alpha.
- Player-set marker colours (`playerColor`, `monsterColor`, `npcColor`, `itemColor`) are not touched by any theme.

## Review Focus

1. **A Classic user updates the plugin.** The strip must look identical. This is pinned by `classicMatchesThePreThemePalette` (Task 1), and by Task 2 drawing the outline only when it isn't null.
2. **Stone at a low opacity setting** (for example 31%). The letters may be hard to read. That is the player's choice and the existing opacity description already warns about it. No code change; the in-game check covers it.
3. **Pointed and Pill shapes with an outline.** The 1px stroke must not be clipped at the tips or the rounded ends. This is visual only, so it goes in the Task 2 in-game checklist.
4. **Caret alpha.** Today's caret is drawn at alpha 230. Each theme's caret must keep that 230, so Stone's orange doesn't look heavier than Classic's amber. Pinned in Task 2's code step.
5. **Letter shadow.** It stays `Palette.WARM_BLACK` in every theme, because the drop shadow is what makes letters readable over scenery, not decoration.

---

### Task 1: `CompassTheme` enum with a contrast guard

**Files:**
- Create: `src/main/java/com/wayfarer/CompassTheme.java`
- Test: `src/test/java/com/wayfarer/CompassThemeTest.java`

**Interfaces:**
- Produces: `enum CompassTheme { CLASSIC, STONE }` with getters `Color surface()`, `Color letters()`, `Color ticks()`, `Color outline()` (null means no outline) and `Color caret()`. `toString()` returns "Classic" and "Stone", the same pattern as `StripShape`. All colours are fully opaque; the overlay applies alpha.

- [ ] **Step 1: Write the failing tests**

```java
@Test public void classicMatchesThePreThemePalette() {
    assertEquals(Palette.WARM_BLACK, CompassTheme.CLASSIC.surface());
    assertEquals(Palette.SNOW_WHITE, CompassTheme.CLASSIC.letters());
    assertEquals(Palette.PAPER, CompassTheme.CLASSIC.ticks());
    assertNull(CompassTheme.CLASSIC.outline());
    assertEquals(Palette.AMBER, CompassTheme.CLASSIC.caret());
}

@Test public void stoneUsesTheSpecColours() {
    assertEquals(new Color(0x0F0C08), CompassTheme.STONE.surface());
    assertEquals(new Color(0xFFFF00), CompassTheme.STONE.letters());
    assertEquals(new Color(0xB79D7E), CompassTheme.STONE.ticks());
    assertEquals(new Color(0x736559), CompassTheme.STONE.outline());
    assertEquals(new Color(0xFF981F), CompassTheme.STONE.caret());
}

@Test public void everyThemesLettersClearFourAndAHalfToOneOverLightStone() {
    Color ground = new Color(0xE8E4DC);   // worst case behind the 54% default (spec)
    for (CompassTheme t : CompassTheme.values()) {
        Color strip = blend(t.surface(), ground, 0.54);
        double ratio = contrast(t.letters(), strip);
        assertTrue(t + " letters " + ratio, ratio >= 4.5);
    }
}
```

Test-local helpers: `blend(top, under, alpha)` is a per-channel `top*alpha + under*(1-alpha)`, rounded. `contrast(a, b)` is WCAG 2.x: sRGB to linear (`c/255 <= 0.03928 ? c/12.92 : ((c+0.055)/1.055)^2.4`), `L = 0.2126R + 0.7152G + 0.0722B`, ratio `(Lmax+0.05)/(Lmin+0.05)`. Expected `[measured with contrast-sweep.py, 2026-11-30]`: Classic about 4.57, Stone about 4.63.

- [ ] **Step 2: Run the tests and confirm they fail**

Run: `./gradlew test --tests com.wayfarer.CompassThemeTest`
Expected: a compile failure, because `CompassTheme` doesn't exist yet.

- [ ] **Step 3: Implement `CompassTheme`**

Use the constructor fields with `@RequiredArgsConstructor` and `@Getter(AccessLevel.PACKAGE)`, the same Lombok style as `StripShape`, plus a `label` field for `toString`. Classic references the `Palette` constants directly rather than copying their values. Give `STONE` a Javadoc line citing each value's source from the spec's table.

- [ ] **Step 4: Confirm the contrast test can fail**

Temporarily change Stone's surface to `#2B2825`. Run the test and expect `everyThemesLettersClearFourAndAHalfToOneOverLightStone` to fail with a ratio of about 3.7. Restore the value.

- [ ] **Step 5: Run the tests and confirm they pass**

Run: `./gradlew test`
Expected: all tests pass, including the 29 existing ones and the 3 new ones.

- [ ] **Step 6: Commit**

```bash
git add src/main/java/com/wayfarer/CompassTheme.java src/test/java/com/wayfarer/CompassThemeTest.java
git commit -m "Add CompassTheme: Classic and an OSRS Stone palette"
```

### Task 2: Theme setting, and the overlay drawing with it

**Files:**
- Modify: `src/main/java/com/wayfarer/WayfarerConfig.java` (Strip section)
- Modify: `src/main/java/com/wayfarer/WayfarerOverlay.java:90` (the `CARET` constant), `:318-334` (shape helpers), `:336-408` (`drawStrip`)

**Interfaces:**
- Consumes: the `CompassTheme` getters from Task 1.
- Produces: `CompassTheme WayfarerConfig.theme()`, with key `theme`, name "Theme", default `CompassTheme.CLASSIC`, in `stripSection`, at the position after the last existing item in that section. Description: "Colours of the strip. Classic is the original; Stone follows the OSRS interface. Marker colours stay as you set them".

- [ ] **Step 1: Add the config item.** Use the values listed under Interfaces.

- [ ] **Step 2: Make the overlay read the theme in `drawStrip`.** Read `CompassTheme theme = config.theme()` once per frame.
  - Surface: `theme.surface()` at the existing opacity alpha. Replaces `WARM_BLACK` at line 348.
  - Ticks: `theme.ticks()` at the existing `80 * alpha`. Replaces `PAPER`.
  - Letters: `theme.letters()`. Replaces `SNOW_WHITE`. The shadow stays `Palette.WARM_BLACK`.
  - Caret: `Palette.withAlpha(theme.caret(), 230)`. The `CARET` constant goes away.

- [ ] **Step 3: Draw the outline.** Add `private static void outlineStripShape(Graphics2D g, StripShape shape, int width, int height)`. It draws the same three shapes as `fillStripShape`, inset by half a pixel (use `Path2D`/`RoundRectangle2D.Double` with `BasicStroke(1f)`) so the stroke isn't clipped. Call it right after the fill **only when `theme.outline() != null`**, in the outline colour at the same alpha as the surface. Save and restore the graphics stroke around it.

- [ ] **Step 4: Build and test.**

Run: `./gradlew build`
Expected: BUILD SUCCESSFUL, all tests pass.

- [ ] **Step 5: Commit**

```bash
git add src/main/java/com/wayfarer/WayfarerConfig.java src/main/java/com/wayfarer/WayfarerOverlay.java
git commit -m "Theme setting: draw the strip in Classic or Stone"
```

- [ ] **Step 6: In-game check (operator only, per AGENTS.md).** Run `./gradlew run`, log in through the Jagex Accounts panel, then check:
  1. Classic, before and after: identical, with no outline.
  2. Stone in each shape (Pill, Square, Pointed): the outline is unbroken at the ends and tips.
  3. Stone over bright ground (fog, sand, pale stone) and over a dark cave: the yellow letters stay readable.
  4. Marker colours are unchanged when switching themes.
  5. Compare the yellow and orange to the game's own chat yellow and title orange.

Then update PICKUP.md, push, and open a pull request.
