package com.wayfarer;

import static com.wayfarer.PlayerMarkers.Kind.CHAT;
import static com.wayfarer.PlayerMarkers.Kind.CLAN;
import static com.wayfarer.PlayerMarkers.Kind.FRIEND;
import static com.wayfarer.PlayerMarkers.Kind.PLAYER;
import static com.wayfarer.PlayerMarkers.Kind.TEAM;
import static com.wayfarer.PlayerMarkers.kindOf;
import static com.wayfarer.PlayerMarkers.sameTeam;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.EnumSet;
import java.util.Set;
import org.junit.Test;

public class PlayerMarkersTest
{
	private static final Set<PlayerMarkers.Kind> ALL = EnumSet.allOf(PlayerMarkers.Kind.class);
	private static final Set<PlayerMarkers.Kind> NONE = EnumSet.noneOf(PlayerMarkers.Kind.class);

	@Test
	public void aStrangerIsAPlayer()
	{
		assertEquals(PLAYER, kindOf(false, false, false, false, ALL));
	}

	/** Friend, then clan, then chat channel, then team cape. */
	@Test
	public void theClosestTieWins()
	{
		assertEquals(FRIEND, kindOf(true, true, true, true, ALL));
		assertEquals(CLAN, kindOf(false, true, true, true, ALL));
		assertEquals(CHAT, kindOf(false, false, true, true, ALL));
		assertEquals(TEAM, kindOf(false, false, false, true, ALL));
	}

	/** A group switched off falls through to the next one, never to nothing while Players is on. */
	@Test
	public void aGroupSwitchedOffFallsThrough()
	{
		assertEquals(CLAN, kindOf(true, true, true, false, EnumSet.of(CLAN, PLAYER)));
		assertEquals(CHAT, kindOf(true, true, true, false, EnumSet.of(CHAT, PLAYER)));
		assertEquals(TEAM, kindOf(true, true, true, true, EnumSet.of(TEAM, PLAYER)));
		assertEquals(PLAYER, kindOf(true, true, true, true, EnumSet.of(PLAYER)));
	}

	/** Players off: only the groups still on are shown, e.g. a friends-only view. */
	@Test
	public void groupsShowWithPlayersOff()
	{
		assertEquals(FRIEND, kindOf(true, false, false, false, EnumSet.of(FRIEND)));
		assertEquals(CLAN, kindOf(false, true, false, false, EnumSet.of(CLAN)));
		assertEquals(CHAT, kindOf(false, false, true, false, EnumSet.of(CHAT)));
		assertEquals(TEAM, kindOf(false, false, false, true, EnumSet.of(TEAM)));
		assertNull(kindOf(false, false, false, false, EnumSet.of(FRIEND, CLAN, CHAT, TEAM)));
	}

	@Test
	public void everythingOffDrawsNobody()
	{
		assertNull(kindOf(true, true, true, true, NONE));
	}

	/** Team 0 means no team cape, so two players without one are not a team. */
	@Test
	public void sameTeamNeedsAMatchingCape()
	{
		assertTrue(sameTeam(7, 7));
		assertFalse(sameTeam(7, 8));
		assertFalse(sameTeam(0, 0));
		assertFalse(sameTeam(0, 7));
	}
}
