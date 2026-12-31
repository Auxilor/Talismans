package wiki.ecohub.talismans.bag.service

import wiki.ecohub.talismans.core.persistence.BagDataKeys
import org.bukkit.OfflinePlayer
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.toSNBT

/** Reads and writes players' saved talisman bags. */
interface BagStore {
    fun boughtSlots(player: OfflinePlayer): Int

    fun setBoughtSlots(player: OfflinePlayer, slots: Int)

    /** The items saved as lookup strings before bags were saved whole. */
    fun legacyItems(player: OfflinePlayer): List<ItemStack>

    /** The items saved whole; an item that no longer reads is left out. */
    fun items(player: OfflinePlayer): List<ItemStack>

    fun saveItems(player: OfflinePlayer, items: List<ItemStack>)

    fun clearLegacyItems(player: OfflinePlayer)
}

/** The [BagStore] on players' eco profiles. */
class ProfileBagStore(private val keys: BagDataKeys) : BagStore {
    override fun boughtSlots(player: OfflinePlayer): Int = player.profile.read(keys.boughtSlots)

    override fun setBoughtSlots(player: OfflinePlayer, slots: Int) {
        player.profile.write(keys.boughtSlots, slots.coerceAtLeast(0))
    }

    override fun legacyItems(player: OfflinePlayer): List<ItemStack> =
        player.profile.read(keys.legacyItems).map { Items.lookup(it).getItem() }

    override fun items(player: OfflinePlayer): List<ItemStack> =
        player.profile.read(keys.items).mapNotNull { Items.fromSNBT(it) }

    override fun saveItems(player: OfflinePlayer, items: List<ItemStack>) {
        player.profile.write(keys.items, items.map { it.toSNBT() })
    }

    override fun clearLegacyItems(player: OfflinePlayer) {
        player.profile.write(keys.legacyItems, emptyList())
    }
}
