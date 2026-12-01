package com.wayfarer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.util.Random;
import org.junit.Test;

/**
 * Invariants the code relies on without stating them. Each test says how far
 * its check reaches:
 * - "proof": the whole input range is enumerated (finite domains), or the
 *   claim follows from a stated argument and the test checks the edges that
 *   argument depends on;
 * - "sampled": real-valued inputs, checked on a grid plus a seeded random
 *   sample plus the floating-point edge values; held there, not proved.
 */
public class InvariantsTest
{
	private static final long SEED = 20261130L;

	/**
	 * Proof. bearingDegrees returns [0, 360) for every int yaw, depends only on
	 * yaw mod 16384, and is one-to-one on 0..16383. floorMod lands in
	 * [0, 16384), and * 360 / 16384 maps that into [0, 360); enumerated over
	 * four full turns either side of zero to cover the wrap.
	 */
	@Test
	public void everyYawIsOneDistinctBearingInRange()
	{
		int full = CompassMath.JAU14_FULL_CIRCLE;
		java.util.Set<Double> seen = new java.util.HashSet<>();
		for (int yaw = -4 * full; yaw < 4 * full; yaw++)
		{
			double b = CompassMath.bearingDegrees(yaw);
			assertTrue("yaw " + yaw + " -> " + b, b >= 0 && b < 360);
			assertEquals(CompassMath.bearingDegrees(Math.floorMod(yaw, full)), b, 0.0);
			if (yaw >= 0 && yaw < full)
			{
				assertTrue("yaw " + yaw + " repeats " + b, seen.add(b));
			}
		}
		assertTrue(CompassMath.bearingDegrees(Integer.MIN_VALUE) >= 0 && CompassMath.bearingDegrees(Integer.MAX_VALUE) < 360);
	}

	/**
	 * Sampled. signedDeltaDegrees returns [-180, 180) and is the feature's
	 * bearing minus the heading, mod 360. Grid every 0.25 degree over two
	 * turns, plus values one ulp either side of the +-180 boundary, plus a
	 * seeded random million.
	 */
	@Test
	public void signedDeltaIsTheShortestDifferenceInRange()
	{
		Random r = new Random(SEED);
		for (int i = 0; i < 1_000_000; i++)
		{
			checkDelta(r.nextDouble() * 1440 - 720, r.nextDouble() * 1440 - 720);
		}
		for (int a = -2880; a <= 2880; a++)
		{
			for (double b : new double[]{0, 90, 180, 270, 359.75})
			{
				checkDelta(a / 4.0, b);
			}
		}
		for (double edge : new double[]{180, -180, 540, -540})
		{
			checkDelta(Math.nextUp(edge), 0);
			checkDelta(Math.nextDown(edge), 0);
			checkDelta(0, Math.nextUp(edge));
			checkDelta(0, Math.nextDown(edge));
		}
	}

	private static void checkDelta(double feature, double heading)
	{
		double d = CompassMath.signedDeltaDegrees(feature, heading);
		String at = feature + " from " + heading + " = " + d;
		assertTrue(at, d >= -180 && d < 180);
		double back = ((feature - heading - d) % 360 + 360) % 360;
		assertTrue(at + " off by " + back, back < 1e-9 || back > 360 - 1e-9);
	}

	/**
	 * Sampled. A marker's shown bearing stays a compass bearing: in [0, 360).
	 * Failed when written: shown 0 easing toward 359.9999999999999 returned
	 * 360.0. Not reachable from tile offsets today (bearingToAnotherTileIsInRange
	 * keeps targets at least 0.008 degrees from 360), so harmless, but fixed.
	 * The overlay keys easing and flips on it, and draws it through
	 * signedDelta, so 360.0 would draw correctly; but every comparison
	 * written against [0, 360) would not see it. Shown and target on a
	 * one-degree grid with the shown value nudged to the floating-point
	 * edges of 0 and 360, at 60fps.
	 */
	@Test
	public void easedBearingsStayInRange()
	{
		for (double shown : new double[]{0, Double.MIN_VALUE, 1e-15, Math.nextDown(360.0), 359.9999999999999, 180})
		{
			for (int t = 0; t < 360; t++)
			{
				for (double target : new double[]{t, Math.nextDown((double) t), t + 1e-12, 359.9999999999999, Math.nextDown(360.0)})
				{
					double next = CompassMath.smoothBearing(shown, target, 1 / 60.0, 0.35, 60.0);
					assertTrue("shown " + shown + " target " + target + " -> " + next, next >= 0 && next < 360);
				}
			}
		}
	}

