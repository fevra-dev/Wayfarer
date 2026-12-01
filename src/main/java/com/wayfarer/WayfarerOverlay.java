package com.wayfarer;

import java.awt.AlphaComposite;
import java.awt.Color;
import java.awt.Composite;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.LinearGradientPaint;
import java.awt.Paint;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.Map;
import javax.inject.Inject;
import net.runelite.api.Actor;
import net.runelite.api.Client;
import net.runelite.api.NPC;
import net.runelite.api.NPCComposition;
import net.runelite.api.Player;
import net.runelite.api.Tile;
import net.runelite.api.TileObject;
import net.runelite.api.WorldEntity;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.api.widgets.Widget;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.VarClientID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Horizontal compass strip, the Skyrim/FPS "heading tape": a fixed center
 * caret marks where the camera points, and the tape of ticks and cardinal
 * letters slides under it as the camera turns. Reads Client#getCameraYaw()
 * and draws with plain Graphics2D. No game state is touched, display only.
 *
 * All angle math lives in CompassMath, which is pure and unit tested —
 * including the yaw-direction convention (camera yaw counterclockwise,
 * compass bearing clockwise). Turning the camera right (clockwise, e.g.
 * north to east) increases bearing, and the tape slides left.
 *
 * Positioned top-center by default; Alt-drag moves it like any overlay.
 */
class WayfarerOverlay extends Overlay
{
	/** Degrees visible from center to each edge of the strip. */
	private static final double HALF_SPAN_DEG = 60.0;
	/** Outer fraction of each strip half over which elements fade out. */
	private static final double FADE_ZONE = 0.22;
	private static final int MINOR_TICK_STEP_DEG = 15;

	// Spacing on the 8dp grid (see Palette for the color rules).
	// Two lanes, so text and markers never overlap: a label band on top
	// (ticks and N/NE/E...) and a marker lane beneath it.
	private static final int STRIP_HEIGHT = 30;
	private static final int LABEL_BAND_MID = 9;
	/** The label band alone: the strip with no markers and no icons. */
	private static final int LABEL_BAND = 18;
	private static final int CARET_GAP = 2;
	private static final int CARET_LENGTH = 6;
	/** Gap above the centred strip; RuneLite's snap corners inset by the same 5px. */
	private static final int CENTRED_TOP_MARGIN = 5;
	/** Clear space kept between the strip's end and the minimap's orbs. */
	private static final int MINIMAP_GAP = 8;
	/** The strip is never squeezed shorter than this, however small the window. */
	private static final int MIN_ROOM = 160;
	/**
	 * The top-right minimap block and its orbs in both resizable layouts.
	 * In fixed mode the minimap sits outside the game view and none of
	 * these are drawn, so they leave the strip alone.
	 */
	private static final int[] MINIMAP_WIDGETS = {
		InterfaceID.ToplevelOsrsStretch.MAP_CONTAINER, InterfaceID.ToplevelOsrsStretch.ORBS,
		InterfaceID.ToplevelPreEoc.MAP_CONTAINER, InterfaceID.ToplevelPreEoc.ORBS,
	};

	/** Caret alpha for every theme: the caret is a hairline, drawn just short of opaque. */
	private static final int CARET_ALPHA = 230;
	private static final String[] DIRECTION_LABELS = {"N", "NE", "E", "SE", "S", "SW", "W", "NW"};

	private static final int LOCAL_TILE_SIZE = 128;
	private static final int MARKER_DOT_SIZE = 4;
	private static final int MARKER_MIN_SIZE = 2;
	/** Map icon height at 100% icon size (minimap sprites are ~15px). */
	private static final int ICON_SIZE = 13;
	/**
	 * Map icons get their own lane below the markers, so dots never sit on
	 * top of them. The strip only grows by it while an icon group is on.
	 * Height at 100% icon size; the lane scales with Icon size.
	 */
	private static final int ICON_LANE = 16;
	/** Same icon within this many pixels draws once. */
	private static final int ICON_DEDUPE_PX = 8;
	/** Same-colour markers landing within this many pixels share one dot. */
	private static final int DEDUPE_PX = 3;
	/** Shrink when zoomed out: size multiplier at the furthest zoom. */
	private static final double SHRINK_ZOOMED_OUT = 0.6;
	/** Distance as size: dot diameter beside you, and at the range cap. */
	private static final int MARKER_NEAR_SIZE = 5;
	private static final int MARKER_FAR_SIZE = 2;
	/**
	 * The marker lane under the labels, at 100% marker size: its height,
	 * the rail (where near things sit) and the top of the band distance as
	 * height uses, each measured down from the label band. The lane scales
	 * with Marker size, so larger dots get a taller lane rather than
	 * spilling into the letters.
	 */
	private static final int MARKER_LANE = STRIP_HEIGHT - LABEL_BAND;
	private static final int MARKER_RAIL_IN_LANE = 7;
	private static final int MARKER_FAR_IN_LANE = 1;
	/** Marker easing (see CompassMath.smoothBearing): time constant, and top speed of half a strip width a second. */
	private static final double MARKER_EASE_SECONDS = 0.35;
	private static final double MARKER_MAX_DEG_PER_SEC = 60.0;
	/** After a stall (alt-tab, loading), ease as if one short frame passed rather than jumping. */
	private static final double MAX_FRAME_SECONDS = 0.1;
	/**
	 * A true bearing that jumps further than this in one frame (someone
	 * running straight through you flips ~180 degrees) is not eased the
	 * long way round the strip: the marker fades back in at its new place.
	 */
	private static final double MARKER_SNAP_DEG = 90.0;
	/** New and snapped markers fade in over this long instead of popping. */
	private static final double MARKER_FADE_IN_SECONDS = 0.3;

