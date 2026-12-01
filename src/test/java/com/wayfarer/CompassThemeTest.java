package com.wayfarer;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.awt.Color;
import org.junit.Test;

public class CompassThemeTest
{
	@Test
	public void wayfarerMatchesThePreThemePalette()
	{
		CompassTheme t = CompassTheme.WAYFARER;
		assertEquals(Palette.WARM_BLACK, t.surface());
		assertEquals(Palette.SNOW_WHITE, t.letters());
		assertEquals(Palette.PAPER, t.ticks());
		assertNull(t.outline());
		assertNull(t.innerOutline());
		assertEquals(Palette.AMBER, t.caret());
		assertTrue(t.letterShadow());
		assertFalse(t.rollers());
		// Must equal WayfarerConfig's backgroundOpacity default, or choosing
		// Wayfarer would silently change a fresh install's look.
		assertEquals(new WayfarerConfig(){}.backgroundOpacity(), t.defaultOpacity());
	}

	/**
	 * Review 2026-11-30, finding 1: switching RuneLite profile posts a theme
	 * change, and the plugin reset the new profile's opacity. Now the slider
	 * follows a theme change only while it still sits at the previous
	 * theme's default, i.e. the player never moved it.
	 */
	@Test
	public void anUntouchedSliderFollowsTheTheme()
	{
		assertEquals(100, CompassTheme.opacityAfterThemeChange("WAYFARER", CompassTheme.STONE, 42));
		assertEquals(42, CompassTheme.opacityAfterThemeChange("SCROLL", CompassTheme.WAYFARER, 100));
		// Never set means the default theme.
		assertEquals(100, CompassTheme.opacityAfterThemeChange(null, CompassTheme.GIELINOR, 42));
	}

	@Test
	public void aTunedSliderSurvivesThemeAndProfileChanges()
	{
		// Profile A (Wayfarer, 42) to profile B (Stone, tuned to 70) and back.
		assertEquals(70, CompassTheme.opacityAfterThemeChange("WAYFARER", CompassTheme.STONE, 70));
		assertEquals(42, CompassTheme.opacityAfterThemeChange("STONE", CompassTheme.WAYFARER, 42));
	}

	@Test
	public void anUnreadablePreviousThemeCountsAsTheDefault()
	{
		assertEquals(100, CompassTheme.opacityAfterThemeChange("CLASSIC", CompassTheme.STONE, 42));
		assertEquals(70, CompassTheme.opacityAfterThemeChange("", CompassTheme.STONE, 70));
	}

	@Test
	public void osrsThemesDefaultToSolid()
	{
		for (CompassTheme t : new CompassTheme[]{CompassTheme.GIELINOR, CompassTheme.STONE, CompassTheme.SCROLL})
		{
			assertEquals(t.toString(), 100, t.defaultOpacity());
		}
	}

	@Test
	public void scrollIsTheQuestScroll()
	{
		CompassTheme t = CompassTheme.SCROLL;
		assertEquals(new Color(0xC8B068), t.surface());
		assertEquals(new Color(0x705810), t.letters());
		assertFalse(t.letterShadow());
		assertTrue(t.rollers());
	}

	/**
	 * Letters must stay readable over the worst scenery (light stone,
	 * #E8E4DC) at the opacity a player gets by default. Wayfarer is checked at
	 * 54%, the level its opacity setting recommends for the clearest letters
	 * (its 42% default is a deliberate trade for a lighter look). Scroll needs
	 * only 3:1: the operator chose the game's own scroll lettering (3.19:1)
	 * over a darker brown.
	 */
	@Test
	public void everyThemesLettersAreReadableAtItsDefault()
	{
		Color ground = new Color(0xE8E4DC);
		for (CompassTheme t : CompassTheme.values())
		{
			int opacity = Math.max(t.defaultOpacity(), 54);
			// The overlay draws at opacity * 255 / 100, an integer alpha.
			double alpha = (opacity * 255 / 100) / 255.0;
			double ratio = contrast(t.letters(), blend(t.surface(), ground, alpha));
			double needed = t == CompassTheme.SCROLL ? 3.0 : 4.5;
			assertTrue(t + " letters " + ratio, ratio >= needed);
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
