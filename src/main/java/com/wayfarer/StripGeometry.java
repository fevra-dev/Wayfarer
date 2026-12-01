package com.wayfarer;

import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.RoundRectangle2D;

/**
 * Every outline the strip draws at one shape and size: the fill, the two
 * border rings and Scroll's rollers. Built once and reused until the shape or
 * size changes, so the overlay does no area arithmetic per frame (review
 * 2026-11-30, finding 6: about 10-50 microseconds a frame before).
 */
final class StripGeometry
{
	private final StripShape shape;
	private final int width;
	private final int height;
	private final Shape fill;
	private final Area outer;
	private final Area inner;
	private final int[] rollerX;
	private final Area[] rollers = new Area[2];
	private final Area[] rollerCores = new Area[2];

	StripGeometry(StripShape shape, int width, int height)
	{
		this.shape = shape;
		this.width = width;
		this.height = height;
		this.fill = shape.fill(width, height);
		this.outer = shape.ring(width, height, 0);
		this.inner = shape.ring(width, height, 1);

		// Rollers are whole rounded bars at both ends on every shape, so they
		// read as a scroll's rolls. On Pill and Pointed they stand past the
		// strip's outline on purpose: cutting them to the shape was tried and
		// the operator preferred the full rolls (2026-11-30). They stay inside
		// the strip's bounding box, so the overlay never clips them.
		int rw = rollerWidth(height);
		this.rollerX = new int[]{0, width - rw};
		for (int i = 0; i < 2; i++)
		{
			int x = rollerX[i];
			rollers[i] = new Area(new RoundRectangle2D.Double(x, 0, rw, height, rw, rw));
			rollerCores[i] = new Area(new RoundRectangle2D.Double(x + 1, 1, rw - 2, height - 2, rw - 2, rw - 2));
		}
	}

	static int rollerWidth(int height)
	{
		return Math.max(5, Math.round(height * 0.27f));
	}

	/** Width of each roller at this geometry's height. */
	int rollerWidth()
	{
		return rollerWidth(height);
	}

	boolean matches(StripShape shape, int width, int height)
	{
		return this.shape == shape && this.width == width && this.height == height;
	}

	Shape fill()
	{
		return fill;
	}

	Area outer()
	{
		return outer;
	}

	Area inner()
	{
		return inner;
	}

	/** Left edge of roller {@code i}: 0 is the left end, 1 the right. */
	int rollerX(int i)
	{
		return rollerX[i];
	}

	Area roller(int i)
	{
		return rollers[i];
	}

	Area rollerCore(int i)
	{
		return rollerCores[i];
	}
}
