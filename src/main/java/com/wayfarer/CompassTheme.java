package com.wayfarer;

import java.awt.Color;

/**
 * The strip's colours and trim, per theme. Marker colours are not here: they
 * are the player's, set in config, and no theme overrides them.
 *
 * Choosing a theme moves the opacity slider to the theme's default
 * (WayfarerPlugin); the player can adjust it from there. The OSRS themes
 * default to solid because the game's own panels are solid, and a solid
 * strip reads the same over any scenery.
 *
 * Mocked up and chosen by the operator, 2026-11-30
 * (docs/superpowers/specs/2026-11-30-stone-theme-design.md, revision 2).
 */
public enum CompassTheme
{
	/** The original: quiet, minimal and see-through, so it stays out of the way. */
	WAYFARER("Wayfarer", Palette.WARM_BLACK, Palette.SNOW_WHITE, Palette.PAPER,
		null, null, Palette.AMBER, 42, true, null, null),

	/** The game's interface brown, solid, with yellow letters and the OSRS title orange for the caret. */
	GIELINOR("Gielinor", new Color(0x3E3529), new Color(0xFFFF00), new Color(0x8B7355),
		new Color(0x18140C), new Color(0x5A4A3A), new Color(0xFF981F), 100, true, null, null),

	/**
	 * The grey-brown of the game's chat and tab buttons (#565151, sampled
	 * from an in-game screenshot), with a dark edge and the bevel brown
	 * (#776754) inside it.
	 */
	STONE("Stone", new Color(0x565151), new Color(0xFFFF00), new Color(0x2B2825),
		new Color(0x1C1A15), new Color(0x776754), new Color(0xFF981F), 100, true, null, null),

	/**
	 * The quest-complete scroll: golden tan with the game's own dark-gold
	 * lettering and wooden rollers at both ends, sampled from the operator's
	 * reference image. Its letters reach 3.19:1, under the 4.5:1 other
	 * themes meet. The operator chose fidelity to the game over a darker
	 * brown (#3C2A06, 6.47:1) after comparing both side by side.
	 */
	SCROLL("Scroll", new Color(0xC8B068), new Color(0x705810), new Color(0x887840),
		new Color(0x786838), null, new Color(0xB8302A), 100, false, new Color(0xB0A058), new Color(0x786838));

	private final String label;
	private final Color surface;
	private final Color letters;
	private final Color ticks;
	private final Color outline;
	private final Color innerOutline;
	private final Color caret;
	private final int defaultOpacity;
	private final boolean letterShadow;
	private final Color rollerLight;
	private final Color rollerDark;

	CompassTheme(String label, Color surface, Color letters, Color ticks, Color outline, Color innerOutline,
		Color caret, int defaultOpacity, boolean letterShadow, Color rollerLight, Color rollerDark)
	{
		this.label = label;
		this.surface = surface;
		this.letters = letters;
		this.ticks = ticks;
		this.outline = outline;
		this.innerOutline = innerOutline;
		this.caret = caret;
		this.defaultOpacity = defaultOpacity;
		this.letterShadow = letterShadow;
		this.rollerLight = rollerLight;
		this.rollerDark = rollerDark;
	}

	Color surface()
	{
		return surface;
	}

	Color letters()
	{
		return letters;
	}

	Color ticks()
	{
		return ticks;
	}

	/** The outer 1px border, or null for none. */
	Color outline()
	{
		return outline;
	}

	/** A second 1px border just inside the outer one, or null for none. */
	Color innerOutline()
	{
		return innerOutline;
	}

	Color caret()
	{
		return caret;
	}

	/** The opacity the slider moves to when this theme is chosen. */
	int defaultOpacity()
	{
		return defaultOpacity;
	}

	/**
	 * The opacity to keep after the theme changes from {@code previousName}
	 * (as saved: an enum name, or null when never set) to {@code next}. The
	 * slider moves to the new theme's default only if it still sits at the
	 * previous theme's default; a value the player chose stays. RuneLite
	 * reports a profile switch as a theme change too, and gives no way to tell
	 * the two apart, so this is what keeps a switch from overwriting the new
	 * profile's opacity (review 2026-11-30, finding 1).
	 */
	static int opacityAfterThemeChange(String previousName, CompassTheme next, int current)
	{
		CompassTheme previous = WAYFARER;
		for (CompassTheme t : values())
		{
			if (t.name().equals(previousName))
			{
				previous = t;
			}
		}
		return current == previous.defaultOpacity ? next.defaultOpacity : current;
	}

	/** Whether letters get the 1px dark drop shadow. A light strip doesn't want one. */
	boolean letterShadow()
	{
		return letterShadow;
	}

	/** Whether to draw wooden rollers at both ends. */
	boolean rollers()
	{
		return rollerLight != null;
	}

	Color rollerLight()
	{
		return rollerLight;
	}

	Color rollerDark()
	{
		return rollerDark;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