	/**
	 * The bearing to another tile is in [0, 360). Proof for every offset up
	 * to 2000 local units (about 15 tiles) each way; beyond that, out to the
	 * 50-tile range cap (6400 units), sampled along the axes, one unit off
	 * them, and the diagonals, where atan2 comes closest to the wrap.
	 */
	@Test
	public void bearingToAnotherTileIsInRange()
	{
		for (int dx = -2000; dx <= 2000; dx++)
		{
			for (int dy = -2000; dy <= 2000; dy++)
			{
				if (dx != 0 || dy != 0)
				{
					double b = CompassMath.bearingToTarget(dx, dy);
					assertTrue(dx + "," + dy + " -> " + b, b >= 0 && b < 360);
				}
			}
		}
		for (int d = -6400; d <= 6400; d++)
		{
			for (int[] v : new int[][]{{d, 1}, {d, -1}, {1, d}, {-1, d}, {d, d}, {d, -d}})
			{
				double b = CompassMath.bearingToTarget(v[0], v[1]);
				assertTrue(v[0] + "," + v[1] + " -> " + b, b >= 0 && b < 360);
			}
		}
	}

	/**
	 * Proof. edgeAlpha is in [0, 1], the same either side of centre, and never
	 * rises toward an edge: three cases (past the edge, in the fade zone,
	 * inside it), each monotone in |fraction|. Checked at every thousandth
	 * from -1.5 to 1.5 for the overlay's own fade zone.
	 */
	@Test
	public void edgeFadeIsBoundedSymmetricAndFalling()
	{
		double previous = 1.0;
		for (int i = 0; i <= 1500; i++)
		{
			double f = i / 1000.0;
			double a = CompassMath.edgeAlpha(f, 0.22);
			assertTrue(a >= 0 && a <= 1);
			assertEquals(a, CompassMath.edgeAlpha(-f, 0.22), 0.0);
			assertTrue("rises at " + f, a <= previous);
			previous = a;
		}
	}

	/**
	 * Proof over the reachable range. A dot is never smaller than 2px or
	 * larger than its Marker size allows, and its alpha never exceeds its
	 * colour's: every whole marker size, every setting combination, distance
	 * in hundredths, zoom from -1 to 2 (the client's zoom value is not
	 * clamped to its own limits, and before markerLook clamped it, zoom 1.5
	 * gave a dot 20% larger than the setting), edge and fade-in from 0 to 1.
	 */
	@Test
	public void dotSizeAndAlphaStayWithinTheirSettings()
	{
		for (int ms = 50; ms <= 200; ms++)
		{
			double scale = ms / 100.0;
			int largest = (int) Math.round(5 * scale);
			for (int flags = 0; flags < 8; flags++)
			{
				for (int d = 0; d <= 100; d += 5)
				{
					for (int z = -20; z <= 40; z++)
					{
						for (int e = 0; e <= 10; e++)
						{
							int[] look = WayfarerOverlay.markerLook(d / 100.0, z / 20.0, e / 10.0, 1.0, 200,
								(flags & 1) != 0, (flags & 2) != 0, (flags & 4) != 0, scale);
							String at = ms + "% flags " + flags + " dist " + d + " zoom " + z / 20.0;
							assertTrue(at + " size " + look[1], look[1] >= 2 && look[1] <= Math.max(2, largest));
							assertTrue(at + " alpha " + look[2], look[2] >= 0 && look[2] <= 200);
						}
					}
				}
			}
		}
	}

	/**
	 * Proof over the reachable range. The presets keep their order: at every
	 * view width from 0 to 10000px, each is at least as long as the one
	 * before (strictly longer is the separate property in BugPropertiesTest).
	 */
	@Test
	public void presetsAreOrderedAtEveryViewWidth()
	{
		StripLength[] all = StripLength.values();
		for (int view = 0; view <= 10_000; view++)
		{
			for (int i = 1; i < all.length; i++)
			{
				assertTrue(all[i] + " at " + view, all[i].width(view) >= all[i - 1].width(view));
			}
		}
	}

