package com.wayfarer;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(WayfarerConfig.GROUP)
public interface WayfarerConfig extends Config
{
	String GROUP = "wayfarercompass";

	@ConfigSection(
		name = "Strip",
		description = "How the compass strip looks",
		position = 0
	)
	String stripSection = "strip";

	@ConfigItem(
		keyName = "shape",
		name = "Shape",
		description = "Rounded pill ends, square corners, or pointed tips",
		position = 3,
		section = stripSection
	)
	default StripShape shape()
	{
		return StripShape.PILL;
	}

	@ConfigItem(
		keyName = "length",
		name = "Length",
		description = "Shortest to longest: Dagger, Scimitar, Longsword, Godsword",
		position = 4,
		section = stripSection
	)
	default StripLength length()
	{
		return StripLength.SCIMITAR;
	}

	@ConfigItem(
		keyName = "centreOnGameView",
		name = "Centre on game view",
		description = "Pin to the true top centre of the game view. Can't be dragged while on",
		position = 5,
		section = stripSection
	)
	default boolean centreOnGameView()
	{
		return true;
	}

	@Range(min = 0, max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "backgroundOpacity",
		name = "Background opacity",
		description = "How solid the strip is. 54% or more keeps letters clear over bright scenery",
		position = 1,
		section = stripSection
	)
	default int backgroundOpacity()
	{
		return 42;
	}