	private final Client client;
	private final WayfarerConfig config;
	private final GroundItemTiles groundItems;
	private final MapIconObjects mapIcons;
	/** Icons already drawn this frame, keyed by x cell and icon id: one bank icon, not three. */
	private final Set<Long> occupiedIcons = new HashSet<>();

	/** Reused per frame so attackable NPCs can be drawn last without a second NPC pass. */
	private final List<NPC> threats = new ArrayList<>();

	/** Reused per frame: players sorted by group in one pass, then drawn group by group so a friend is never buried. */
	private final Map<PlayerMarkers.Kind, List<Player>> playersByKind = new EnumMap<>(PlayerMarkers.Kind.class);
	private final Set<PlayerMarkers.Kind> shownKinds = EnumSet.noneOf(PlayerMarkers.Kind.class);
	/** Reused per frame: the main world view plus one per boat. */
	private final List<WorldView> views = new ArrayList<>();
	/**
	 * Marker cells already drawn this frame, keyed by position (in
	 * DEDUPE_PX cells) and colour. A crowd on one spot draws one dot, not a
	 * stack of translucent dots that sums into an oversized blob.
	 * ponytail: first drawn wins, which with height off can let a dim far
	 * dot hide a bright near one on the same pixel; keep the brightest per
	 * cell if that shows up.
	 */
	private final Set<Long> occupied = new HashSet<>();
	/** This frame's strip height: the two base lanes, plus the icon lane when in use. */
	private int stripHeight = STRIP_HEIGHT;
	/** The strip's outlines at its current shape and size; rebuilt only when either changes. */
	private StripGeometry geometry;
	/** Top of this frame's icon lane: under the markers, or under the labels when markers are off. */
	private int iconTopY = STRIP_HEIGHT + 1;
	/** This frame's marker and icon sizing, from Marker size and Icon size. */
	private double markerScale = 1.0;
	private int iconSize = ICON_SIZE;

	/**
	 * Each marker's shown bearing, keyed by what it marks (the NPC, player
	 * or item tile). Entries not drawn this frame are dropped, so a marker
	 * that leaves and returns starts at its true bearing rather than
	 * swooping in from where it was last seen.
	 */
	private final Map<Object, ShownBearing> shownBearings = new HashMap<>();
	private long frameNumber;
	private long lastFrameNanos;
	private double frameSeconds;
	private double clockSeconds;

	private static final class ShownBearing
	{
		double bearing;
		long frame;
		double born;
	}

	@Inject
	private WayfarerOverlay(Client client, WayfarerConfig config, GroundItemTiles groundItems, MapIconObjects mapIcons)
	{
		this.client = client;
		this.config = config;
		this.groundItems = groundItems;
		this.mapIcons = mapIcons;
		setPosition(OverlayPosition.TOP_CENTER);
		setLayer(OverlayLayer.UNDER_WIDGETS);
	}

