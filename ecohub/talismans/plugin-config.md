---
title: "Plugin Config"
sidebar_position: 3
---

The plugin's main settings live in `/plugins/Talismans/config.yml`. Edit the file, then run `/talismans reload` to apply your changes.

## Default config.yml

```yaml
#
# Talismans
# by Auxilor
#

crafting:
  discover: true # If players should automatically have recipes added to their crafting table.

read-inventory: true # If a player's inventory should be checked for talismans
read-enderchest: true # If a player's ender chest should be checked for talismans
read-shulkerboxes: true # If a player's shulker boxes should be checked for talismans
top-level-only: true # If only the top level of any given talisman should be activated
talisman-limit: 54  # Set to 0 to use permission-based limits instead

offhand-only: false # If talismans or shulkers of talismans need to be in the offhand to work
prevent-talisman-shulker-place: false # If shulker boxes holding talismans should not be placeable

bag:
  title: "Talisman Bag"
  blocked-item:
    item: black_stained_glass_pane
    name: "&cYour talisman bag is not big enough!"
    lore: [ ]
  size: 0 # Set to 0 to use permission-based bag size instead

  # A close button. Bag slots move around it, so the bag keeps its full size.
  # Buttons and custom slots only show when the bag has enough rows to reach them.
  close:
    enabled: false
    item: barrier
    name: "&cClose"
    location:
      row: 6
      column: 5

  # A button that buys one more bag slot. It stays off unless enabled.
  # Bought slots add to the size from size or the bag-size permissions. An unlimited bag cannot buy slots.
  # The bag always opens with enough rows to show this button.
  upgrade:
    enabled: false
    item: emerald
    name: "&aBuy a bag slot"
    lore:
      - ""
      - "&fSize: &a%size%&f/&a%max_size%"
      - "&fPrice: %price%"
      - ""
      - "&eClick to buy!"
    # The item shown when the bag is at its largest size.
    max-item:
      item: barrier
      name: "&cYour bag is at its largest size"
      lore: [ ]
    location:
      row: 1
      column: 9
    # The largest size a player can buy up to. The bag shows at most 54 slots, minus buttons.
    max-size: 27
    # The price of one slot. %slot% is the size the bag will have after buying.
    price:
      value: "%slot% * 1000"
      type: coins
      display: "&a$%value%"

  # Extra items in the bag, such as a back button or decorations. Bag slots move around them.
  # Each one takes item, name, lore, a location (or a locations list) and click commands, for example:
  # - item: arrow
  #   name: "&fBack"
  #   location:
  #     row: 6
  #     column: 1
  #   left-click:
  #     - "menu open main"
  custom-slots: [ ]
```

## Bag size

A player's bag size is worked out in this order:

1. `size`, when it is above 0.
2. Otherwise the highest `talismans.bagsize.<size>` permission the player has.
3. Otherwise the bag has no limit.

Slots a player buys, or that `/talismans bagslots` gives them, are added on top of that size. They are stored with the player's data, so they follow the player across servers. A bag with no limit stays unlimited and cannot buy slots.

## Selling bag slots

Turn on `upgrade` to put a buy button in the bag. Each click buys one slot for the configured price, until the bag reaches `max-size`. The price takes any [price type](https://hub.auxilor.io/wiki/eco/the-price-lookup-system), and `%slot%` lets it rise with each slot: `"%slot% * 1000"` costs 2000 for the second slot and 10000 for the tenth.

To give every player 1 free slot and sell the rest, set `size: 1` and turn on `upgrade`.

| Placeholder | Value |
| --- | --- |
| `%size%` | The player's current bag size. |
| `%max_size%` | The largest size the player can buy up to. |
| `%price%` | The price of the next slot. |
| `%bought%` | How many slots the player has bought or been given. |

The bag always opens with enough rows to show the buy button, so keep it in row 1 if small bags should stay one row tall.

:::tip
To unlock slots through quests, levels or other plugins instead of a price, run `/talismans bagslots add <player> 1` from the console. The buy button is not needed for this.
:::

## Bag buttons and custom slots

The bag can hold a close button and any number of custom slots, so it can match your other menus. Each custom slot takes an `item`, a `name`, optional `lore`, a `location` (or a `locations` list to fill several slots with the same item), and click commands such as `left-click`.

```yaml
bag:
  close:
    enabled: true
    item: barrier
    name: "&cClose"
    location:
      row: 6
      column: 5

  custom-slots:
    - item: arrow
      name: "&fBack"
      location:
        row: 6
        column: 1
      left-click:
        - "menu open main" # Runs as the player. Prefix with console: to run from the console.
    - item: gray_stained_glass_pane
      name: " "
      locations:
        - row: 6
          column: 2
        - row: 6
          column: 3
```

Bag slots move around buttons and custom slots, so a player's bag keeps its full size. The bag opens with as few rows as its size needs, and a button or custom slot shows only when the bag has enough rows to reach it.

:::tip
Put the buttons in a row every bag reaches, or set `size` so every bag opens with the same number of rows.
:::

<hr/>

## Where to go next

- **Make a talisman:** the step-by-step [how-to](how-to-make-a-custom-talisman).
- **Commands and permissions:** the [Commands and Permissions](commands-and-permissions) list, including bag-size permissions and `/talismans bagslots`.
- **Defaults:** the shipped config lives [here](https://github.com/Auxilor/Talismans/blob/master/eco-core/core-plugin/src/main/resources/config.yml).