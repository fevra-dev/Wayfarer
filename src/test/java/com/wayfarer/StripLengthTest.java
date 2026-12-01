package com.wayfarer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class StripLengthTest
{
	@Test
	public void longswordKeepsTheOriginalWidthRule()
	{
		// 40% of the view, clamped to 190..480. The floor was 240 until the
		// smallest window needed Longsword shorter than that (2026-11-28).
		assertEquals(400, StripLength.LONGSWORD.width(1000));
		assertEquals(190, StripLength.LONGSWORD.width(300));
		assertEquals(480, StripLength.LONGSWORD.width(3000));
	}

	/**
	 * On-screen length, sized as the overlay sizes it: against the view the
	 * room allows, then the drawn width times UI size, times the fit.
	 */
	private static double shown(StripLength length, int view, double scale, int room)
	{
		int sized = StripLength.viewFor(view, room);
		return length.width(sized, scale) * scale * length.fit(sized, scale, room);
	}

	@Test
	public void allFourStayDistinctInTheSmallestWindow()
	{
		// In the smallest resizable window Longsword and Godsword drew at
		// 256 and 268px, Longsword's share alone nearly filling the 268px
		// beside the minimap (seen in-game, 2026-11-28). Sizing every length
		// against the room keeps each a clear step longer than the last.
		int view = 640;
		int room = 268;
		for (double scale : new double[]{0.5, 0.8, 1.0, 1.25, 1.5, 2.0})
		{
			StripLength[] all = StripLength.values();
			for (int i = 1; i < all.length; i++)
			{
				double longer = shown(all[i], view, scale, room);
				double shorter = shown(all[i - 1], view, scale, room);
				assertTrue(all[i] + " " + longer + " vs " + all[i - 1] + " " + shorter + " at " + scale + "x",
					longer >= shorter * 1.08);
			}
		}
	}

	@Test
	public void lengthGrowsWithUiSizeUpTo125ThenHolds()
	{
		int room = 10_000;
		// Drawn width, before UI size scales it: the preset's own up to 125%...
		assertEquals(400, StripLength.LONGSWORD.width(1000, 0.5));
		assertEquals(400, StripLength.LONGSWORD.width(1000, 1.25));
		// ...past which only letters, dots and icons keep growing: 400 * 1.25 / 2.
		assertEquals(250, StripLength.LONGSWORD.width(1000, 2.0));
		assertEquals(shown(StripLength.GODSWORD, 1183, 1.25, room), shown(StripLength.GODSWORD, 1183, 2.0, room), 2.0);
	}

	@Test
	public void lengthsStayDistinctAtEveryUiSize()
	{
		// Cutting every length to one ceiling made Longsword and Godsword
		// identical at 200% (seen in-game, 2026-11-28). Where the minimap
		// leaves too little room, the longer ones may meet at its edge: that
		// trade was chosen so UI size keeps working there (see below).
		for (int view : new int[]{640, 765, 1000, 1183, 1600, 2560})
		{
			for (double scale : new double[]{0.5, 1.0, 1.25, 1.5, 2.0})
			{
				for (int room : new int[]{10_000})
				{
					StripLength[] all = StripLength.values();
					for (int i = 1; i < all.length; i++)
					{
						assertTrue(all[i] + " vs " + all[i - 1] + " at " + scale + "x in " + view + "px, room " + room,
							shown(all[i], view, scale, room) > shown(all[i - 1], view, scale, room));
					}
				}
			}
		}
	}

	@Test
	public void neverLongerThanTheRoomBesideTheMinimap()
	{
		// A small window: the minimap is a fixed size, so a share of the view
		// ran the strip into the orbs (seen in-game, 2026-11-28).
		for (StripLength length : StripLength.values())
		{
			for (double scale : new double[]{0.5, 1.0, 1.25, 2.0})
			{
				for (int room : new int[]{300, 420, 600})
				{
					assertTrue(length + " at " + scale + "x, room " + room, shown(length, 765, scale, room) <= room);
				}
			}
		}
	}

	@Test
	public void aStripTooBigForTheRoomShrinksWholeNotJustShorter()
	{
		// Shortening the strip but not its letters crammed Dagger and
		// Scimitar at 200% in a small window (seen in-game, 2026-11-28). The
		// fit scales the whole strip, so its drawn width -- its proportions --
		// is the same whatever the room; only the overall size changes.
		assertEquals(1.0, StripLength.GODSWORD.fit(1183, 2.0, 10_000), 0.0);
		double fit = StripLength.GODSWORD.fit(640, 2.0, 268);
		assertTrue("fit " + fit, fit > 0.5 && fit < 0.7);
		assertEquals(268, StripLength.GODSWORD.width(640) * 1.25 * fit, 0.001);
	}

	@Test
	public void uiSizeGrowsALengthThatFitsEvenInASmallWindow()
	{
		// Fitting every length to Godsword froze Dagger and Scimitar from
		// 80% to 125% in the smallest window, Godsword already filling the
		// room there (seen in-game, 2026-11-28). A length shrinks only when
		// it does not fit itself.
		int view = 640;
		int room = 268;
		double previous = 0;
		for (double scale : new double[]{0.8, 1.0, 1.25})
		{
			double shown = shown(StripLength.DAGGER, view, scale, room);
			assertTrue("Dagger at " + scale + "x is " + shown + ", was " + previous, shown > previous);
			previous = shown;
		}
		assertEquals(1.0, StripLength.DAGGER.fit(view, 1.25, room), 0.0);
	}

	@Test
	public void presetsRunShortestToLongest()
	{
		for (int view : new int[]{500, 1000, 1600, 2560})
		{
			StripLength[] all = StripLength.values();
			for (int i = 1; i < all.length; i++)
			{
				assertTrue(all[i] + " should be at least as long as " + all[i - 1] + " at " + view + "px",
					all[i].width(view) >= all[i - 1].width(view));
			}
		}
	}

	/**
	 * Pointed's rings need the strip at least as wide as it is tall
	 * (StripShape.inset). Exhaust every reachable size: each preset at every
	 * UI size from 50% to 200% against every view width, and every marker
	 * and icon size from 50% to 200% with each lane on or off. Today the
	 * margin is one pixel: 75 wide against 74 high.
	 */
	@Test
	public void theNarrowestStripIsNoNarrowerThanTheTallest()
	{
		int narrowest = Integer.MAX_VALUE;
		for (StripLength length : StripLength.values())
		{
			for (int ui = 50; ui <= 200; ui++)
			{
				for (int view = 0; view <= 4000; view++)
				{
					narrowest = Math.min(narrowest, length.width(view, ui / 100.0));
				}
			}
		}
		int tallest = 0;
		for (int marker = 50; marker <= 200; marker++)
		{
			for (int icon = 50; icon <= 200; icon++)
			{
				for (int lanes = 0; lanes < 4; lanes++)
				{
					tallest = Math.max(tallest, WayfarerOverlay.stripHeight((lanes & 1) != 0, (lanes & 2) != 0, marker / 100.0, icon / 100.0));
				}
			}
		}
		assertTrue("narrowest " + narrowest + " < tallest " + tallest, narrowest >= tallest);
		assertEquals(75, narrowest);
		assertEquals(74, tallest);
	}
}
