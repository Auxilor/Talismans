package wiki.ecohub.talismans.talismans.integration

import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** The player inventories talismans are read from, as `config.yml` switches them on. */
class PlayerItemSources(private val settings: TalismanSettings) {
    /** The inventory, when `read-inventory` is on and `offhand-only` is off. */
    fun inventory(player: Player): List<ItemStack> =
        if (settings.readsInventory && !settings.offhandOnly) {
            player.inventory.contents.filterNotNull()
        } else {
            emptyList()
        }

    /** The ender chest, when `read-enderchest` is on and `offhand-only` is off. */
    fun enderChest(player: Player): List<ItemStack> =
        if (settings.readsEnderChest && !settings.offhandOnly) {
            player.enderChest.contents.filterNotNull()
        } else {
            emptyList()
        }
}
