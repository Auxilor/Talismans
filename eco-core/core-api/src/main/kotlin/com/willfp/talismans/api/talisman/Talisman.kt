package com.willfp.talismans.api.talisman

import org.bukkit.inventory.ItemStack

/** A talisman loaded from `talismans/<id>.yml`. */
interface Talisman {
    val id: String

    /** `name`, unformatted: the talisman item's name. */
    val name: String

    /** `description`, unformatted: the lore lines at the top of the talisman item. */
    val description: List<String>

    /** `higherLevelOf`: the id of the talisman this is a higher level of, or null for none. */
    val higherLevelOf: String?

    /** A fresh copy of the talisman item, as `/talismans give` hands out. */
    val itemStack: ItemStack
}
