package com.wayfarer;

import java.awt.Polygon;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Path2D;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum StripShape
{
	PILL("Pill"),
	SQUARE("Square"),
	POINTED("Pointed");

	private final String label;

	/**
	 * A 1px border ring as an area: the shape inset by {@code inset} pixels,
	 * minus the shape inset by {@code inset + 1}. Ring 0 is the outer edge,
	 * ring 1 the line just inside it. Ring 0 is cut from the exact fill
	 * geometry, so no ring can reach outside the fill, whatever transform the
	 * overlay has applied. A stroked path did, at the Pointed tips and at any
	 * UI size other than 100% (review, 2026-11-30).
	 */
	Area ring(int width, int height, int inset)
	{
		Area ring = new Area(inset == 0 ? fill(width, height) : inset(width, height, inset));
		ring.subtract(new Area(inset(width, height, inset + 1)));
		return ring;
	}

	/**
	 * The strip's outline, which WayfarerOverlay fills. The only copy: the
	 * rings, the rollers and the tests are all cut from it (review 2026-11-30,
	 * finding 3: there were three copies, and the tests checked the wrong pair).
	 */
	Shape fill(int width, int height)
	{
		switch (this)
		{
			case PILL:
				return new RoundRectangle2D.Double(0, 0, width, height, height, height);
			case POINTED:
				int tip = height / 2;
				return new Polygon(new int[]{0, tip, width - tip, width, width - tip, tip}, new int[]{tip, 0, 0, tip, height, height}, 6);
			default:
				return new Rectangle2D.Double(0, 0, width, height);
		}
	}

	/**
	 * The fill moved {@code d} pixels inward along every edge.
	 * ponytail: Pointed needs width >= height; narrower, the inset edges
	 * cross and the rings spill or overlap (measured 2026-11-30: at every
	 * height 18-74 the widest failing width was height - 1 or - 2; Pill and
	 * Square never failed from width 2). The narrowest reachable strip is 75
	 * wide and the tallest 74 high, a margin of one pixel: lowering Dagger's
	 * floor or raising a lane height breaks it. StripShapeTest sweeps that
	 * range; StripLengthTest pins the margin.
	 */
	Shape inset(int width, int height, double d)
	{
		switch (this)
		{
			case PILL:
				return new RoundRectangle2D.Double(d, d, width - 2 * d, height - 2 * d, height - 2 * d, height - 2 * d);
			case POINTED:
				// The 45-degree edges move inward by d measured square to the
				// edge, which is d * sqrt(2) along x at the tips.
				double tip = height / 2;
				double x = d * Math.sqrt(2);
				Path2D path = new Path2D.Double();
				path.moveTo(x, tip);
				path.lineTo(tip + x - d, d);
				path.lineTo(width - tip - x + d, d);
				path.lineTo(width - x, tip);
				path.lineTo(width - tip - x + d, height - d);
				path.lineTo(tip + x - d, height - d);
				path.closePath();
				return path;
			default:
				return new Rectangle2D.Double(d, d, width - 2 * d, height - 2 * d);
		}
	}

	@Override
	public String toString()
	{
		return label;
	}
}
