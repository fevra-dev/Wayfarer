package com.wayfarer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import net.runelite.api.WorldType;
import org.junit.Test;

/**
 * Every bug this plugin has fixed, restated as a property over the whole
 * input range rather than the one case that was seen. Where a range is
 * finite (settings are whole percents, yaw is 0-16383) the loop covers all
 * of it, which makes the test a proof for that range. Where it is not (real
 * numbers), the grid is stated in the test and the claim is "held on every
 * point of this grid", not "always".
 *
 * Bugs fixed elsewhere and covered in their own class:
 * - outline spilled past the fill (3d68b50): StripShapeTest.ringsStayInsideTheFillAndApart
 * - missing or thin borders, rollers past the shape (review 2026-11-30): StripShapeTest
 * - Wayfarer's default opacity drifting from the config (review 2026-11-30): CompassThemeTest
 * - Pointed tips need width >= height (review 2026-11-30): StripLengthTest
 *
 * Bugs with no property here, and why:
 * - Hitsplats drew over the strip (f251a52): paint order is decided by the
 *   client's render hooks, which no unit test runs. Checked in-game.
 * - Markers while the minimap is hidden or locked (d5f34a8), crowds of one
 *   colour drawing one dot (03e1030), a placed strip resizing as it is
 *   dragged (LESSONS 2026-11-28 #5): each reads live client state inside the
 *   overlay. Pulling them out to test them is possible; not done yet.
 */
public class BugPropertiesTest
{
	private static final int MIN_PERCENT = 50;
	private static final int MAX_PERCENT = 200;

	private static double shown(StripLength length, int view, double scale, int room)
	{
		int sized = StripLength.viewFor(view, room);
		return length.width(sized, scale) * scale * length.fit(sized, scale, room);
	}

	/**
	 * ab411f1 / LESSONS 2026-11-28 #1: one ceiling for every length made
	 * Longsword and Godsword identical at 200%. With room to spare, every
	 * length is strictly longer than the one before, at every whole UI size
	 * and every view width from 0 to 4000px.
	 */
	@Test
	public void withRoomToSpareEachLengthIsLongerThanTheLast()
	{
		int room = 100_000;
		StripLength[] all = StripLength.values();
		for (int view = 0; view <= 4000; view++)
		{
			for (int ui = MIN_PERCENT; ui <= MAX_PERCENT; ui++)
			{
				double scale = ui / 100.0;
				for (int i = 1; i < all.length; i++)
				{
					double longer = shown(all[i], view, scale, room);
					double shorter = shown(all[i - 1], view, scale, room);
					if (longer <= shorter)
					{
						throw new AssertionError(all[i] + " " + longer + " <= " + all[i - 1] + " " + shorter + " at view " + view + ", " + ui + "%");
					}
				}
			}
		}
	}

	/**
	 * LESSONS 2026-11-28 #2: in a small window the strip ran into the orbs.
	 * No length is ever drawn longer than the room beside the minimap.
	 * Grid: views 300-3000 and rooms 160-2000 in 7px steps, every whole UI size.
	 */
	@Test
	public void neverLongerThanTheRoom()
	{
		for (StripLength length : StripLength.values())
		{
			for (int view = 300; view <= 3000; view += 7)
			{
				for (int room = 160; room <= 2000; room += 7)
				{
					for (int ui = MIN_PERCENT; ui <= MAX_PERCENT; ui++)
					{
						double s = shown(length, view, ui / 100.0, room);
						if (s > room + 1e-9)
						{
							throw new AssertionError(length + " " + s + " > room " + room + " at view " + view + ", " + ui + "%");
						}
					}
				}
			}
		}
	}

	/**
	 * LESSONS 2026-11-28 #4: fitting every length to Godsword froze UI size
	 * between 80% and 125% in small windows. Wherever a length fits at two
	 * neighbouring UI sizes up to 125%, the larger one draws it longer.
	 * Grid: views 300-3000 in 3px steps, rooms 160-1600 in 9px steps.
	 */
	@Test
	public void uiSizeAlwaysGrowsAStripThatFits()
	{
		for (StripLength length : StripLength.values())
		{
			for (int view = 300; view <= 3000; view += 3)
			{
				for (int room = 160; room <= 1600; room += 9)
				{
					int sized = StripLength.viewFor(view, room);
					for (int ui = MIN_PERCENT; ui < 125; ui++)
					{
						double a = ui / 100.0;
						double b = (ui + 1) / 100.0;
						if (length.fit(sized, a, room) == 1.0 && length.fit(sized, b, room) == 1.0
							&& shown(length, view, b, room) <= shown(length, view, a, room))
						{
							throw new AssertionError(length + " did not grow from " + ui + "% at view " + view + ", room " + room);
						}
					}
				}
			}
		}
	}