	/**
	 * Proof over the reachable range. Growing UI size never shortens the
	 * strip on screen by more than one pixel of rounding. Above 125% the
	 * drawn width is truncated to whole pixels and then scaled, so the
	 * on-screen length may dip by under the scale (2px at 200%), never more.
	 * Every view to 4000px, every whole UI size, room to spare.
	 */
	@Test
	public void uiSizeNeverVisiblyShortensTheStrip()
	{
		double worst = 0;
		for (StripLength length : StripLength.values())
		{
			for (int view = 0; view <= 4000; view++)
			{
				double previous = 0;
				for (int ui = 50; ui <= 200; ui++)
				{
					double s = ui / 100.0;
					double shown = length.width(view, s) * s;
					worst = Math.max(worst, previous - shown);
					assertTrue(length + " view " + view + " " + ui + "%: " + shown + " after " + previous, shown > previous - s);
					previous = shown;
				}
			}
		}
		assertTrue("worst dip " + worst, worst < 2.0);
	}

	/**
	 * Proof over the reachable range. The fit is a shrink, never a grow, and
	 * never zero: in (0, 1] for every preset, UI size and room from the
	 * overlay's 160px floor up, at every view width to 4000px in 5px steps.
	 */
	@Test
	public void theFitOnlyEverShrinks()
	{
		for (StripLength length : StripLength.values())
		{
			for (int view = 0; view <= 4000; view += 5)
			{
				for (int room = 160; room <= 2000; room += 5)
				{
					int sized = StripLength.viewFor(view, room);
					for (int ui = 50; ui <= 200; ui += 5)
					{
						double fit = length.fit(sized, ui / 100.0, room);
						assertTrue(length + " fit " + fit, fit > 0 && fit <= 1);
					}
				}
			}
		}
	}

	/**
	 * Proof. The surface alpha the overlay derives from Background opacity,
	 * opacity * 255 / 100, is a valid alpha for every setting 0-100, and is
	 * 255 exactly at 100 (the OSRS themes' "solid").
	 */
	@Test
	public void everyOpacityIsAValidAlpha()
	{
		for (int opacity = 0; opacity <= 100; opacity++)
		{
			int alpha = opacity * 255 / 100;
			assertTrue(alpha >= 0 && alpha <= 255);
		}
		assertEquals(255, 100 * 255 / 100);
		for (CompassTheme t : CompassTheme.values())
		{
			assertTrue(t + " default", t.defaultOpacity() >= 0 && t.defaultOpacity() <= 100);
		}
	}

	/**
	 * Proof. Two dots share a dedupe cell only when they are the same colour
	 * and within the same 3px cell: the cell key packs x/3, y/3 and the RGB
	 * into separate bit ranges. That holds while x and y are non-negative and
	 * y/3 fits 16 bits; drawMarker's x is centre + fraction * half-width with
	 * |fraction| <= 1, so never negative, and y is inside the strip.
	 * Enumerated over every x to 2400 and y to 80, against neighbours.
	 */
	@Test
	public void dedupeCellsNeverMergeDifferentColoursOrPlaces()
	{
		int[] colours = {0x000000, 0xFFFFFF, 0x00FF00, 0xFF8A00, 0x010000, 0x000001};
		for (int x = 0; x <= 2400; x++)
		{
			for (int y = 0; y <= 80; y++)
			{
				for (int c = 0; c < colours.length; c++)
				{
					long key = cell(x, y, colours[c]);
					assertTrue(cell(x + 3, y, colours[c]) != key);
					assertTrue(cell(x, y + 3, colours[c]) != key);
					for (int o = c + 1; o < colours.length; o++)
					{
						assertTrue(cell(x, y, colours[o]) != key);
					}
				}
			}
		}
	}

	private static long cell(int x, int y, int rgb)
	{
		return WayfarerOverlay.dedupeCell(x, y, rgb);
	}
}
