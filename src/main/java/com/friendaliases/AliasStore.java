package com.friendaliases;

import com.google.common.base.Strings;
import javax.annotation.Nullable;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.util.Text;

/**
 * Persists a friend's alias keyed by their normalised username.
 */
@Singleton
class AliasStore
{
	private static final String KEY_PREFIX = "alias_";
	private static final String ALIAS_KEYS_PREFIX = FriendAliasesConfig.GROUP + "." + KEY_PREFIX;

	private final ConfigManager configManager;

	@Inject
	AliasStore(ConfigManager configManager)
	{
		this.configManager = configManager;
	}

	@Nullable
	String get(String username)
	{
		if (Strings.isNullOrEmpty(username))
		{
			return null;
		}
		return configManager.getConfiguration(FriendAliasesConfig.GROUP, keyFor(username));
	}

	void set(String username, String alias)
	{
		if (Strings.isNullOrEmpty(alias))
		{
			remove(username);
			return;
		}
		configManager.setConfiguration(FriendAliasesConfig.GROUP, keyFor(username), alias);
	}

	/**
	 * Finds the username behind an alias, for undoing an alias shown in the UI.
	 * If two friends share an alias, the first match wins.
	 */
	@Nullable
	String usernameForAlias(String alias)
	{
		if (Strings.isNullOrEmpty(alias))
		{
			return null;
		}

		return configManager.getConfigurationKeys(ALIAS_KEYS_PREFIX).stream()
			.map(configKey -> configKey.substring(ALIAS_KEYS_PREFIX.length()))
			.filter(username -> alias.equals(get(username)))
			.findFirst()
			.orElse(null);
	}

	void remove(String username)
	{
		configManager.unsetConfiguration(FriendAliasesConfig.GROUP, keyFor(username));
	}

	void rename(String oldUsername, String newUsername)
	{
		final String alias = get(oldUsername);
		if (alias == null || get(newUsername) != null)
		{
			return;
		}
		remove(oldUsername);
		set(newUsername, alias);
	}

	private static String keyFor(String username)
	{
		return KEY_PREFIX + Text.toJagexName(username);
	}
}
