package com.friendaliases;

import com.google.common.base.Strings;
import com.google.inject.Provides;
import java.awt.Color;
import javax.annotation.Nullable;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.Friend;
import net.runelite.api.MenuAction;
import net.runelite.api.Nameable;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.NameableNameChanged;
import net.runelite.api.events.RemovedFriend;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.WidgetUtil;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.game.chatbox.ChatboxPanelManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.ColorUtil;
import net.runelite.client.util.Text;

@Slf4j
@PluginDescriptor(
	name = "Friend Aliases",
	description = "Show a custom nickname/alias above your friends' heads instead of their username",
	tags = {"friend", "friends", "alias", "nickname", "name", "indicator", "overhead"}
)
public class FriendAliasesPlugin extends Plugin
{
	static final String CONFIG_GROUP = FriendAliasesConfig.GROUP;
	private static final String KEY_PREFIX = "alias_";
	private static final int CHARACTER_LIMIT = 32;
	private static final String SET_ALIAS = "Set Alias";
	private static final String EDIT_ALIAS = "Edit Alias";
	private static final String ALIAS_PROMPT_FORMAT = "%s's Alias<br>" +
		ColorUtil.prependColorTag("(Limit %s Characters, clear to remove)", new Color(0, 0, 170));

	@Inject
	private Client client;

	@Inject
	private ConfigManager configManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private FriendAliasesOverlay overlay;

	@Inject
	private ChatboxPanelManager chatboxPanelManager;

	@Inject
	private FriendAliasesConfig config;

	@Provides
	FriendAliasesConfig getConfig(ConfigManager configManager)
	{
		return configManager.getConfig(FriendAliasesConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
	}

	/**
	 * Get the alias for a display name, or null if none is set.
	 */
	@Nullable
	String getAlias(String displayName)
	{
		if (Strings.isNullOrEmpty(displayName))
		{
			return null;
		}
		return configManager.getConfiguration(CONFIG_GROUP, KEY_PREFIX + Text.toJagexName(displayName));
	}

	/**
	 * Set an alias, or unset it by passing a null/empty value.
	 */
	private void setAlias(String displayName, String alias)
	{
		final String key = KEY_PREFIX + Text.toJagexName(displayName);
		if (Strings.isNullOrEmpty(alias))
		{
			configManager.unsetConfiguration(CONFIG_GROUP, key);
		}
		else
		{
			configManager.setConfiguration(CONFIG_GROUP, key, alias);
		}
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		final int groupId = WidgetUtil.componentToInterface(event.getActionParam1());

		// Add the alias option to the "Message" entry on the friends list
		if (groupId == InterfaceID.FRIENDS && event.getOption().equals("Message"))
		{
			// Friends list names have color tags
			final String displayName = Text.toJagexName(Text.removeTags(event.getTarget()));
			final boolean hasAlias = getAlias(displayName) != null;

			client.createMenuEntry(-1)
				.setOption(hasAlias ? EDIT_ALIAS : SET_ALIAS)
				.setType(MenuAction.RUNELITE)
				.setTarget(event.getTarget()) // preserve color codes
				.onClick(e ->
				{
					final String sanitized = Text.toJagexName(Text.removeTags(e.getTarget()));
					final String current = getAlias(sanitized);

					chatboxPanelManager.openTextInput(String.format(ALIAS_PROMPT_FORMAT, sanitized, CHARACTER_LIMIT))
						.value(Strings.nullToEmpty(current))
						.onDone((content) ->
						{
							if (content == null)
							{
								return;
							}

							content = Text.removeTags(content).trim();
							if (content.length() > CHARACTER_LIMIT)
							{
								content = content.substring(0, CHARACTER_LIMIT);
							}
							log.debug("Set alias for '{}': '{}'", sanitized, content);
							setAlias(sanitized, content);
						}).build();
				});
		}
	}

	@Subscribe
	public void onNameableNameChanged(NameableNameChanged event)
	{
		final Nameable nameable = event.getNameable();
		if (!(nameable instanceof Friend))
		{
			return;
		}

		final String name = nameable.getName();
		final String prevName = nameable.getPrevName();
		if (name == null || prevName == null)
		{
			return;
		}

		// Migrate the alias to the friend's new display name
		final String prevAlias = getAlias(prevName);
		if (prevAlias != null && getAlias(name) == null)
		{
			log.debug("Migrating alias '{}' -> '{}'", prevName, name);
			setAlias(prevName, null);
			setAlias(name, prevAlias);
		}
	}

	@Subscribe
	public void onRemovedFriend(RemovedFriend event)
	{
		final String displayName = Text.toJagexName(event.getNameable().getName());
		log.debug("Removing alias for removed friend '{}'", displayName);
		setAlias(displayName, null);
	}
}
