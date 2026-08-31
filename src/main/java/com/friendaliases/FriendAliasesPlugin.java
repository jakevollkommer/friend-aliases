package com.friendaliases;

import com.google.common.base.Strings;
import com.google.inject.Provides;
import java.awt.Color;
import java.util.function.Consumer;
import javax.inject.Inject;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.Friend;
import net.runelite.api.GameState;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.Nameable;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOpened;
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
import net.runelite.client.util.LinkBrowser;
import net.runelite.client.events.ConfigChanged;

@PluginDescriptor(
	name = "Friend Aliases",
	description = "Show a custom nickname/alias above your friends' heads instead of their username",
	tags = {"jake", "friend", "friends", "alias", "aliases", "nickname", "nicknames", "name", "rename", "label", "indicator", "overhead", "player", "custom", "chat", "message", "pm", "login"}
)
public class FriendAliasesPlugin extends Plugin
{
	private static final String FRIENDS_LIST_MESSAGE = "Message";
	private static final String SET_ALIAS = "Set Alias";
	private static final String EDIT_ALIAS = "Edit Alias";
	private static final int ALIAS_CHARACTER_LIMIT = 32;
	private static final String ALIAS_PROMPT = "%s's Alias<br>" +
		ColorUtil.prependColorTag("(Limit %s Characters, clear to remove)", new Color(0, 0, 170));
	private static final String LOOKUP_OPTION = "Lookup";
	private static final String TAKEOVER_KEY = "takeoverPlayerIndicators";
	private static final String NUDGE_SHOWN_KEY = "overlapNudgeShown";
	private static final String NUDGE_MESSAGE = "Friend Aliases: Player Indicators is also drawing friend names. " +
		"Enable 'Take Over Player Indicators' in the Friend Aliases settings to avoid overlapping labels.";

	@Inject
	private Client client;

	@Inject
	private FriendAliasesConfig config;

	@Inject
	private ConfigManager configManager;

	@Inject
	private PlayerIndicatorsTakeover takeover;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private FriendAliasesOverlay overlay;

	@Inject
	private ChatboxPanelManager chatboxPanelManager;

