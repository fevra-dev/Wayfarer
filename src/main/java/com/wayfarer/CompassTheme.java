package com.wayfarer;

import java.awt.Color;

/**
 * The strip's colours, chosen per theme. Marker colours are not here: they
 * are the player's, set in config, and no theme overrides them.
 *
 * Every theme's letters must clear 4.5:1 over light stone at the 54% default
 * opacity (CompassThemeTest), so the surface stays near-black in every dark
 * theme. Character comes from the letters, ticks, outline and caret instead.
 */
public enum CompassTheme
{
	/** The original Braun-derived palette, with no outline. */
	CLASSIC("Classic", Palette.WARM_BLACK, Palette.SNOW_WHITE, Palette.PAPER, null, Palette.AMBER),

	/**
	 * Old School RuneScape interface colours:
	 * - surface #0F0C08: near-black warm brown, the lightest brown that still
	 *   clears 4.5:1 (4.63). The wiki's darkest, @ebony-brown #1B1612, gives 4.27.
	 * - letters #FFFF00: the game's chat yellow.
	 * - ticks #B79D7E: OSRS Wiki dark-mode @kharid-sand.
	 * - outline #736559: OSRS Wiki dark-mode @taupe-brown, which matches the
	 *   in-game chat-button bevel (#776754, sampled from a screenshot).
	 * - caret #FF981F: the game's title orange. It is too light for text
	 *   (about 1.6:1), so it is only used for the caret line.
	 */
	STONE("Stone", new Color(0x0F0C08), new Color(0xFFFF00), new Color(0xB79D7E), new Color(0x736559), new Color(0xFF981F));

	private final String label;
	private final Color surface;
	private final Color letters;
	private final Color ticks;
	private final Color outline;
	private final Color caret;

	CompassTheme(String label, Color surface, Color letters, Color ticks, Color outline, Color caret)
	{
		this.label = label;
		this.surface = surface;
		this.letters = letters;
		this.ticks = ticks;
		this.outline = outline;
		this.caret = caret;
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

	/** The 1px border colour, or null when the theme draws none. */
	Color outline()
	{
		return outline;
	}

	Color caret()
	{
		return caret;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