	/** Snap/drag as a normal overlay, or pinned to the true top centre of the game view. */
	void setCentred(boolean centred)
	{
		setPosition(centred ? OverlayPosition.DYNAMIC : OverlayPosition.TOP_CENTER);
		setMovable(!centred);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		// UI size: the strip is laid out in unscaled pixels (every constant
		// above) and scaled as a whole when drawn, so letters, markers, icons
		// and length all grow together and the layout never has to change.
		double uiSize = config.uiSize() / 100.0;
		int room = room();
		int viewWidth = StripLength.viewFor(client.getViewportWidth(), room);
		int stripWidth = config.length().width(viewWidth, uiSize);
		// Each lane exists only while something uses it: markers off drops the
		// marker lane, icons off drops the icon lane, both off leaves the labels.
		markerScale = config.markerSize() / 100.0;
		double iconScale = config.iconSize() / 100.0;
		iconSize = (int) Math.round(ICON_SIZE * iconScale);
		boolean markers = config.showPlayers() || config.showFriends() || config.showClan() || config.showChat() || config.showTeam() || config.showMonsters() || config.showNpcs() || config.showItems();
		iconTopY = stripHeight(markers, false, markerScale, iconScale) + 1;
		stripHeight = stripHeight(markers, anyIconGroupShown(), markerScale, iconScale);
		int height = stripHeight + CARET_GAP + CARET_LENGTH + 1;
		// Too big for the room beside the minimap: shrink the whole strip.
		double scale = uiSize * config.length().fit(viewWidth, uiSize, room);
		Dimension size = new Dimension((int) Math.ceil(stripWidth * scale), (int) Math.ceil(height * scale));
		if (getPosition() != OverlayPosition.DYNAMIC)
		{
			drawScaled(graphics, stripWidth, scale);
			return size;
		}

		// Centred: for a DYNAMIC overlay RuneLite translates the graphics to
		// wherever the overlay was drawn LAST frame (OverlayRenderer: location
		// = bounds.x/y, then safeRender translates by it). Drawing at an
		// absolute point on top of that counts the offset twice, which is
		// what put an earlier self-positioned version far right of centre.
		// So correct by the difference, then record the true origin so the
		// next frame starts from it.
		int x = client.getViewportXOffset() + client.getViewportWidth() / 2 - size.width / 2;
		int y = client.getViewportYOffset() + CENTRED_TOP_MARGIN;
		Rectangle bounds = getBounds();
		int dx = x - bounds.x;
		int dy = y - bounds.y;
		graphics.translate(dx, dy);
		drawScaled(graphics, stripWidth, scale);
		graphics.translate(-dx, -dy);
		bounds.setLocation(x, y);
		return size;
	}

	/**
	 * On-screen width free for the centred strip: the game view, narrowed
	 * so neither end reaches the minimap and orbs, which resizable mode
	 * draws over the view's top-right corner at a fixed size.
	 *
	 * Only the centred strip is fitted, because only there does the plugin
	 * choose the position. A strip the player snapped or dragged keeps its
	 * size wherever it goes, like any overlay; fitting it to the minimap
	 * made it grow and shrink as it was moved (seen in-game, 2026-11-28).
	 */
	private int room()
	{
		int viewWidth = client.getViewportWidth();
		if (getPosition() != OverlayPosition.DYNAMIC)
		{
			return viewWidth;
		}
		int centreX = client.getViewportXOffset() + viewWidth / 2;
		int room = viewWidth;
		for (int id : MINIMAP_WIDGETS)
		{
			Widget widget = client.getWidget(id);
			if (widget == null || widget.isHidden())
			{
				continue;
			}
			Rectangle box = widget.getBounds();
			// Only a block that starts right of centre can be what the strip
			// runs into; anything else is a container spanning the view.
			if (box != null && box.width > 0 && box.x > centreX)
			{
				room = Math.min(room, 2 * (box.x - MINIMAP_GAP - centreX));
			}
		}
		return Math.max(Math.min(MIN_ROOM, viewWidth), room);
	}

	/**
	 * The strip's height before UI size: the label band, plus the marker
	 * lane while any marker kind is on, plus the icon lane while any icon
	 * group is on, each lane scaled by its own size setting.
	 */
	static int stripHeight(boolean markers, boolean icons, double markerScale, double iconScale)
	{
		int base = markers ? LABEL_BAND + (int) Math.round(MARKER_LANE * markerScale) : LABEL_BAND;
		return base + (icons ? (int) Math.round(ICON_LANE * iconScale) : 0);
	}

	/**
	 * A marker's look as {y, diameter, alpha}. Pure, and handed every input
	 * drawMarker has, so tests can show which ones it ignores: distance and
	 * zoom never change alpha (solid dots, 2026-11-30); zoom never changes
	 * height (01f0de6), and changes size only with Shrink when zoomed out.
	 * Zoom is clamped to 0..1: the client's zoom value is not guaranteed to
	 * sit inside its own limits, and outside them the size ran past the
	 * Marker size setting.
	 */
	static int[] markerLook(double distFraction, double zoomIn, double edge, double appear, int colorAlpha,
		boolean byHeight, boolean bySize, boolean shrink, double markerScale)
	{
		int railY = LABEL_BAND + (int) Math.round(MARKER_RAIL_IN_LANE * markerScale);
		int farY = byHeight ? LABEL_BAND + (int) Math.round(MARKER_FAR_IN_LANE * markerScale) : railY;
		double zoom = Math.max(0.0, Math.min(1.0, zoomIn));
		double sizeScale = markerScale * (shrink ? SHRINK_ZOOMED_OUT + (1.0 - SHRINK_ZOOMED_OUT) * zoom : 1.0);
		int near = bySize ? MARKER_NEAR_SIZE : MARKER_DOT_SIZE;
		int far = bySize ? MARKER_FAR_SIZE : MARKER_DOT_SIZE;
		int size = Math.max(MARKER_MIN_SIZE, (int) Math.round(CompassMath.byDistance(distFraction, near, far) * sizeScale));
		// Keep the dot and its 1px shadow inside the marker lane: at small
		// Marker sizes with Distance as size, a near dot's shadow ran 1px past
		// the strip's bottom (BugPropertiesTest, 2026-11-30). The limit uses the
		// dot's largest size (zoomed fully in), so zoom still never moves it.
		int largest = Math.max(MARKER_MIN_SIZE, (int) Math.round(CompassMath.byDistance(distFraction, near, far) * markerScale));
		int laneBottom = LABEL_BAND + (int) Math.round(MARKER_LANE * markerScale);
		int y = Math.min(CompassMath.byDistance(distFraction, railY, farY), laneBottom - 1 - (largest - largest / 2));
		int alpha = (int) Math.round(edge * appear * colorAlpha);
		return new int[]{y, size, alpha};
	}

