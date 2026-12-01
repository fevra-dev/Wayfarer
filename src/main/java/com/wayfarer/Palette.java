package com.wayfarer;

import java.awt.Color;

/**
 * The Wayfarer theme's colours and the default marker colours. The OSRS
 * themes (Gielinor, Stone, Scroll) carry their own colours in CompassTheme.
 * Braun-derived warm neutrals (Rams: color as function, one accent per view)
 * chosen to sit inside RuneScape's parchment-and-gold aesthetic rather than
 * fight it.
 *
 * Rules for the Wayfarer theme:
 * - One accent: AMBER, and it means exactly one thing — "where you are
 *   pointing" (the compass caret). Nothing else may be amber. Each other
 *   theme likewise has one caret colour of its own.
 * - Ticks are aged paper, never pure white: pure #FFFFFF reads as UI
 *   chrome laid over the scene; paper reads as part of the world. Labels
 *   use SNOW_WHITE (still not pure white), which keeps 4.5:1 over bright
 *   scenery down to a 54% strip where PAPER needs 65% (contrast-sweep).
 * - Surfaces are warm black, never pure black or cool gray.
 * - Marker colours copy the minimap's own dots (the MINIMAP_ colours),
 *   so the strip reads like the minimap. Monsters are the one exception:
 *   the game draws every NPC yellow, and SIGNAL_ORANGE marks the ones you
 *   can attack. These are defaults; players can recolour any marker.
 */
final class Palette
{
	/** Aged paper — ticks and cardinal letters. */
	static final Color PAPER = new Color(0xD4, 0xCC, 0xBC);

	/** Warm black — the strip surface. */
	static final Color WARM_BLACK = new Color(0x0A, 0x09, 0x07);

	/** The single accent: dial-illumination amber. Pointing only. */
	static final Color AMBER = new Color(0xE8, 0xA0, 0x20);

	/** Braun snow white — the Wayfarer theme's letters (see the rules above). */
	static final Color SNOW_WHITE = new Color(0xF5, 0xF2, 0xED);

	/**
	 * Marker for attackable NPCs (combat level &gt; 0). Our own colour, since
	 * the minimap draws every NPC yellow. Signal orange: the warning colour,
	 * one step short of alarm red, and far enough round the hue wheel from
	 * AMBER (~22 vs ~38 degrees) that the pointing accent stays unique.
	 */
	static final Color SIGNAL_ORANGE = new Color(0xE8, 0x70, 0x2A);

	// The minimap's own dot colours. Each game dot is a 4x4 sprite shaded
	// like a lit ball over a 1px black shadow; these are its lit face, read
	// from the wiki's sprite images (2026-11-30) unless noted.

	/** Ground items. Sprite face #FE0C0C (highlight #FF3434, shade #CE0000). */
	static final Color MINIMAP_RED = new Color(0xFE, 0x0C, 0x0C);

	/** Other players. Sprite face #FEFEFE. */
	static final Color MINIMAP_WHITE = new Color(0xFE, 0xFE, 0xFE);

	/**
	 * Friends. No wiki sprite was reachable; sampled from an in-game
	 * screenshot instead, where a player dot read exactly #FFFFFF as a check.
	 */
	static final Color MINIMAP_GREEN = new Color(0x00, 0xFF, 0x00);

	/**
	 * Chat-channel members, and here clan members too. The sprite is named
	 * "clan marker" because it predates 2021, when the friends chat was still
	 * called clan chat. The minimap now draws clan members orange
	 * [documented, OSRS wiki], which would read as a monster here.
	 */
	static final Color MINIMAP_PURPLE = new Color(0xAA, 0x00, 0xBE);

	/** Players wearing your team cape. Sprite face #136EF7. */
	static final Color MINIMAP_BLUE = new Color(0x13, 0x6E, 0xF7);

	/** NPCs you can't attack. Sprite face #FCFC02. */
	static final Color MINIMAP_YELLOW = new Color(0xFC, 0xFC, 0x02);

	/** The dots' shadow, as the game draws it (#000001). */
	static final Color MINIMAP_SHADOW = new Color(0x00, 0x00, 0x01);

	private Palette()
	{
	}

	static Color withAlpha(Color base, int alpha)
	{
		return new Color(base.getRed(), base.getGreen(), base.getBlue(), alpha);
	}
}