	/**
	 * b33aba7: other players were marked in PvP areas. Inside the Wilderness
	 * or any PvP area they are hidden whatever the world. On a world, hiding
	 * is "any of its types hides": checked for every single type and every
	 * pair of types, both flags off.
	 */
	@Test
	public void pvpHidingIsAnyTypeHides()
	{
		List<WorldType> types = new ArrayList<>(EnumSet.allOf(WorldType.class));
		assertTrue(PvpAreas.hidesPlayers(true, false, Collections.<WorldType>emptySet()));
		assertTrue(PvpAreas.hidesPlayers(false, true, null));
		for (WorldType a : types)
		{
			assertTrue(a + " in the Wilderness", PvpAreas.hidesPlayers(true, false, EnumSet.of(a)));
			assertTrue(a + " in a PvP area", PvpAreas.hidesPlayers(false, true, EnumSet.of(a)));
			boolean hidesA = PvpAreas.hidesPlayers(false, false, EnumSet.of(a));
			for (WorldType b : types)
			{
				boolean hidesB = PvpAreas.hidesPlayers(false, false, EnumSet.of(b));
				assertEquals(a + "+" + b, hidesA || hidesB, PvpAreas.hidesPlayers(false, false, EnumSet.of(a, b)));
			}
		}
		// And the worlds the fix was for.
		for (WorldType pvp : new WorldType[]{WorldType.PVP, WorldType.DEADMAN, WorldType.PVP_ARENA, WorldType.LAST_MAN_STANDING})
		{
			assertTrue(pvp.toString(), PvpAreas.hidesPlayers(false, false, EnumSet.of(pvp)));
		}
	}

	/**
	 * 7d11570 and 3b04bfd: a friend is drawn as a friend, groups fall through
	 * when switched off, and Players off with a group on shows only that
	 * group. Every combination of the four memberships and five toggles (512)
	 * against the rule written out separately: the most specific group the
	 * player is in and is shown, else Players if shown, else nothing.
	 */
	@Test
	public void aPlayerIsDrawnAsTheirMostSpecificShownGroup()
	{
		PlayerMarkers.Kind[] priority = {PlayerMarkers.Kind.FRIEND, PlayerMarkers.Kind.CLAN, PlayerMarkers.Kind.CHAT, PlayerMarkers.Kind.TEAM};
		for (int member = 0; member < 16; member++)
		{
			for (int toggles = 0; toggles < 32; toggles++)
			{
				Set<PlayerMarkers.Kind> shown = EnumSet.noneOf(PlayerMarkers.Kind.class);
				for (PlayerMarkers.Kind k : PlayerMarkers.Kind.values())
				{
					if ((toggles & (1 << k.ordinal())) != 0)
					{
						shown.add(k);
					}
				}
				boolean friend = (member & 1) != 0;
				boolean clan = (member & 2) != 0;
				boolean chat = (member & 4) != 0;
				boolean team = (member & 8) != 0;
				boolean[] in = {friend, clan, chat, team};
				PlayerMarkers.Kind expected = shown.contains(PlayerMarkers.Kind.PLAYER) ? PlayerMarkers.Kind.PLAYER : null;
				for (int i = priority.length - 1; i >= 0; i--)
				{
					if (in[i] && shown.contains(priority[i]))
					{
						expected = priority[i];
					}
				}
				assertEquals("member " + member + " shown " + shown, expected, PlayerMarkers.kindOf(friend, clan, chat, team, shown));
			}
		}
	}

	/** 3b04bfd: no team cape is team 0, and two players without one are not a team. */
	@Test
	public void sameTeamNeedsTheSameRealCape()
	{
		for (int mine = -60; mine <= 60; mine++)
		{
			for (int theirs = -60; theirs <= 60; theirs++)
			{
				assertEquals(mine + " vs " + theirs, mine != 0 && mine == theirs, PlayerMarkers.sameTeam(mine, theirs));
			}
		}
	}