	/**
	 * Same-colour markers within DEDUPE_PX of each other share this key, so a
	 * crowd draws one dot. x/3, y/3 and the RGB sit in separate bit ranges,
	 * which keeps keys distinct while x and y are non-negative (they are:
	 * positions inside the strip). Alpha is ignored, so two colours that
	 * differ only in alpha count as one.
	 */
	static long dedupeCell(int x, int y, int rgb)
	{
		return ((long) (x / DEDUPE_PX) << 40) | ((long) (y / DEDUPE_PX) << 24) | (rgb & 0xFFFFFFL);
	}

	/** Draws the strip at UI size, leaving the graphics transform as it found it. */
	private void drawScaled(Graphics2D graphics, int stripWidth, double scale)
	{
		AffineTransform previous = graphics.getTransform();
		graphics.scale(scale, scale);
		drawStrip(graphics, stripWidth);
		graphics.setTransform(previous);
	}

	/** Edge-faded alpha (0..1) for a strip feature at this bearing; 0 when off the strip. */
	private static double stripAlpha(double bearing, double heading)
	{
		double fraction = CompassMath.screenOffsetFraction(CompassMath.signedDeltaDegrees(bearing, heading), HALF_SPAN_DEG);
		return Math.abs(fraction) > 1.0 ? 0 : CompassMath.edgeAlpha(fraction, FADE_ZONE);
	}

	private static int stripX(double bearing, double heading, int centerX, int halfWidth)
	{
		double fraction = CompassMath.screenOffsetFraction(CompassMath.signedDeltaDegrees(bearing, heading), HALF_SPAN_DEG);
		return centerX + (int) Math.round(fraction * halfWidth);
	}

	/**
	 * Wooden scroll rollers over both ends: a dark rounded bar with a lighter,
	 * horizontally shaded core, so it reads as a cylinder. Both are cut to
	 * the strip's shape (StripGeometry), so they never stick out past it.
	 */
	private static void drawRollers(Graphics2D graphics, CompassTheme theme, StripGeometry g, int alpha)
	{
		int rw = g.rollerWidth();
		Color dark = Palette.withAlpha(theme.rollerDark(), alpha);
		Color light = Palette.withAlpha(theme.rollerLight(), alpha);
		Paint previous = graphics.getPaint();
		for (int i = 0; i < 2; i++)
		{
			int x = g.rollerX(i);
			graphics.setColor(dark);
			graphics.fill(g.roller(i));
			// ponytail: one gradient allocated per roller per frame, Scroll only;
			// cache it on (theme, alpha, x) if a profile ever shows it.
			graphics.setPaint(new LinearGradientPaint(x + 1f, 0f, x + rw - 1f, 0f,
				new float[]{0f, 0.45f, 1f}, new Color[]{dark, light, dark}));
			graphics.fill(g.rollerCore(i));
			graphics.setPaint(previous);
		}
	}

