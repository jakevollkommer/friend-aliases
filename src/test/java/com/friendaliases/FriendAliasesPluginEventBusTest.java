package com.friendaliases;

import net.runelite.client.eventbus.EventBus;
import org.junit.Test;

public class FriendAliasesPluginEventBusTest
{
	// EventBus.register throws IllegalArgumentException for any @Subscribe method
	// not named on<EventName>, which would kill the plugin the moment it is enabled.
	@Test
	public void subscribersFollowEventBusNamingRules()
	{
		new EventBus().register(new FriendAliasesPlugin());
	}
}
