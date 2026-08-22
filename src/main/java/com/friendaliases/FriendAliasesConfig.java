package com.friendaliases;

import java.awt.Color;
import net.runelite.client.config.Alpha;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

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
		description = "Also draw the real name above friends who don't have an alias set",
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
		keyName = "chatAliases",
		name = "Aliases in Chat",
		description = "Show aliases in the chatbox: message senders, private messages, and login notifications",
		position = 5
	)
	default boolean chatAliases()
	{
		return true;
	}

	@ConfigItem(
		keyName = "takeoverPlayerIndicators",
		name = "Take Over Player Indicators",
		description = "Turn off Player Indicators' overhead names so they never overlap.<br>" +
			"Your Player Indicators settings are restored when this is turned off.",
		position = 6
	)
	default boolean takeoverPlayerIndicators()
	{
		return false;
	}

	@ConfigSection(
		name = "Feedback",
		description = "Suggestions, bug reports, and support",
		position = 99
	)
	String feedbackSection = "feedbackSection";

	@ConfigItem(
		keyName = "suggestButton",
		name = "Suggest a feature",
		description = "Have an idea or found a bug? Click the box to open the GitHub issues page",
		section = feedbackSection,
		position = 0
	)
	default boolean suggestButton()
	{
		return false;
	}

	@ConfigItem(
		keyName = "supportButton",
		name = "Buy me a coffee ❤",
		description = "Enjoying the plugin? Click the box to open the Ko-fi page",
		section = feedbackSection,
		position = 1
	)
	default boolean supportButton()
	{
		return false;
	}
}
