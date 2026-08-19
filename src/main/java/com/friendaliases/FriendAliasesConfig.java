package com.friendaliases;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(FriendAliasesConfig.GROUP)
public interface FriendAliasesConfig extends Config
{
	String GROUP = "friendaliases";

	@ConfigItem(
		keyName = "namePosition",
		name = "Alias Position",
		description = "Where the alias is drawn relative to the player",
		position = 0
	)
	default AliasNameLocation namePosition()
	{
		return AliasNameLocation.ABOVE_HEAD;
	}

	@Alpha
	@ConfigItem(
		keyName = "aliasColor",
		name = "Alias Color",
		description = "Color of the alias text drawn above friends",
		position = 1
	)
	default Color aliasColor()
	{
		return new Color(0, 255, 0);
	}

	@ConfigItem(
		keyName = "showRealName",
		name = "Show Real Name",
		description = "Also show the real username in parentheses after the alias",
		position = 2
	)
	default boolean showRealName()
	{
		return false;
	}

	@ConfigItem(
		keyName = "labelFriendsWithoutAlias",
		name = "Label All Friends",
		description = "Also draw the real name above friends who don't have an alias set.<br>" +
			"Enable this and turn off 'Highlight friends' in Player Indicators so this plugin " +
			"handles all friend names (avoids the alias overlapping the real name).",
		position = 3
	)
	default boolean labelFriendsWithoutAlias()
	{
		return false;
	}

	@Alpha
	@ConfigItem(
		keyName = "friendNameColor",
		name = "Friend Name Color",
		description = "Color of the real name drawn above friends without an alias (when 'Label All Friends' is on)",
		position = 4
	)
	default Color friendNameColor()
	{
		return new Color(0, 200, 83);
	}

	@ConfigItem(
		keyName = "supportButton",
		name = "Buy me a coffee ❤",
		description = "Enjoying the plugin? Tick to open the Ko-fi page (the box unticks itself)",
		position = 99
	)
	default boolean supportButton()
	{
		return false;
	}
}
