package wiki.ecohub.talismans

import wiki.ecohub.talismans.bag.service.BagStore
import org.bukkit.OfflinePlayer
import org.bukkit.inventory.ItemStack
import java.util.concurrent.CopyOnWriteArrayList

/** A bag store for one player, kept in memory, counting saves. */
class FakeBagStore(
    var bought: Int = 0,
    var legacy: List<ItemStack> = emptyList(),
    var saved: List<ItemStack> = emptyList()
) : BagStore {
    val saves = CopyOnWriteArrayList<List<ItemStack>>()

    override fun boughtSlots(player: OfflinePlayer): Int = bought

    override fun setBoughtSlots(player: OfflinePlayer, slots: Int) {
        bought = slots.coerceAtLeast(0)
    }

    override fun legacyItems(player: OfflinePlayer): List<ItemStack> = legacy

    override fun items(player: OfflinePlayer): List<ItemStack> = saved

    override fun saveItems(player: OfflinePlayer, items: List<ItemStack>) {
        saved = items
        saves += items
    }

    override fun clearLegacyItems(player: OfflinePlayer) {
        legacy = emptyList()
    }
}
