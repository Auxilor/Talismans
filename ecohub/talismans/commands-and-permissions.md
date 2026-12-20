---
title: "Commands and Permissions"
sidebar_position: 2
---

Every command Talismans adds, and the permission node that gates it, is listed below. `/talismans` and `/talismans bag` are for everyone by default; operators have the rest. `talismans.*` grants every permission.

## Commands

| Command | Description | Permission |
| --- | --- | --- |
| `/talismans give <player> <talisman> [amount]` | Give a talisman, 1 by default | `talismans.command.give` |
| `/talismans bag` | Open your talisman bag | `talismans.command.bag` |
| `/talismans bagslots <add\|set\|remove> <player> <amount>` | Change how many bag slots a player has bought. Works for offline players | `talismans.command.bagslots` |
| `/talismans reload` | Reload the plugin | `talismans.command.reload` |

`/talismans` can also be run as `/talisman`, `/talis`, `/talismen` or `/tal`.

## Additional permissions

| Permission | Description |
| --- | --- |
| `talismans.limit.<amount>` | Limit how many talismans can be active for a player at once. Example: `talismans.limit.5` allows 5 active talismans. Only used when `talisman-limit` in `config.yml` is 0 or below; with no permission, the limit is 10000 |
| `talismans.bagsize.<size>` | Set a player's talisman bag size. Example: `talismans.bagsize.8` allows 8 talismans in the bag. Bought slots are added on top |

<hr/>

## Where to go next

- **Make a talisman:** the step-by-step [how-to](how-to-make-a-custom-talisman).
- **Plugin settings:** the [Plugin Config](plugin-config) reference.
- **Placeholders:** the [PlaceholderAPI](placeholderapi) placeholders.