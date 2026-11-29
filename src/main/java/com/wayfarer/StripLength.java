package com.wayfarer;

import lombok.RequiredArgsConstructor;

/**
 * Strip length presets, shortest to longest, named for OSRS blades. Each
 * takes a share of the game view's width, clamped so the strip stays
 * readable in a small window and doesn't sprawl in a large one.
 */
@RequiredArgsConstructor
public enum StripLength
{
	DAGGER("Dagger", 0.25, 200, 300),
	SCIMITAR("Scimitar", 0.32, 220, 400),
	LONGSWORD("Longsword", 0.40, 240, 480),
	GODSWORD("Godsword", 0.55, 320, 720);

	/**
	 * UI size grows the strip's length up to this much and no further;
	 * past it only letters, markers and icons keep growing. Every preset
	 * grows by the same factor, so the four lengths stay distinct.
	 */
	static final double MAX_GROWTH = 1.25;

	private final String label;
	private final double viewportShare;
	private final int minWidth;
	private final int maxWidth;

	int width(int viewportWidth)
	{
		return Math.max(minWidth, Math.min(maxWidth, (int) (viewportWidth * viewportShare)));
	}

	/**
	 * Width to draw at before UI size scales the strip by {@code scale}:
	 * the preset's width grown by the UI size, up to {@link #MAX_GROWTH}.
	 */
	int width(int viewportWidth, double scale)
	{
		return (int) (width(viewportWidth) * Math.min(scale, MAX_GROWTH) / scale);
	}

	/**
	 * How much (at most 1) the whole strip -- letters, markers and icons as
	 * well as length -- shrinks so that it fits in {@code roomPx}, the space
	 * the game view has free beside a resizable-mode minimap. Shrinking
	 * whole keeps the strip's proportions: shortening only the length left
	 * the letters crammed.
	 *
	 * Each length fits itself. Fitting all four to Godsword kept them
	 * distinct but froze UI size in a small window, where Godsword already
	 * fills the room; this way the longer lengths may meet at the minimap's
	 * edge instead, and UI size always does something.
	 */
	double fit(int viewportWidth, double scale, int roomPx)
	{
		return Math.min(1.0, roomPx / (width(viewportWidth) * Math.min(scale, MAX_GROWTH)));
	}

	@Override
	public String toString()
	{
		return label;
	}
}