	private void drawStrip(Graphics2D graphics, int stripWidth)
	{
		int halfWidth = stripWidth / 2;
		int centerX = halfWidth;

		graphics.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
		graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

		// Opacity starts at the theme's default (Wayfarer 42%, the others solid).
		// For Wayfarer, 54% is the lowest at which its SNOW_WHITE labels clear
		// 4.5:1 over bright stone, sand, fog and dark ground alike
		// (contrast-sweep, 2026-09-26: 4.52:1 worst case at 54%, 4.24 at 52%; 31% fell
		// to ~1.6:1). Below that is the player's call, and the setting says so.
		CompassTheme theme = config.theme();
		int surfaceAlpha = config.backgroundOpacity() * 255 / 100;
		graphics.setColor(Palette.withAlpha(theme.surface(), surfaceAlpha));
		StripShape shape = config.shape();
		if (geometry == null || !geometry.matches(shape, stripWidth, stripHeight))
		{
			geometry = new StripGeometry(shape, stripWidth, stripHeight);
		}
		graphics.fill(geometry.fill());
		if (theme.outline() != null)
		{
			graphics.setColor(Palette.withAlpha(theme.outline(), surfaceAlpha));
			graphics.fill(geometry.outer());
		}
		if (theme.innerOutline() != null)
		{
			graphics.setColor(Palette.withAlpha(theme.innerOutline(), surfaceAlpha));
			graphics.fill(geometry.inner());
		}

		double heading = CompassMath.bearingDegrees(client.getCameraYaw());

		// Bold for N/E/S/W, regular for the rest: weight carries the
		// hierarchy. The small font was tried and dropped — its W is a pixel
		// shorter than its N and S (7 vs 8px, measured), so NW and SW sagged.
		Font cardinalFont = FontManager.getRunescapeBoldFont();
		Font intercardinalFont = FontManager.getRunescapeFont();

		// Draw order, bottom to top: minor ticks, markers, then the eight
		// direction labels. Labels go last so a marker passing through the
		// letter band slides behind the heading instead of covering it.
		for (int bearing = 0; bearing < 360; bearing += MINOR_TICK_STEP_DEG)
		{
			if (bearing % 45 == 0)
			{
				continue; // labelled bearings carry a letter instead of a tick
			}
			double alpha = stripAlpha(bearing, heading);
			if (alpha <= 0)
			{
				continue;
			}
			int x = stripX(bearing, heading, centerX, halfWidth);
			graphics.setColor(Palette.withAlpha(theme.ticks(), (int) (80 * alpha)));
			graphics.drawLine(x, LABEL_BAND_MID - 3, x, LABEL_BAND_MID + 3);
		}

		// Each marker kind and icon group checks its own toggle inside.
		renderMarkers(graphics, heading, centerX, halfWidth);

		for (int i = 0; i < DIRECTION_LABELS.length; i++)
		{
			int bearing = i * 45;
			double alpha = stripAlpha(bearing, heading);
			if (alpha <= 0)
			{
				continue;
			}
			String label = DIRECTION_LABELS[i];
			// Both at full strength: dimming the intercardinals would drop
			// them back under 4.5:1, so weight carries the hierarchy instead.
			graphics.setFont(i % 2 == 0 ? cardinalFont : intercardinalFont);
			FontMetrics fm = graphics.getFontMetrics();
			int strength = 255;
			int x = stripX(bearing, heading, centerX, halfWidth) - fm.stringWidth(label) / 2;
			int y = LABEL_BAND_MID + fm.getAscent() / 2 - 1;
			if (theme.letterShadow())
			{
				graphics.setColor(Palette.withAlpha(Palette.WARM_BLACK, (int) (strength * alpha)));
				graphics.drawString(label, x + 1, y + 1);
			}
			graphics.setColor(Palette.withAlpha(theme.letters(), (int) (strength * alpha)));
			graphics.drawString(label, x, y);
		}

		if (theme.rollers())
		{
			drawRollers(graphics, theme, geometry, surfaceAlpha);
		}

		// Fixed center caret just below the strip, pointing up at the
		// current heading, in the theme's single accent, reserved for
		// "where you are pointing" (see Palette).
		graphics.setColor(Palette.withAlpha(theme.caret(), CARET_ALPHA));
		graphics.drawLine(centerX, stripHeight + CARET_GAP, centerX, stripHeight + CARET_GAP + CARET_LENGTH);
	}

	/**
	 * Everything a marker needs that is the same for every marker in a
	 * frame. With distance-as-height or -as-size off, near and far are the
	 * same value, so the distance mapping is a no-op rather than a branch.
	 */
	private static final class Frame
	{
		final double heading;
		final LocalPoint me;
		/** Range in local units: the cutoff, and the scale for height and size. */
		final int rangeLocal;
		final int centerX;
		final int halfWidth;
		/** This frame's settings and camera zoom, for markerLook. */
		final boolean byHeight;
		final boolean bySize;
		final boolean shrink;
		final double zoomIn;

		Frame(double heading, LocalPoint me, int rangeLocal, int centerX, int halfWidth,
			boolean byHeight, boolean bySize, boolean shrink, double zoomIn)
		{
			this.heading = heading;
			this.me = me;
			this.rangeLocal = rangeLocal;
			this.centerX = centerX;
			this.halfWidth = halfWidth;
			this.byHeight = byHeight;
			this.bySize = bySize;
			this.shrink = shrink;
			this.zoomIn = zoomIn;
		}
	}

