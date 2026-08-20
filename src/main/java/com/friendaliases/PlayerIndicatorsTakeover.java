package com.friendaliases;

import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.config.ConfigManager;

/**
 * Disables every Player Indicators highlight category that can draw an overhead name
 * on a friend, remembering each previous value so it can be restored when the
 * takeover is turned off (or this plugin shuts down).
 */
@Singleton
class PlayerIndicatorsTakeover
{
	static final String PI_GROUP = "playerindicators";
	static final String DISABLED = "DISABLED";

	// Player Indicators picks the first matching category in this priority order,
	// so all of them must be off for a friend to never get a second overhead name.
	private static final List<String> HIGHLIGHT_KEYS = List.of(
		"highlightPartyMembers",
		"highlightFriends",
		"highlightFriendsChat",
		"highlightTeamMembers",
		"highlightClanMembers"
	);

	private static final String SAVED_KEY_PREFIX = "takeoverSaved_";
	// Marker for "the key had no stored value", so restore can unset it back to the default
	private static final String SAVED_UNSET = "__unset__";

	private final ConfigManager configManager;

	@Inject
	private PlayerIndicatorsTakeover(ConfigManager configManager)
	{
		this.configManager = configManager;
	}

	void apply()
	{
		HIGHLIGHT_KEYS.forEach(this::disable);
	}

	void restore()
	{
		HIGHLIGHT_KEYS.forEach(this::restoreKey);
	}

	private void disable(String key)
	{
		// An existing saved value means a previous takeover was never restored
		// (e.g. the client was killed); keep it rather than saving our own DISABLED.
		if (savedValueOf(key) == null)
		{
			final String current = configManager.getConfiguration(PI_GROUP, key);
			configManager.setConfiguration(FriendAliasesConfig.GROUP, savedKeyFor(key),
				current != null ? current : SAVED_UNSET);
		}

		configManager.setConfiguration(PI_GROUP, key, DISABLED);
	}

	private void restoreKey(String key)
	{
		final String saved = savedValueOf(key);
		if (saved == null)
		{
			return;
		}

		configManager.unsetConfiguration(FriendAliasesConfig.GROUP, savedKeyFor(key));

		final boolean changedByUserSinceTakeover = !DISABLED.equals(configManager.getConfiguration(PI_GROUP, key));
		if (changedByUserSinceTakeover)
		{
			return;
		}

		if (SAVED_UNSET.equals(saved))
		{
			configManager.unsetConfiguration(PI_GROUP, key);
			return;
		}

		configManager.setConfiguration(PI_GROUP, key, saved);
	}

	private String savedValueOf(String key)
	{
		return configManager.getConfiguration(FriendAliasesConfig.GROUP, savedKeyFor(key));
	}

	private static String savedKeyFor(String key)
	{
		return SAVED_KEY_PREFIX + key;
	}
}
