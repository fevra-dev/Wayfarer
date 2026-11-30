package com.wayfarer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.awt.Color;
import org.junit.Test;

public class CompassThemeTest
{
	@Test
	public void classicMatchesThePreThemePalette()
	{
		assertEquals(Palette.WARM_BLACK, CompassTheme.CLASSIC.surface());
		assertEquals(Palette.SNOW_WHITE, CompassTheme.CLASSIC.letters());
		assertEquals(Palette.PAPER, CompassTheme.CLASSIC.ticks());
		assertNull(CompassTheme.CLASSIC.outline());
		assertEquals(Palette.AMBER, CompassTheme.CLASSIC.caret());
	}

	@Test
	public void stoneUsesTheSpecColours()
	{
		assertEquals(new Color(0x0F0C08), CompassTheme.STONE.surface());
		assertEquals(new Color(0xFFFF00), CompassTheme.STONE.letters());
		assertEquals(new Color(0xB79D7E), CompassTheme.STONE.ticks());
		assertEquals(new Color(0x736559), CompassTheme.STONE.outline());
		assertEquals(new Color(0xFF981F), CompassTheme.STONE.caret());
	}

	/**
	 * Light stone (#E8E4DC) is the worst case behind the 54% default opacity
	 * (contrast-sweep, 2026-11-30: Classic gives 4.57:1 there). Any theme
	 * whose letters fall below 4.5:1 on it is unreadable over bright scenery.
	 */
	@Test
	public void everyThemesLettersClearFourAndAHalfToOneOverLightStone()
	{
		Color ground = new Color(0xE8E4DC);
		for (CompassTheme theme : CompassTheme.values())
		{
			Color strip = blend(theme.surface(), ground, 0.54);
			double ratio = contrast(theme.letters(), strip);
			assertTrue(theme + " letters " + ratio, ratio >= 4.5);
		}
	}

	private static Color blend(Color top, Color under, double alpha)
	{
		return new Color(
			(int) Math.round(top.getRed() * alpha + under.getRed() * (1 - alpha)),
			(int) Math.round(top.getGreen() * alpha + under.getGreen() * (1 - alpha)),
			(int) Math.round(top.getBlue() * alpha + under.getBlue() * (1 - alpha)));
	}

	/** WCAG 2.x contrast ratio. */
	private static double contrast(Color a, Color b)
	{
		double la = luminance(a);
		double lb = luminance(b);
		return (Math.max(la, lb) + 0.05) / (Math.min(la, lb) + 0.05);
	}

	private static double luminance(Color c)
	{
		return 0.2126 * linear(c.getRed()) + 0.7152 * linear(c.getGreen()) + 0.0722 * linear(c.getBlue());
	}

	private static double linear(int channel)
	{
		double c = channel / 255.0;
		return c <= 0.03928 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
	}
}
