package com.wayfarer;

import java.util.Set;

/**
 * Which group another player's marker belongs to, if any. Each group has its
 * own toggle. A player in a group that is switched off falls through to the
 * next group they belong to, ending at Players; so Players off with Friends on
 * gives a friends-only view, and Friends off draws a friend as whatever else
 * they are. PvP hiding is decided before this (PvpAreas) and covers every group.
 */
final class PlayerMarkers
{
	/** In draw order, least specific first: a friend is drawn over a stranger. */
	enum Kind
	{
		PLAYER, TEAM, CHAT, CLAN, FRIEND
	}

	private PlayerMarkers()
	{
	}

	/**
	 * @param clan in your clan
	 * @param chat in the chat channel you're in
	 * @param sameTeam wearing the same team cape as you (see sameTeam)
	 * @return the group to draw them as, or null for no marker
	 */
	static Kind kindOf(boolean friend, boolean clan, boolean chat, boolean sameTeam, Set<Kind> shown)
	{
		if (friend && shown.contains(Kind.FRIEND))
		{
			return Kind.FRIEND;
		}
		if (clan && shown.contains(Kind.CLAN))
		{
			return Kind.CLAN;
		}
		if (chat && shown.contains(Kind.CHAT))
		{
			return Kind.CHAT;
		}
		if (sameTeam && shown.contains(Kind.TEAM))
		{
			return Kind.TEAM;
		}
		return shown.contains(Kind.PLAYER) ? Kind.PLAYER : null;
	}

	/** Player.getTeam() is 0 without a team cape, so only a matching nonzero team counts. */
	static boolean sameTeam(int mine, int theirs)
	{
		return mine != 0 && mine == theirs;
	}
}