	/**
	 * 7615331: someone running through you slid the long way round the strip.
	 * A bearing is snapped when the short way is over 90 degrees, and eased
	 * otherwise; easing always moves the short way, never past the target and
	 * never faster than the cap. Grid: shown and target every half degree
	 * (518,400 pairs), at a 60fps frame and a stalled 0.1s frame.
	 */
	@Test
	public void easingNeverTakesTheLongWayOrOvershoots()
	{
		double tau = 0.35;
		double maxSpeed = 60.0;
		for (double dt : new double[]{1 / 60.0, 0.1})
		{
			for (int s2 = 0; s2 < 720; s2++)
			{
				double shown = s2 / 2.0;
				for (int t2 = 0; t2 < 720; t2++)
				{
					double target = t2 / 2.0;
					double want = CompassMath.signedDeltaDegrees(target, shown);
					assertEquals(Math.abs(want) > 90.0, CompassMath.isFlip(shown, target, 90.0));
					double next = CompassMath.smoothBearing(shown, target, dt, tau, maxSpeed);
					double moved = CompassMath.signedDeltaDegrees(next, shown);
					String at = "shown " + shown + " target " + target + " dt " + dt;
					assertTrue(at + " moved the long way: " + moved, moved * want >= 0);
					assertTrue(at + " overshot: " + moved + " of " + want, Math.abs(moved) <= Math.abs(want) + 1e-9);
					assertTrue(at + " too fast: " + moved, Math.abs(moved) <= maxSpeed * dt + 1e-9);
				}
			}
		}
	}

	/**
	 * 0a8f138 and 9666f03: dots faded with distance and when near, so white
	 * read grey and a friend's green went pale. 01f0de6: zoom changed a dot's
	 * size and height. ec43516 removed range following zoom. Now only the
	 * strip ends and the fade-in lower alpha; zoom never moves a dot, and
	 * changes its size only with Shrink when zoomed out. Grid: distance in
	 * hundredths, zoom from -0.5 to 1.5 in twentieths (outside 0..1 too),
	 * every whole marker size, every combination of the three settings.
	 */
	@Test
	public void distanceAndZoomNeverDimADotAndZoomNeverMovesIt()
	{
		for (int ms = MIN_PERCENT; ms <= MAX_PERCENT; ms++)
		{
			double scale = ms / 100.0;
			for (int flags = 0; flags < 8; flags++)
			{
				boolean byHeight = (flags & 1) != 0;
				boolean bySize = (flags & 2) != 0;
				boolean shrink = (flags & 4) != 0;
				for (int d = 0; d <= 100; d++)
				{
					double dist = d / 100.0;
					int[] still = WayfarerOverlay.markerLook(dist, 1.0, 1.0, 1.0, 255, byHeight, bySize, shrink, scale);
					assertEquals("solid at distance " + dist, 255, still[2]);
					for (int z = -10; z <= 30; z++)
					{
						double zoom = z / 20.0;
						int[] look = WayfarerOverlay.markerLook(dist, zoom, 1.0, 1.0, 255, byHeight, bySize, shrink, scale);
						String at = ms + "% flags " + flags + " dist " + dist + " zoom " + zoom;
						assertEquals(at + " alpha", 255, look[2]);
						assertEquals(at + " height", still[0], look[0]);
						if (!shrink)
						{
							assertEquals(at + " size", still[1], look[1]);
						}
					}
				}
			}
		}
	}

