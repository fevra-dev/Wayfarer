package com.wayfarer;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import org.junit.Test;

public class StripShapeTest
{
	/** The exact geometry WayfarerOverlay.fillStripShape fills. */
	private static Shape fill(StripShape shape, int width, int height)
	{
		switch (shape)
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
	 * Review finding I1 (2026-11-30): a stroked outline spilled past the fill,
	 * at the Pointed tips always and on every shape once the overlay scaled.
	 * The outline is now an area, so nothing of it may lie outside the fill,
	 * including odd heights (marker size 125% gives 33).
	 */
	@Test
	public void outlineNeverLeavesTheFill()
	{
		for (StripShape shape : StripShape.values())
		{
			for (int height : new int[]{18, 30, 33})
			{
				Area spill = new Area(shape.outline(200, height));
				spill.subtract(new Area(fill(shape, 200, height)));
				assertTrue(shape + " h=" + height + " spills " + spill.getBounds2D(), spill.isEmpty());
			}
		}
	}

	@Test
	public void outlineIsARingNotASolid()
	{
		for (StripShape shape : StripShape.values())
		{
			Area ring = new Area(shape.outline(200, 30));
			assertTrue(shape + " has no top edge", ring.contains(100, 0.5));
			assertFalse(shape + " is filled in", ring.contains(100, 15));
		}
	}
}