	@Inject
	private AliasStore aliasStore;

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!FriendAliasesConfig.GROUP.equals(event.getGroup()) || event.getNewValue() == null)
		{
			return;
		}

		if (TAKEOVER_KEY.equals(event.getKey()))
		{
			if (Boolean.parseBoolean(event.getNewValue()))
			{
				takeover.apply();
				return;
			}

			takeover.restore();
			return;
		}

		// The config panel cannot host real buttons, so the Feedback "buttons" are checkboxes
		// that act as buttons: any click of the box, tick or untick, opens the link.
		if ("suggestButton".equals(event.getKey()))
		{
			LinkBrowser.browse("https://github.com/jakevollkommer/friend-aliases/issues");
			return;
		}

		if ("supportButton".equals(event.getKey()))
		{
			LinkBrowser.browse("https://ko-fi.com/jakevollkommer");
		}
	}

	@Provides
	FriendAliasesConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(FriendAliasesConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);

		if (config.takeoverPlayerIndicators())
		{
			takeover.apply();
		}
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		takeover.restore();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.LOGGED_IN)
		{
			maybeNudgeAboutOverlap();
		}
	}

	private void maybeNudgeAboutOverlap()
	{
		if (config.takeoverPlayerIndicators() || nudgeAlreadyShown() || !playerIndicatorsDrawsFriendNames())
		{
			return;
		}

		configManager.setConfiguration(FriendAliasesConfig.GROUP, NUDGE_SHOWN_KEY, true);
		client.addChatMessage(ChatMessageType.CONSOLE, "", NUDGE_MESSAGE, null);
	}

	private boolean nudgeAlreadyShown()
	{
		return Boolean.TRUE.equals(configManager.getConfiguration(FriendAliasesConfig.GROUP, NUDGE_SHOWN_KEY, Boolean.class));
	}

	private boolean playerIndicatorsDrawsFriendNames()
	{
		return playerIndicatorsPluginEnabled()
			&& !PlayerIndicatorsTakeover.DISABLED.equals(playerIndicatorsSetting("playerNamePosition", "ABOVE_HEAD"))
			// Only nudge for the plain ENABLED default; PVP-only highlighting is a deliberate choice
			&& "ENABLED".equals(playerIndicatorsSetting("highlightFriends", "ENABLED"));
	}

	private boolean playerIndicatorsPluginEnabled()
	{
		final String enabled = configManager.getConfiguration("runelite", "playerindicatorsplugin");
		return enabled == null || Boolean.parseBoolean(enabled);
	}

	private String playerIndicatorsSetting(String key, String defaultValue)
	{
		final String value = configManager.getConfiguration(PlayerIndicatorsTakeover.PI_GROUP, key);
		return value != null ? value : defaultValue;
	}

	@Subscribe
	public void onMenuEntryAdded(MenuEntryAdded event)
	{
		if (!isFriendsListMessage(event))
		{
			return;
		}

		final boolean hasAlias = aliasStore.get(usernameOf(event.getTarget())) != null;

		client.createMenuEntry(-1)
			.setOption(hasAlias ? EDIT_ALIAS : SET_ALIAS)
			.setType(MenuAction.RUNELITE)
			.setTarget(event.getTarget())
			.onClick(clicked -> promptForAlias(usernameOf(clicked.getTarget())));
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (!config.chatAliases())
		{
			return;
		}

		if (event.getType() == ChatMessageType.LOGINLOGOUTNOTIFICATION)
		{
			aliasLoginNotification(event);
			return;
		}

		aliasSenderName(event);
	}

	private void aliasSenderName(ChatMessage event)
	{
		final String taggedName = event.getName();
		if (Strings.isNullOrEmpty(taggedName))
		{
			return;
		}

		final String username = usernameOf(taggedName);
		final String alias = aliasStore.get(username);
		if (Strings.isNullOrEmpty(alias))
		{
			return;
		}

		event.getMessageNode().setName(replaceNameKeepingTags(taggedName, chatLabel(alias, username)));
	}

	private void aliasLoginNotification(ChatMessage event)
	{
		final String message = event.getMessage();
		final int suffixStart = message.indexOf(" has logged");
		if (suffixStart == -1)
		{
			return;
		}

		final String username = usernameOf(message.substring(0, suffixStart));
		final String alias = aliasStore.get(username);
		if (Strings.isNullOrEmpty(alias))
		{
			return;
		}

		event.getMessageNode().setValue(chatLabel(alias, username) + message.substring(suffixStart));
	}

	private String chatLabel(String alias, String username)
	{
		return config.showRealName() ? alias + " (" + username + ")" : alias;
	}

	// Preserve every tag (mod crowns, friends chat ranks, color wrapping) in place and swap
	// only the visible name text. Menu targets can close with tags like </col>, so appending
	// after the last tag would put the label outside the name.
	private static String replaceNameKeepingTags(String taggedName, String label)
	{
		final StringBuilder rebuilt = new StringBuilder();
		boolean insideTag = false;
		boolean labelInserted = false;

		for (int index = 0; index < taggedName.length(); index++)
		{
			final char character = taggedName.charAt(index);
			insideTag |= character == '<';
			if (insideTag)
			{
				rebuilt.append(character);
				insideTag = character != '>';
				continue;
			}

			if (!labelInserted)
			{
				rebuilt.append(label);
				labelInserted = true;
			}
		}

		if (!labelInserted)
		{
			rebuilt.append(label);
		}
		return rebuilt.toString();
	}

	// The Hiscores plugin builds its chat "Lookup" entry from the chat line's name, which is
	// the alias once we've rewritten the message node. Relabel the entry and redirect the
	// lookup so it targets the actual player.
	@Subscribe
	public void onMenuOpened(MenuOpened event)
	{
		if (!config.chatAliases())
		{
			return;
		}

		for (MenuEntry entry : event.getMenuEntries())
		{
			redirectLookupToRealUsername(entry);
		}
	}

	private void redirectLookupToRealUsername(MenuEntry entry)
	{
		if (entry.getType() != MenuAction.RUNELITE || !LOOKUP_OPTION.equals(entry.getOption()))
		{
			return;
		}

		final String username = usernameBehindChatLabel(Text.removeTags(entry.getTarget()));
		if (username == null)
		{
			return;
		}

		final Consumer<MenuEntry> hiscoreLookup = entry.onClick();
		if (hiscoreLookup == null)
		{
			// No click handler to redirect, so the target itself must carry the real username
			entry.setTarget(replaceNameKeepingTags(entry.getTarget(), username));
			return;
		}

		entry.setTarget(replaceNameKeepingTags(entry.getTarget(), aliasStore.get(username) + " (" + username + ")"));
		entry.onClick(clicked ->
		{
			clicked.setTarget(replaceNameKeepingTags(clicked.getTarget(), username));
			hiscoreLookup.accept(clicked);
		});
	}

	private String usernameBehindChatLabel(String label)
	{
		final String parenthesizedUsername = usernameFromShowRealNameLabel(label);
		if (parenthesizedUsername != null)
		{
			return parenthesizedUsername;
		}

		return aliasStore.usernameForAlias(label);
	}

	// Undoes chatLabel's "alias (username)" form; returns null if the label isn't one of ours
	private String usernameFromShowRealNameLabel(String label)
	{
		final int usernameStart = label.lastIndexOf(" (");
		if (usernameStart == -1 || !label.endsWith(")"))
		{
			return null;
		}

		final String username = label.substring(usernameStart + 2, label.length() - 1);
		final String alias = label.substring(0, usernameStart);
		return alias.equals(aliasStore.get(username)) ? username : null;
	}

	@Subscribe
	public void onNameableNameChanged(NameableNameChanged event)
	{
		final Nameable nameable = event.getNameable();
		if (nameable instanceof Friend && nameable.getPrevName() != null && nameable.getName() != null)
		{
			aliasStore.rename(nameable.getPrevName(), nameable.getName());
		}
	}

	@Subscribe
	public void onRemovedFriend(RemovedFriend event)
	{
		aliasStore.remove(event.getNameable().getName());
	}

	private void promptForAlias(String username)
	{
		chatboxPanelManager.openTextInput(String.format(ALIAS_PROMPT, username, ALIAS_CHARACTER_LIMIT))
			.value(Strings.nullToEmpty(aliasStore.get(username)))
			.onDone(input -> { saveAlias(username, input); })
			.build();
	}

	private void saveAlias(String username, String input)
	{
		if (input == null)
		{
			return;
		}

		final String alias = Text.removeTags(input).trim();
		aliasStore.set(username, alias.substring(0, Math.min(alias.length(), ALIAS_CHARACTER_LIMIT)));
	}

	private static boolean isFriendsListMessage(MenuEntryAdded event)
	{
		return WidgetUtil.componentToInterface(event.getActionParam1()) == InterfaceID.FRIENDS
			&& event.getOption().equals(FRIENDS_LIST_MESSAGE);
	}

	private static String usernameOf(String menuTarget)
	{
		return Text.toJagexName(Text.removeTags(menuTarget));
	}
}