	@Range(min = 50, max = 200)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "uiSize",
		name = "UI size",
		description = "Size of the whole strip. Shrinks to fit beside the minimap",
		position = 2,
		section = stripSection
	)
	default int uiSize()
	{
		return 100;
	}

	@ConfigItem(
		keyName = "theme",
		name = "Theme",
		description = "Wayfarer is minimal; Gielinor, Stone and Scroll match the game. Sets Background opacity to suit (reopen this panel to see it)",
		position = 0,
		section = stripSection
	)
	default CompassTheme theme()
	{
		return CompassTheme.WAYFARER;
	}

	@ConfigSection(
		name = "Markers",
		description = "Which way nearby things are. Only what the minimap shows; no players in the Wilderness or on PvP worlds",
		position = 1
	)
	String markersSection = "markers";

	@ConfigItem(
		keyName = "showPlayers",
		name = "Players",
		description = "Other players. Hidden in the Wilderness and on PvP worlds",
		position = 1,
		section = markersSection
	)
	default boolean showPlayers()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "playerColor",
		name = "Player colour",
		description = "Colour of player markers",
		position = 2,
		section = markersSection
	)
	default Color playerColor()
	{
		return Palette.MINIMAP_WHITE;
	}

	@ConfigItem(
		keyName = "showFriends",
		name = "Friends",
		description = "Players on your friends list. Shown even with Players off",
		position = 3,
		section = markersSection
	)
	default boolean showFriends()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "friendColor",
		name = "Friend colour",
		description = "Colour of friend markers",
		position = 4,
		section = markersSection
	)
	default Color friendColor()
	{
		return Palette.MINIMAP_GREEN;
	}

	@ConfigItem(
		keyName = "showClan",
		name = "Clan",
		description = "Members of your clan. Shown even with Players off",
		position = 5,
		section = markersSection
	)
	default boolean showClan()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "clanColor",
		name = "Clan colour",
		description = "Colour of clan markers",
		position = 6,
		section = markersSection
	)
	default Color clanColor()
	{
		return Palette.MINIMAP_ORANGE;
	}

	@ConfigItem(
		keyName = "showChat",
		name = "Chat channel",
		description = "Members of your chat channel. Shown even with Players off",
		position = 7,
		section = markersSection
	)
	default boolean showChat()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "chatColor",
		name = "Chat channel colour",
		description = "Colour of chat-channel markers",
		position = 8,
		section = markersSection
	)
	default Color chatColor()
	{
		return Palette.MINIMAP_PURPLE;
	}

	@ConfigItem(
		keyName = "showTeam",
		name = "Team cape",
		description = "Players wearing your team cape. Shown even with Players off",
		position = 9,
		section = markersSection
	)
	default boolean showTeam()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "teamColor",
		name = "Team cape colour",
		description = "Colour of team-cape markers",
		position = 10,
		section = markersSection
	)
	default Color teamColor()
	{
		return Palette.MINIMAP_BLUE;
	}

	@ConfigItem(
		keyName = "showMonsters",
		name = "Monsters",
		description = "NPCs you can attack",
		position = 11,
		section = markersSection
	)
	default boolean showMonsters()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "monsterColor",
		name = "Monster colour",
		description = "Colour of markers for NPCs you can attack",
		position = 12,
		section = markersSection
	)
	default Color monsterColor()
	{
		return Palette.MONSTER_CYAN;
	}

	@ConfigItem(
		keyName = "showNpcs",
		name = "Other NPCs",
		description = "NPCs you can't attack, such as bankers",
		position = 13,
		section = markersSection
	)
	default boolean showNpcs()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "npcColor",
		name = "Other NPC colour",
		description = "Colour of markers for NPCs you can't attack",
		position = 14,
		section = markersSection
	)
	default Color npcColor()
	{
		return Palette.MINIMAP_YELLOW;
	}

	@ConfigItem(
		keyName = "showItems",
		name = "Ground items",
		description = "Items on the ground. One dot per tile, like the minimap",
		position = 15,
		section = markersSection
	)
	default boolean showItems()
	{
		return true;
	}

	@Alpha
	@ConfigItem(
		keyName = "itemColor",
		name = "Ground item colour",
		description = "Colour of ground item markers",
		position = 16,
		section = markersSection
	)
	default Color itemColor()
	{
		return Palette.MINIMAP_RED;
	}

	@ConfigSection(
		name = "Marker display",
		description = "How far markers reach and how they are drawn",
		position = 2
	)
	String markerDisplaySection = "markerDisplay";

	@Range(min = 4, max = 50)
	@ConfigItem(
		keyName = "nearbyRange",
		name = "Range",
		description = "How far away, in tiles, things get a marker",
		position = 0,
		section = markerDisplaySection
	)
	default int nearbyRange()
	{
		return 30;
	}

	@ConfigItem(
		keyName = "distanceAsHeight",
		name = "Distance as height",
		description = "Draw markers higher the further away they are",
		position = 1,
		section = markerDisplaySection
	)
	default boolean distanceAsHeight()
	{
		return true;
	}

	@ConfigItem(
		keyName = "distanceAsSize",
		name = "Distance as size",
		description = "Draw markers smaller the further away they are",
		position = 2,
		section = markerDisplaySection
	)
	default boolean distanceAsSize()
	{
		return false;
	}

	@ConfigItem(
		keyName = "shrinkWhenZoomedOut",
		name = "Shrink when zoomed out",
		description = "Draw markers smaller when the camera is zoomed out",
		position = 3,
		section = markerDisplaySection
	)
	default boolean shrinkWhenZoomedOut()
	{
		return false;
	}

	@Range(min = 50, max = 200)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "markerSize",
		name = "Marker size",
		description = "Dot size, on top of UI size",
		position = 4,
		section = markerDisplaySection
	)
	default int markerSize()
	{
		return 100;
	}

	@ConfigSection(
		name = "Map icons",
		description = "The minimap's icons, shown in their direction",
		position = 3
	)
	String mapIconsSection = "mapIcons";

	@ConfigItem(
		keyName = "showBanks",
		name = "Banks",
		description = "Banks and the Grand Exchange",
		position = 0,
		section = mapIconsSection
	)
	default boolean showBanks()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showAltars",
		name = "Altars",
		description = "Prayer altars",
		position = 1,
		section = mapIconsSection
	)
	default boolean showAltars()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showShops",
		name = "Shops",
		description = "General stores, specialist shops and traders",
		position = 2,
		section = mapIconsSection
	)
	default boolean showShops()
	{
		return true;
	}

	@ConfigItem(
		keyName = "showRareTrees",
		name = "Rare trees",
		description = "Yews, magic trees and other rare trees",
		position = 3,
		section = mapIconsSection
	)
	default boolean showRareTrees()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showTransport",
		name = "Transport",
		description = "Transportation, house portals, agility shortcuts and docking points",
		position = 4,
		section = mapIconsSection
	)
	default boolean showTransport()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showSkilling",
		name = "Skilling",
		description = "Anvils, furnaces, fishing, mining and other skilling spots",
		position = 5,
		section = mapIconsSection
	)
	default boolean showSkilling()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showMinigames",
		name = "Minigames",
		description = "Minigames, raids and activities",
		position = 6,
		section = mapIconsSection
	)
	default boolean showMinigames()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showSlayer",
		name = "Slayer masters",
		description = "Slayer masters",
		position = 7,
		section = mapIconsSection
	)
	default boolean showSlayer()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showQuests",
		name = "Quests",
		description = "Quest start points",
		position = 8,
		section = mapIconsSection
	)
	default boolean showQuests()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showDungeons",
		name = "Dungeons",
		description = "Dungeon entrances",
		position = 9,
		section = mapIconsSection
	)
	default boolean showDungeons()
	{
		return false;
	}

	@ConfigItem(
		keyName = "showServices",
		name = "Services",
		description = "Tutors, the estate agent, makeovers and other services",
		position = 10,
		section = mapIconsSection
	)
	default boolean showServices()
	{
		return false;
	}

	@Range(min = 50, max = 200)
	@Units(Units.PERCENT)
	@ConfigItem(
		keyName = "iconSize",
		name = "Icon size",
		description = "Icon size, on top of UI size",
		position = 11,
		section = mapIconsSection
	)
	default int iconSize()
	{
		return 100;
	}
}
