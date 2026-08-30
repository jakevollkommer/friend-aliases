# Friend Aliases

A RuneLite plugin that lets you give your friends a custom nickname/alias, drawn above their head in-game instead of their real username.

Handy when a friend's RSN is hard to recognise, or you simply know people by a different name than the one on their account.

## Features

- **Set an alias from the friends list**, right-click any friend and choose **Set Alias** (or **Edit Alias**), then type the nickname in the chatbox input, just like the built-in Friend Notes plugin.
- **Overhead display**, the alias is drawn above that friend's head whenever they're on screen.
- **Aliases in chat**, the alias replaces the friend's name in the chatbox too: public chat, private messages (sent and received), friends chat, clan chat, and "has logged in/out" notifications. Icon decorations like friends chat ranks are kept, and the right-click **Lookup** option still looks up the real username.
- **Automatic upkeep**, aliases are stored per friend and follow them automatically if they change their display name; they're removed if you unfriend someone.
- **Optional real name**, show the real username in parentheses after the alias, e.g. `Bestie (Zezima)`.
- **Take over friend names**, optionally label *all* friends (alias or real name) so this plugin can fully replace Player Indicators' friend name display.
- **Take over Player Indicators**, one toggle that turns off Player Indicators' overhead names so nothing ever overlaps your aliases. Your Player Indicators settings are saved and restored the moment you turn it back off.

## Usage

1. Enable the **Friend Aliases** plugin.
2. Open your **friends list**, right-click a friend, and choose **Set Alias** (or **Edit Alias** if one already exists).
3. Type the nickname you want to show and press Enter. Leave it blank to remove the alias.

## Configuration

| Option | Description |
| --- | --- |
| **Alias Position** | Where the alias is drawn: above head, center of model, or right of model. |
| **Alias Color** | Color of the alias text. |
| **Show Real Name** | Also append the real username in parentheses, e.g. `Bestie (Zezima)`. Applies overhead and in chat. |
| **Aliases in Chat** | Replace friend names with their alias in the chatbox (senders, PMs, login notifications). On by default. |
| **Label All Friends** | Also draw the real name above friends who don't have an alias set. |
| **Friend Name Color** | Color of the real name drawn above non-aliased friends (when *Label All Friends* is on). |
| **Take Over Player Indicators** | Disable Player Indicators' overhead name highlights so they never overlap aliases. Settings are restored when turned off. |

## No overlap with Player Indicators

If the built-in **Player Indicators** plugin is also drawing names above heads, you'd see its label and the alias stacked on top of each other. Turn on **Take Over Player Indicators** and Friend Aliases disables every Player Indicators highlight category that draws overhead names (party, friends, friends chat, team, clan), Player Indicators checks them in priority order, so all of them have to be off for a friend to never get a second name. Pair it with **Label All Friends** so friends without an alias still get labeled.

The takeover is fully reversible: your previous Player Indicators values are saved and put back the moment you turn the toggle off (or disable Friend Aliases). If you change one of those Player Indicators settings by hand while the takeover is on, your change is respected for the session, but it will be disabled again next time the client starts, turn off the takeover instead if you want Player Indicators highlights back.

Note that this also stops Player Indicators drawing overhead names for *non-friend* friends-chat, clan, team, and party members. Menu coloring, minimap dots, and rank icons are untouched.
