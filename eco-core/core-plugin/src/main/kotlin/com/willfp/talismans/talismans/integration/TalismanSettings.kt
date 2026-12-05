package com.willfp.talismans.talismans.integration

import org.bukkit.entity.Player
import wiki.ecohub.core.platform.highestNumericalPermission
import wiki.ecohub.core.plugin.EcoPlugin

private const val UNLIMITED_TALISMANS = 10_000

/** Where talismans are read from and how many count, from `config.yml`. */
class TalismanSettings(private val plugin: EcoPlugin) {
    /** `read-inventory`. */
    val readsInventory: Boolean
        get() = plugin.configYml.getBool("read-inventory")

    /** `read-enderchest`. */
    val readsEnderChest: Boolean
        get() = plugin.configYml.getBool("read-enderchest")

    /** `read-shulkerboxes`: talismans in shulker boxes count. */
    val readsShulkerBoxes: Boolean
        get() = plugin.configYml.getBool("read-shulkerboxes")

    /** `top-level-only`: of a talisman and its lower levels, only the highest counts. */
    val topLevelOnly: Boolean
        get() = plugin.configYml.getBool("top-level-only")

    /** `offhand-only`: only the offhand item and the bag are read. */
    val offhandOnly: Boolean
        get() = plugin.configYml.getBool("offhand-only")

    /** `prevent-talisman-shulker-place`. */
    val preventsShulkerPlace: Boolean
        get() = plugin.configYml.getBool("prevent-talisman-shulker-place")

    /** `crafting.discover`. */
    val discoversRecipes: Boolean
        get() = plugin.configYml.getBool("crafting.discover")

    /** `talisman-limit`, or the highest `talismans.limit.<n>` permission when it is 0; unlimited with neither. */
    fun limitFor(player: Player): Int {
        val configLimit = plugin.configYml.getInt("talisman-limit")
        if (configLimit > 0) {
            return configLimit
        }

        val highest = player.highestNumericalPermission("talismans.limit", -1.0).toInt()
        return if (highest < 0) UNLIMITED_TALISMANS else highest
    }
}