	/**
	 * Draw order is deliberate, least urgent first: ground items (red),
	 * non-attackable NPCs (yellow), other players (white), team capes (blue),
	 * chat channel (purple), clan (orange), friends (green),
	 * attackable NPCs (cyan) last — a threat marker is never buried under a crowd.
	 *
	 * Only NPCs the minimap itself would draw are marked. Some content
	 * uses invisible NPCs to drive mechanics; the minimap hides those and
	 * so must this, or the strip becomes a mechanic indicator.
	 *
	 * Likewise when content hides or locks the minimap (any nonzero
	 * MINIMAP_STATE), no markers are drawn at all: RuneLite forbids unhiding
	 * hidden interface components, and markers would show what the hidden
	 * minimap is withholding. The player's own "hide minimap" option is a
	 * different varbit and leaves markers on.
	 */
	private void renderMarkers(Graphics2D graphics, double heading, int centerX, int halfWidth)
	{
		Player local = client.getLocalPlayer();
		if (local == null || client.getVarbitValue(VarbitID.MINIMAP_STATE) != 0)
		{
			return;
		}
		LocalPoint me = mainWorldLocation(local);
		if (me == null)
		{
			return;
		}
		boolean shrink = config.shrinkWhenZoomedOut();
		Frame frame = new Frame(heading, me, config.nearbyRange() * LOCAL_TILE_SIZE, centerX, halfWidth,
			config.distanceAsHeight(), config.distanceAsSize(), shrink, shrink ? zoomIn() : 1.0);

		long now = System.nanoTime();
		frameSeconds = lastFrameNanos == 0 ? 0 : Math.min(MAX_FRAME_SECONDS, (now - lastFrameNanos) / 1e9);
		lastFrameNanos = now;
		frameNumber++;
		occupied.clear();
		occupiedIcons.clear();
		clockSeconds += frameSeconds;

		// Actors live in the main world view or aboard a boat (Sailing), each
		// boat being its own world view. Scan them all; positions are carried
		// into main-world coordinates by mainWorldLocation.
		// ponytail: ground items are still top-level only (GroundItemTiles).
		WorldView world = client.getTopLevelWorldView();
		views.clear();
		views.add(world);
		for (WorldEntity boat : world.worldEntities())
		{
			if (boat != null && boat.getWorldView() != null)
			{
				views.add(boat.getWorldView());
			}
		}

		// Map icons first, so the dots draw over them.
		drawIcons(graphics, frame, world.getPlane());

		if (config.showItems())
		{
			Color itemColor = config.itemColor();
			int plane = world.getPlane();
			for (Tile tile : groundItems.tiles())
			{
				// The minimap only shows items on your own floor.
				if (tile.getPlane() == plane)
				{
					drawMarker(graphics, frame, tile, tile.getLocalLocation(), itemColor);
				}
			}
		}

		boolean showMonsters = config.showMonsters();
		boolean showNpcs = config.showNpcs();
		Color npcColor = config.npcColor();
		threats.clear();
		for (WorldView view : views)
		{
			for (NPC npc : view.npcs())
			{
				if (npc == null || npc.isDead())
				{
					continue;
				}
				NPCComposition composition = npc.getTransformedComposition();
				if (composition == null || !composition.isMinimapVisible())
				{
					continue;
				}
				if (npc.getCombatLevel() > 0)
				{
					if (showMonsters)
					{
						threats.add(npc);
					}
				}
				else if (showNpcs)
				{
					drawMarker(graphics, frame, npc, mainWorldLocation(npc), npcColor);
				}
			}
		}
		shownKinds.clear();
		addIf(shownKinds, config.showPlayers(), PlayerMarkers.Kind.PLAYER);
		addIf(shownKinds, config.showTeam(), PlayerMarkers.Kind.TEAM);
		addIf(shownKinds, config.showChat(), PlayerMarkers.Kind.CHAT);
		addIf(shownKinds, config.showClan(), PlayerMarkers.Kind.CLAN);
		addIf(shownKinds, config.showFriends(), PlayerMarkers.Kind.FRIEND);
		if (!shownKinds.isEmpty() && !PvpAreas.hidesPlayers(
			client.getVarbitValue(VarbitID.INSIDE_WILDERNESS) == 1,
			client.getVarbitValue(VarbitID.PVP_AREA_CLIENT) == 1,
			client.getWorldType()))
		{
			int myTeam = local.getTeam();
			for (WorldView view : views)
			{
				for (Player player : view.players())
				{
					if (player == null || player == local)
					{
						continue;
					}
					PlayerMarkers.Kind kind = PlayerMarkers.kindOf(player.isFriend(),
						player.isClanMember(), player.isFriendsChatMember(),
						PlayerMarkers.sameTeam(myTeam, player.getTeam()), shownKinds);
					if (kind != null)
					{
						playersByKind.computeIfAbsent(kind, k -> new ArrayList<>()).add(player);
					}
				}
			}
			for (Map.Entry<PlayerMarkers.Kind, List<Player>> group : playersByKind.entrySet())
			{
				Color color = playerColor(group.getKey());
				for (Player player : group.getValue())
				{
					drawMarker(graphics, frame, player, mainWorldLocation(player), color);
				}
				group.getValue().clear();
			}
		}
		Color monsterColor = config.monsterColor();
		for (NPC threat : threats)
		{
			drawMarker(graphics, frame, threat, mainWorldLocation(threat), monsterColor);
		}
		threats.clear();
		shownBearings.values().removeIf(s -> s.frame != frameNumber);
	}

