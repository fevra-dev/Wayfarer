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

		// Rollers follow the strip's shape: the bar is cut to the fill and its
		// light core to the first inset, so neither sticks out past a Pill's
		// round end or a Pointed tip (review 2026-11-30, finding 5).
		int rw = rollerWidth(height);
		this.rollerX = new int[]{0, width - rw};
		Area body = new Area(fill);
		Area insetBody = new Area(shape.inset(width, height, 1));
		for (int i = 0; i < 2; i++)
		{
			int x = rollerX[i];
			Area bar = new Area(new RoundRectangle2D.Double(x, 0, rw, height, rw, rw));
			bar.intersect(body);
			rollers[i] = bar;
			Area core = new Area(new RoundRectangle2D.Double(x + 1, 1, rw - 2, height - 2, rw - 2, rw - 2));
			core.intersect(insetBody);
			rollerCores[i] = core;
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
