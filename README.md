# Friend Aliases

A RuneLite plugin that lets you give your friends a custom nickname/alias, drawn above their head in-game instead of their real username.

Handy when a friend's RSN is hard to recognise, or you simply know people by a different name than the one on their account.

## Features

- **Set an alias from the friends list** — right-click any friend and choose **Set Alias** (or **Edit Alias**), then type the nickname in the chatbox input, just like the built-in Friend Notes plugin.
- **Overhead display** — the alias is drawn above that friend's head whenever they're on screen.
- **Automatic upkeep** — aliases are stored per friend and follow them automatically if they change their display name; they're removed if you unfriend someone.
- **Optional real name** — show the real username in parentheses after the alias, e.g. `Bestie (Zezima)`.
- **Take over friend names** — optionally label *all* friends (alias or real name) so this plugin can fully replace Player Indicators' friend name display.

## Usage

1. Enable the **Friend Aliases** plugin.
2. Open your **friends list**, right-click a friend, and choose **Set Alias** (or **Edit Alias** if one already exists).
3. Type the nickname you want to show and press Enter. Leave it blank to remove the alias.

## Configuration

| Option | Description |
| --- | --- |
| **Alias Position** | Where the alias is drawn: above head, center of model, or right of model. |
| **Alias Color** | Color of the alias text. |
| **Show Real Name** | Also append the real username in parentheses, e.g. `Bestie (Zezima)`. |
| **Label All Friends** | Also draw the real name above friends who don't have an alias set. |
| **Friend Name Color** | Color of the real name drawn above non-aliased friends (when *Label All Friends* is on). |

## Avoiding overlap with Player Indicators

If the built-in **Player Indicators** plugin is also drawing friend names above heads, you'll see both the alias and the real name stacked on top of each other. RuneLite's Player Indicators has no way for another plugin to suppress just the friend name, so set it up like this for a clean replacement:

1. In **Player Indicators**, turn off **Highlight friends** (this stops it drawing your friends' real names, while leaving clan/party/others untouched).
2. In **Friend Aliases**, turn on **Label All Friends** so friends without an alias still get labeled.

Friend Aliases then handles all friend names: the alias where you've set one, and the real name otherwise.
