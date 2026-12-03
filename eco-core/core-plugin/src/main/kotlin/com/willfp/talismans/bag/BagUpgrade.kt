package com.willfp.talismans.bag

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.config.Config
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.modules.menus.SlotLocation
import wiki.ecohub.modules.menus.getConfigItem
import wiki.ecohub.modules.menus.getSlotLocations
import wiki.ecohub.ui.placeholder.type.StaticPlaceholder
import wiki.ecohub.ui.text.formatEco

class BagUpgrade(private val config: Config) {
    val locations: List<SlotLocation> = config.getSlotLocations(default = listOf(SlotLocation(row = 1, column = 9)))

    val minimumRows = locations.maxOfOrNull { it.row } ?: 1

    val maxSize = config.getIntOrNull("max-size") ?: 27

    private val lore = config.getStrings("lore")

    private val maxLore = config.getStringsOrNull("max-lore") ?: lore

    private val priceConfig = config.getSubsectionOrNull("price")

    fun priceFor(slot: Int): ConfiguredPrice {
        val injected = priceConfig?.clone() ?: return ConfiguredPrice.FREE
        injected.injectPlaceholders(StaticPlaceholder("slot") { slot.toString() })
        return ConfiguredPrice.create(injected) ?: ConfiguredPrice.FREE
    }

    fun buildItem(player: Player, size: Int, cap: Int, bought: Int): ItemStack {
        val maxed = size >= cap
        val price = priceFor(size + 1).getDisplay(player)

        val lines = (if (maxed) maxLore else lore).map { line ->
            line.replace(oldValue = "%size%", newValue = size.toString())
                .replace(oldValue = "%max_size%", newValue = cap.toString())
                .replace(oldValue = "%price%", newValue = price)
                .replace(oldValue = "%bought%", newValue = bought.toString())
                .formatEco(player, formatPlaceholders = true)
        }

        return if (maxed) maxItem(lines) else config.getConfigItem(lore = lines)
    }

    private fun maxItem(lines: List<String>): ItemStack {
        config.getSubsectionOrNull("max-item")?.let { return it.getConfigItem(lore = lines) }

        val lookup = config.getStringOrNull("max-item") ?: return config.getConfigItem(lore = lines)
        return ItemStackBuilder(Items.lookup(lookup)).addLoreLines(lines).build()
    }
}
