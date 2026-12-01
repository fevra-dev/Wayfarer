package com.wayfarer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;
import java.awt.Shape;
import java.awt.geom.Area;
import org.junit.Test;

public class StripShapeTest
{
	/**
	 * Strip heights the overlay can produce: 18 (no lanes) up to 74 (marker
	 * and icon lanes both at 200%). Widths start at 75, Dagger's floor at 200%
	 * UI size (120 * 1.25 / 2.0).
	 */
	private static final int MIN_HEIGHT = 18;
	private static final int MAX_HEIGHT = 74;
	private static final int[] WIDTHS = {75, 76, 90, 120, 200, 400, 800};

	private static final double SQRT2 = Math.sqrt(2);

	/**
	 * Review finding I1 (2026-11-30): a stroked outline spilled past the fill,
	 * at the Pointed tips always and on every shape once the overlay scaled.
	 * The outline is an area cut from the fill, so nothing of either ring may
	 * lie outside the fill, and the two rings may not overlap, anywhere in the
	 * reachable range.
	 */
	@Test
	public void ringsStayInsideTheFillAndApart()
	{
		for (StripShape shape : StripShape.values())
		{
			for (int h = MIN_HEIGHT; h <= MAX_HEIGHT; h++)
			{
				for (int w : WIDTHS)
				{
					StripGeometry g = new StripGeometry(shape, w, h);
					String at = shape + " " + w + "x" + h;
					assertTrue(at + " outer spills", !spills(g.outer(), g.fill()));
					assertTrue(at + " inner spills", !spills(g.inner(), g.fill()));
					Area overlap = new Area(g.inner());
					overlap.intersect(g.outer());
					assertTrue(at + " rings overlap", area(overlap) < 1e-6);
				}
			}
		}
	}

	/**
	 * Review 2026-11-30, finding 2: the old test checked one point on the top
	 * edge, so a Square with no side borders and Pointed diagonals 30% too
	 * thin both passed. Measure each ring's thickness across every edge: 1px
	 * square to the edge, which is sqrt(2) measured along x on a 45-degree one.
	 */
	@Test
	public void eachRingIsOnePixelThickOnEveryEdge()
	{
		for (StripShape shape : StripShape.values())
		{
			for (int h = MIN_HEIGHT; h <= MAX_HEIGHT; h++)
			{
				for (int w : WIDTHS)
				{
					StripGeometry g = new StripGeometry(shape, w, h);
					for (int ring = 0; ring < 2; ring++)
					{
						Area a = ring == 0 ? g.outer() : g.inner();
						String at = shape + " " + w + "x" + h + " ring " + ring;
						int tip = h / 2;
						double side = shape == StripShape.POINTED ? SQRT2 : 1;
						// Top and bottom, at the middle.
						assertEquals(at + " top", 1, run(a, w / 2.0, 0, 0, 1, 4), 0.05);
						assertEquals(at + " bottom", 1, run(a, w / 2.0, h, 0, -1, 4), 0.05);
						// Both ends, at the height of the point (mid-height).
						assertEquals(at + " left", side, run(a, 0, tip, 1, 0, 5), 0.05);
						assertEquals(at + " right", side, run(a, w, tip, -1, 0, 5), 0.05);
						if (shape == StripShape.POINTED)
						{
							// Halfway along a slanted edge.
							assertEquals(at + " diagonal", SQRT2, run(a, 0, tip / 2.0, 1, 0, tip), 0.05);
						}
					}
				}
			}
		}
	}

	/**
	 * Review 2026-11-30, finding 5: Scroll's rollers were a fixed rounded bar,
	 * so on Pill and Pointed they stuck out past the strip. They now follow
	 * the shape: the bar inside the fill, its light core inside the first
	 * inset, and on Square they are the untouched bar.
	 */
	@Test
	public void rollersFollowTheShape()
	{
		for (StripShape shape : StripShape.values())
		{
			for (int h = MIN_HEIGHT; h <= MAX_HEIGHT; h++)
			{
				for (int w : WIDTHS)
				{
					StripGeometry g = new StripGeometry(shape, w, h);
					String at = shape + " " + w + "x" + h;
					for (int i = 0; i < 2; i++)
					{
						assertTrue(at + " roller spills", !spills(g.roller(i), g.fill()));
						assertTrue(at + " core spills", !spills(g.rollerCore(i), g.roller(i)));
						assertTrue(at + " roller is empty", area(g.roller(i)) > 0);
					}
				}
			}
		}
		StripGeometry square = new StripGeometry(StripShape.SQUARE, 200, 30);
		int rw = StripGeometry.rollerWidth(30);
		Area bar = new Area(new java.awt.geom.RoundRectangle2D.Double(0, 0, rw, 30, rw, rw));
		assertTrue("Square roller changed", !spills(bar, square.roller(0)) && !spills(square.roller(0), bar));
	}

	/** Same inputs, same object: the overlay rebuilds only when the size or shape changes. */
	@Test
	public void geometryKnowsWhenItIsStale()
	{
		StripGeometry g = new StripGeometry(StripShape.PILL, 200, 30);
		assertTrue(g.matches(StripShape.PILL, 200, 30));
		assertTrue(!g.matches(StripShape.SQUARE, 200, 30));
		assertTrue(!g.matches(StripShape.PILL, 201, 30));
		assertTrue(!g.matches(StripShape.PILL, 200, 31));
	}

	/** Whether any of {@code part} lies outside {@code whole}, beyond floating-point slivers. */
	private static boolean spills(Shape part, Shape whole)
	{
		Area a = new Area(part);
		a.subtract(new Area(whole));
		// A real spill is at least a half-pixel strip; area arithmetic on
		// curves leaves slivers well under a thousandth of a square pixel.
		return area(a) > 1e-3;
	}

	/** Length of {@code a} met along a line from (x, y) in direction (dx, dy), over {@code len} pixels. */
	private static double run(Area a, double x, double y, double dx, double dy, double len)
	{
		double step = 0.005;
		int hits = 0;
		for (double t = step / 2; t < len; t += step)
		{
			if (a.contains(x + dx * t, y + dy * t))
			{
				hits++;
			}
		}
		return hits * step;
	}

	/** Area by the shoelace formula over the flattened outline. */
	private static double area(Area a)
	{
		double sum = 0;
		double[] c = new double[6];
		double sx = 0, sy = 0, px = 0, py = 0;
		for (java.awt.geom.PathIterator it = a.getPathIterator(null, 0.01); !it.isDone(); it.next())
		{
			switch (it.currentSegment(c))
			{
				case java.awt.geom.PathIterator.SEG_MOVETO:
					sx = px = c[0];
					sy = py = c[1];
					break;
				case java.awt.geom.PathIterator.SEG_LINETO:
					sum += px * c[1] - c[0] * py;
					px = c[0];
					py = c[1];
					break;
				case java.awt.geom.PathIterator.SEG_CLOSE:
					sum += px * sy - sx * py;
					px = sx;
					py = sy;
					break;
				default:
			}
		}
		return Math.abs(sum) / 2;
	}
}
