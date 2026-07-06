package com.friendaliases;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Value;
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
	private static final int ABOVE_HEAD_MARGIN = 40;
	private static final int MODEL_RIGHT_MARGIN = 10;

	private final Client client;
	private final FriendAliasesConfig config;
	private final AliasStore aliasStore;

	@Inject
	private FriendAliasesOverlay(Client client, FriendAliasesConfig config, AliasStore aliasStore)
	{
		this.client = client;
		this.config = config;
		this.aliasStore = aliasStore;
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

		renderFriends(graphics, top);
		for (WorldView sub : top.worldViews())
		{
			renderFriends(graphics, sub);
		}
		return null;
	}

	private void renderFriends(Graphics2D graphics, WorldView worldView)
	{
		for (Player player : worldView.players())
		{
			final OverheadLabel label = labelFor(player, worldView);
			if (label != null)
			{
				draw(graphics, player, label);
			}
		}
	}

	private OverheadLabel labelFor(Player player, WorldView worldView)
	{
		if (player == null || player.getName() == null || !player.isFriend())
		{
			return null;
		}

		final LocalPoint location = player.getLocalLocation();
		if (location == null || !worldView.contains(location))
		{
			return null;
		}

		final String username = Text.sanitize(player.getName());
		final String alias = aliasStore.get(username);

		if (alias != null)
		{
			final String text = config.showRealName() ? alias + " (" + username + ")" : alias;
			return new OverheadLabel(text, config.aliasColor());
		}

		if (config.labelFriendsWithoutAlias())
		{
			return new OverheadLabel(username, config.friendNameColor());
		}

		return null;
	}

	private void draw(Graphics2D graphics, Player player, OverheadLabel label)
	{
		final Point anchor = anchorFor(graphics, player, label.getText());
		if (anchor != null)
		{
			OverlayUtil.renderTextLocation(graphics, anchor, label.getText(), label.getColor());
		}
	}

	private Point anchorFor(Graphics2D graphics, Player player, String text)
	{
		final AliasNameLocation position = config.namePosition();
		final int zOffset = zOffsetFor(position, player);

		if (position != AliasNameLocation.MODEL_RIGHT)
		{
			return player.getCanvasTextLocation(graphics, text, zOffset);
		}

		final Point modelEdge = player.getCanvasTextLocation(graphics, "", zOffset);
		return modelEdge == null
			? null
			: new Point(modelEdge.getX() + MODEL_RIGHT_MARGIN, modelEdge.getY());
	}

	private static int zOffsetFor(AliasNameLocation position, Player player)
	{
		switch (position)
		{
			case MODEL_CENTER:
			case MODEL_RIGHT:
				return player.getLogicalHeight() / 2;
			default:
				return player.getLogicalHeight() + ABOVE_HEAD_MARGIN;
		}
	}

	@Value
	private static class OverheadLabel
	{
		String text;
		Color color;
	}
}