	/**
	 * Review 2026-11-30, finding 1: a RuneLite profile switch overwrote the
	 * new profile's opacity. For every saved previous theme (including none
	 * and unreadable ones), every theme and every opacity 0-100: the result
	 * is either the opacity as it was or the new theme's default; an opacity
	 * the player moved is never changed; and switching A to B and back with
	 * an untouched slider ends where it began.
	 */
	@Test
	public void themeChangesMoveOnlyAnUntouchedSlider()
	{
		List<String> previous = new ArrayList<>();
		previous.add(null);
		previous.add("");
		previous.add("CLASSIC");
		for (CompassTheme t : CompassTheme.values())
		{
			previous.add(t.name());
		}
		for (String prev : previous)
		{
			CompassTheme was = CompassTheme.WAYFARER;
			for (CompassTheme t : CompassTheme.values())
			{
				if (t.name().equals(prev))
				{
					was = t;
				}
			}
			for (CompassTheme next : CompassTheme.values())
			{
				for (int opacity = 0; opacity <= 100; opacity++)
				{
					int after = CompassTheme.opacityAfterThemeChange(prev, next, opacity);
					String at = prev + " -> " + next + " at " + opacity;
					assertTrue(at, after == opacity || after == next.defaultOpacity());
					if (opacity != was.defaultOpacity())
					{
						assertEquals(at + " moved a tuned slider", opacity, after);
					}
				}
				int there = CompassTheme.opacityAfterThemeChange(was.name(), next, was.defaultOpacity());
				int back = CompassTheme.opacityAfterThemeChange(next.name(), was, there);
				assertEquals(was + " -> " + next + " -> back", was.defaultOpacity(), back);
			}
		}
	}

	/**
	 * 8f51c91: lanes collapse when unused. With nothing on the strip is the
	 * label band alone; turning a lane on never makes it shorter; a larger
	 * marker or icon size never makes it shorter; and each size setting does
	 * something (LESSONS 2026-11-28 #4): 200% is taller than 50%. Every whole size.
	 */
	@Test
	public void lanesOnlyEverAddHeight()
	{
		int labels = WayfarerOverlay.stripHeight(false, false, 1.0, 1.0);
		assertTrue("Marker size does nothing", WayfarerOverlay.stripHeight(true, false, 2.0, 1.0) > WayfarerOverlay.stripHeight(true, false, 0.5, 1.0));
		assertTrue("Icon size does nothing", WayfarerOverlay.stripHeight(false, true, 1.0, 2.0) > WayfarerOverlay.stripHeight(false, true, 1.0, 0.5));
		for (int m = MIN_PERCENT; m <= MAX_PERCENT; m++)
		{
			for (int i = MIN_PERCENT; i <= MAX_PERCENT; i++)
			{
				double ms = m / 100.0;
				double is = i / 100.0;
				assertEquals(labels, WayfarerOverlay.stripHeight(false, false, ms, is));
				int markers = WayfarerOverlay.stripHeight(true, false, ms, is);
				int icons = WayfarerOverlay.stripHeight(false, true, ms, is);
				int both = WayfarerOverlay.stripHeight(true, true, ms, is);
				assertTrue(markers > labels && icons > labels && both > markers && both > icons);
				if (m > MIN_PERCENT)
				{
					assertTrue(both >= WayfarerOverlay.stripHeight(true, true, (m - 1) / 100.0, is));
				}
				if (i > MIN_PERCENT)
				{
					assertTrue(both >= WayfarerOverlay.stripHeight(true, true, ms, (i - 1) / 100.0));
				}
			}
		}
	}

	/**
	 * 9e55514: dots sat on top of map icons; icons got their own lane. No
	 * dot, with its 1px shadow, leaves the marker lane, at any distance, zoom,
	 * marker size or setting combination: so none reaches an icon (which
	 * start a row lower) or, with icons off, the game below the strip. The
	 * second half failed when first written: 3,944 combinations at Marker
	 * size 50-54% with Distance as size put a shadow 1px under the strip.
	 */
	@Test
	public void noDotReachesTheIconLane()
	{
		for (int ms = MIN_PERCENT; ms <= MAX_PERCENT; ms++)
		{
			double scale = ms / 100.0;
			// The icon lane starts one pixel under the marker lane's bottom.
			int laneBottom = WayfarerOverlay.stripHeight(true, false, scale, 1.0);
			for (int flags = 0; flags < 8; flags++)
			{
				for (int d = 0; d <= 100; d++)
				{
					for (int z = 0; z <= 20; z++)
					{
						int[] look = WayfarerOverlay.markerLook(d / 100.0, z / 20.0, 1, 1, 255,
							(flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, scale);
						// fillOval(y - size/2, size) plus the shadow 1px lower.
						int bottom = look[0] - look[1] / 2 + look[1] + 1;
						assertTrue(ms + "% flags " + flags + " dist " + d + ": dot bottom " + bottom + " > lane " + laneBottom,
							bottom <= laneBottom);
					}
				}
			}
		}
	}
}