	/**
	 * How far the camera is zoomed in: 0 all the way out, 1 all the way in.
	 * Reads the same client values RuneLite's Camera plugin adjusts, and
	 * the live limits rather than fixed numbers, so an extended zoom range
	 * still maps to 0..1. A higher zoom value is further in (the Camera
	 * plugin widens the outer limit by lowering MIN).
	 * ponytail: BIG is taken to be the resizable-mode value and SMALL the
	 * fixed-mode one from their names; if zoom does nothing in one mode,
	 * swap them.
	 */
	private double zoomIn()
	{
		boolean resized = client.isResized();
		int zoom = client.getVarcIntValue(resized ? VarClientID.CAMERA_ZOOM_BIG : VarClientID.CAMERA_ZOOM_SMALL);
		int min = client.getVarcIntValue(resized ? VarClientID.CAMERA_ZOOM_BIG_MIN : VarClientID.CAMERA_ZOOM_SMALL_MIN);
		int max = client.getVarcIntValue(resized ? VarClientID.CAMERA_ZOOM_BIG_MAX : VarClientID.CAMERA_ZOOM_SMALL_MAX);
		if (max <= min)
		{
			return 0;
		}
		return (zoom - min) / (double) (max - min);
	}

	/**
	 * This marker's shown bearing: eased toward the true bearing, or
	 * snapped (and faded back in) when the true bearing flips. A marker new
	 * this frame starts at its true bearing and fades in.
	 */
	private ShownBearing track(Object key, double trueBearing)
	{
		ShownBearing s = shownBearings.get(key);
		if (s == null)
		{
			s = new ShownBearing();
			s.bearing = trueBearing;
			s.born = clockSeconds;
			shownBearings.put(key, s);
		}
		else if (CompassMath.isFlip(s.bearing, trueBearing, MARKER_SNAP_DEG))
		{
			s.bearing = trueBearing;
			s.born = clockSeconds;
		}
		else
		{
			s.bearing = CompassMath.smoothBearing(s.bearing, trueBearing, frameSeconds, MARKER_EASE_SECONDS, MARKER_MAX_DEG_PER_SEC);
		}
		s.frame = frameNumber;
		return s;
	}

	private static void addIf(Set<PlayerMarkers.Kind> kinds, boolean on, PlayerMarkers.Kind kind)
	{
		if (on)
		{
			kinds.add(kind);
		}
	}

	private Color playerColor(PlayerMarkers.Kind kind)
	{
		switch (kind)
		{
			case FRIEND:
				return config.friendColor();
			case CLAN:
				return config.clanColor();
			case CHAT:
				return config.chatColor();
			case TEAM:
				return config.teamColor();
			default:
				return config.playerColor();
		}
	}

	private boolean anyIconGroupShown()
	{
		for (IconGroup group : IconGroup.values())
		{
			if (showGroup(group))
			{
				return true;
			}
		}
		return false;
	}

	private boolean showGroup(IconGroup group)
	{
		switch (group)
		{
			case BANKS:
				return config.showBanks();
			case ALTARS:
				return config.showAltars();
			case SHOPS:
				return config.showShops();
			case RARE_TREES:
				return config.showRareTrees();
			case TRANSPORT:
				return config.showTransport();
			case SKILLING:
				return config.showSkilling();
			case MINIGAMES:
				return config.showMinigames();
			case SLAYER:
				return config.showSlayer();
			case QUESTS:
				return config.showQuests();
			case DUNGEONS:
				return config.showDungeons();
			case SERVICES:
				return config.showServices();
			default:
				return false;
		}
	}

	/**
	 * Minimap icons in their direction. Landmarks, so they reach the full
	 * Range (not the zoom-narrowed one), keep one size, and carry no
	 * distance fade -- a bank 18 tiles off matters as much as one at 6.
	 */
	private void drawIcons(Graphics2D graphics, Frame frame, int plane)
	{
		for (Map.Entry<TileObject, Integer> entry : mapIcons.icons().entrySet())
		{
			TileObject object = entry.getKey();
			int iconId = entry.getValue();
			IconGroup group = IconGroup.forCategory(mapIcons.category(iconId));
			if (group == null || !showGroup(group) || object.getPlane() != plane)
			{
				continue;
			}
			BufferedImage sprite = mapIcons.sprite(iconId);
			if (sprite != null)
			{
				drawIcon(graphics, frame, object, iconId, sprite);
			}
		}
	}

