package com.wayfarer;

import java.awt.Color;

/**
 * Which colour another player's marker gets, if any. Friends have their own
 * toggle, so turning Players off and Friends on gives a friends-only view;
 * turning Friends off draws a friend as an ordinary player rather than
 * hiding them. PvP hiding is decided before this (PvpAreas) and covers both.
 */
final class PlayerMarkers
{
	private PlayerMarkers()
	{
	}

	/** @return the marker colour, or null for no marker */
	static Color colorFor(boolean friend, boolean showPlayers, boolean showFriends, Color playerColor, Color friendColor)
	{
		if (friend && showFriends)
		{
			return friendColor;
		}
		return showPlayers ? playerColor : null;
	}
}
