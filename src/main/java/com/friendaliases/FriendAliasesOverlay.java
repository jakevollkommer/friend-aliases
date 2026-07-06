package com.friendaliases;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Player;
import net.runelite.api.Point;
import net.runelite.api.WorldView;
import net.runelite.api.coords.LocalPoint;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayUtil;
import net.runelite.client.util.Text;

@Singleton
public class FriendAliasesOverlay extends Overlay
{
	private static final int ACTOR_OVERHEAD_TEXT_MARGIN = 40;
	private static final int ACTOR_HORIZONTAL_TEXT_MARGIN = 10;

	private final Client client;
	private final FriendAliasesConfig config;
	private final FriendAliasesPlugin plugin;

	@Inject
	private FriendAliasesOverlay(Client client, FriendAliasesConfig config, FriendAliasesPlugin plugin)
	{
		this.client = client;
		this.config = config;
		this.plugin = plugin;
		setPosition(OverlayPosition.DYNAMIC);
		setPriority(PRIORITY_MED);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final WorldView top = client.getTopLevelWorldView();
		if (top == null)
		{
			return null;
		}

		renderWorldView(graphics, top);
		for (WorldView sub : top.worldViews())
		{
			renderWorldView(graphics, sub);
		}
		return null;
	}

	private void renderWorldView(Graphics2D graphics, WorldView wv)
	{
		for (Player player : wv.players())
		{
			if (player == null || player.getName() == null || !player.isFriend())
			{
				continue;
			}

			final LocalPoint lp = player.getLocalLocation();
			if (lp == null || !wv.contains(lp))
			{
				continue;
			}

			final String displayName = Text.sanitize(player.getName());
			final String alias = plugin.getAlias(displayName);

			final String text;
			final Color color;
			if (alias != null)
			{
				text = config.showRealName() ? alias + " (" + displayName + ")" : alias;
				color = config.aliasColor();
			}
			else if (config.labelFriendsWithoutAlias())
			{
				text = displayName;
				color = config.friendNameColor();
			}
			else
			{
				continue;
			}

			renderName(graphics, player, text, color);
		}
	}

	private void renderName(Graphics2D graphics, Player player, String text, Color color)
	{
		final AliasNameLocation location = config.namePosition();

		final int zOffset;
		switch (location)
		{
			case MODEL_CENTER:
			case MODEL_RIGHT:
				zOffset = player.getLogicalHeight() / 2;
				break;
			default:
				zOffset = player.getLogicalHeight() + ACTOR_OVERHEAD_TEXT_MARGIN;
		}

		Point textLocation;
		if (location == AliasNameLocation.MODEL_RIGHT)
		{
			textLocation = player.getCanvasTextLocation(graphics, "", zOffset);
			if (textLocation == null)
			{
				return;
			}
			textLocation = new Point(textLocation.getX() + ACTOR_HORIZONTAL_TEXT_MARGIN, textLocation.getY());
		}
		else
		{
			textLocation = player.getCanvasTextLocation(graphics, text, zOffset);
		}

		if (textLocation == null)
		{
			return;
		}

		OverlayUtil.renderTextLocation(graphics, textLocation, text, color);
	}
}
