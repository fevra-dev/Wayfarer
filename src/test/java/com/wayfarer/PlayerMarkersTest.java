package com.wayfarer;

import static com.wayfarer.PlayerMarkers.colorFor;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import java.awt.Color;
import org.junit.Test;

public class PlayerMarkersTest
{
	private static final Color PLAYER = Color.WHITE;
	private static final Color FRIEND = Color.GREEN;

	@Test
	public void aFriendGetsTheFriendColourInsteadOfThePlayerColour()
	{
		assertSame(FRIEND, colorFor(true, true, true, PLAYER, FRIEND));
	}

	@Test
	public void aStrangerGetsThePlayerColour()
	{
		assertSame(PLAYER, colorFor(false, true, true, PLAYER, FRIEND));
		assertSame(PLAYER, colorFor(false, true, false, PLAYER, FRIEND));
	}

	/** Players off, Friends on: a friends-only view. */
	@Test
	public void friendsShowWithPlayersOff()
	{
		assertSame(FRIEND, colorFor(true, false, true, PLAYER, FRIEND));
		assertNull(colorFor(false, false, true, PLAYER, FRIEND));
	}

	/** Friends off: a friend is just another player, not hidden. */
	@Test
	public void friendsOffDrawsFriendsAsPlayers()
	{
		assertSame(PLAYER, colorFor(true, true, false, PLAYER, FRIEND));
	}

	@Test
	public void bothOffDrawsNobody()
	{
		assertNull(colorFor(true, false, false, PLAYER, FRIEND));
		assertNull(colorFor(false, false, false, PLAYER, FRIEND));
	}
}