	private void drawIcon(Graphics2D graphics, Frame frame, TileObject object, int iconId, BufferedImage sprite)
	{
		LocalPoint them = object.getLocalLocation();
		if (them == null)
		{
			return;
		}
		int dxEast = them.getX() - frame.me.getX();
		int dyNorth = them.getY() - frame.me.getY();
		if (dxEast == 0 && dyNorth == 0)
		{
			return;
		}
		long distSq = (long) dxEast * dxEast + (long) dyNorth * dyNorth;
		if (distSq > (long) frame.rangeLocal * frame.rangeLocal)
		{
			return;
		}
		ShownBearing shown = track(object, CompassMath.bearingToTarget(dxEast, dyNorth));
		double fraction = CompassMath.screenOffsetFraction(
			CompassMath.signedDeltaDegrees(shown.bearing, frame.heading), HALF_SPAN_DEG);
		if (Math.abs(fraction) > 1.0)
		{
			return;
		}
		double alpha = CompassMath.edgeAlpha(fraction, FADE_ZONE)
			* CompassMath.appearFade(clockSeconds - shown.born, MARKER_FADE_IN_SECONDS);
		if (alpha <= 0)
		{
			return;
		}
		int x = frame.centerX + (int) Math.round(fraction * frame.halfWidth);
		if (!occupiedIcons.add(((long) (x / ICON_DEDUPE_PX) << 32) | (iconId & 0xFFFFFFFFL)))
		{
			return;
		}
		int width = Math.max(1, sprite.getWidth() * iconSize / Math.max(1, sprite.getHeight()));
		Composite previous = graphics.getComposite();
		graphics.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, (float) Math.min(1.0, alpha)));
		graphics.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		graphics.drawImage(sprite, x - width / 2, iconTopY, width, iconSize, null);
		graphics.setComposite(previous);
	}

	/**
	 * An actor's position in top-level world coordinates. Aboard a boat
	 * (Sailing), an actor lives in the boat's own world view, whose local
	 * coordinates mean nothing against the main world, so the point is
	 * carried through the boat's WorldEntity first.
	 */
	private LocalPoint mainWorldLocation(Actor actor)
	{
		LocalPoint lp = actor.getLocalLocation();
		WorldView view = actor.getWorldView();
		if (lp == null || view == null || view.isTopLevel())
		{
			return lp;
		}
		WorldEntity boat = client.getTopLevelWorldView().worldEntities().byIndex(view.getId());
		return boat == null ? null : boat.transformToMainWorld(lp);
	}

	private void drawMarker(Graphics2D graphics, Frame frame, Object key, LocalPoint them, Color color)
	{
		if (them == null)
		{
			return;
		}
		int dxEast = them.getX() - frame.me.getX();
		int dyNorth = them.getY() - frame.me.getY();
		if (dxEast == 0 && dyNorth == 0)
		{
			return;
		}
		long distSq = (long) dxEast * dxEast + (long) dyNorth * dyNorth;
		if (distSq > (long) frame.rangeLocal * frame.rangeLocal)
		{
			return;
		}

		ShownBearing shown = track(key, CompassMath.bearingToTarget(dxEast, dyNorth));
		double fraction = CompassMath.screenOffsetFraction(
			CompassMath.signedDeltaDegrees(shown.bearing, frame.heading), HALF_SPAN_DEG);
		if (Math.abs(fraction) > 1.0)
		{
			return;
		}
		double edge = CompassMath.edgeAlpha(fraction, FADE_ZONE);
		if (edge <= 0)
		{
			return;
		}

		// Solid at any distance: a see-through dot takes on the strip's colour
		// (white went grey on Gielinor) and whatever dot lies under it (a
		// friend's green went pale over a stranger's white). Distance is shown
		// by height and size instead; a near-tile fade was tried and made close
		// dots dull. Only the strip's ends and the fade-in lower it, times the
		// colour's own alpha.
		double dist = Math.sqrt((double) distSq);
		double distFraction = dist / frame.rangeLocal;
		double appear = CompassMath.appearFade(clockSeconds - shown.born, MARKER_FADE_IN_SECONDS);
		int[] look = markerLook(distFraction, frame.zoomIn, edge, appear, color.getAlpha(),
			frame.byHeight, frame.bySize, frame.shrink, markerScale);
		int y = look[0];
		int size = look[1];
		int alpha = look[2];

		int x = frame.centerX + (int) Math.round(fraction * frame.halfWidth);
		if (!occupied.add(dedupeCell(x, y, color.getRGB())))
		{
			return;
		}
		// The minimap's dots sit on a 1px black shadow; so do these, which also
		// keeps a light dot readable on the light Scroll theme.
		graphics.setColor(Palette.withAlpha(Palette.MINIMAP_SHADOW, alpha));
		graphics.fillOval(x - size / 2, y - size / 2 + 1, size, size);
		graphics.setColor(Palette.withAlpha(color, alpha));
		graphics.fillOval(x - size / 2, y - size / 2, size, size);
	}
}
