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
	 * The strip's 1px border, as an area: this shape's fill minus the same
	 * shape inset by one pixel. Being cut from the exact fill geometry, it
	 * can never reach outside the fill, whatever transform the overlay has
	 * applied. A stroked path did, at the Pointed tips and at any UI size
	 * other than 100% (review, 2026-11-30).
	 */
	Area outline(int width, int height)
	{
		Area ring = new Area(fillShape(width, height));
		ring.subtract(new Area(insetShape(width, height)));
		return ring;
	}

	/** The geometry WayfarerOverlay fills; keep the two in step. */
	private Shape fillShape(int width, int height)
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

	/** The fill moved one pixel inward along every edge. */
	private Shape insetShape(int width, int height)
	{
		switch (this)
		{
			case PILL:
				return new RoundRectangle2D.Double(1, 1, width - 2, height - 2, height - 2, height - 2);
			case POINTED:
				// The 45-degree edges move inward by 1px measured square to the
				// edge, which is sqrt(2) along x at the tips.
				double tip = height / 2;
				double r2 = Math.sqrt(2);
				Path2D path = new Path2D.Double();
				path.moveTo(r2, tip);
				path.lineTo(tip + r2 - 1, 1);
				path.lineTo(width - tip - r2 + 1, 1);
				path.lineTo(width - r2, tip);
				path.lineTo(width - tip - r2 + 1, height - 1);
				path.lineTo(tip + r2 - 1, height - 1);
				path.closePath();
				return path;
			default:
				return new Rectangle2D.Double(1, 1, width - 2, height - 2);
		}
	}

	@Override
	public String toString()
	{
		return label;
	}
}
