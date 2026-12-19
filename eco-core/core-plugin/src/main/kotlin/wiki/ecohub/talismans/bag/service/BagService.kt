package wiki.ecohub.talismans.bag.service

import wiki.ecohub.talismans.bag.integration.BagSettings
import wiki.ecohub.talismans.bag.model.effectiveBagSize
import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.UUID
import java.util.concurrent.ConcurrentHashMap

/** Players' talisman bags: their size, bought slots and saved talismans. */
class BagService(
    private val store: BagStore,
    private val settings: BagSettings,
    private val itemStore: TalismanItemStore
) {
    private val savedTalismans = ConcurrentHashMap<UUID, List<ItemStack>>()

    @Volatile
    var layout: BagLayout = BagLayout.EMPTY
        private set

    /** Uses [layout] for menu heights and the upgrade cap from now on. */
    fun useLayout(layout: BagLayout) {
        this.layout = layout
    }

    /** The bag slots [player] can use: the base size and the slots they bought. */
    fun size(player: Player): Int =
        effectiveBagSize(base = settings.baseSize(player), bought = store.boughtSlots(player))

    /** The menu height [player]'s bag opens with. */
    fun rows(player: Player): Int = layout.rowsFor(size(player))

    fun boughtSlots(player: OfflinePlayer): Int = store.boughtSlots(player)

    fun setBoughtSlots(player: OfflinePlayer, slots: Int) {
        store.setBoughtSlots(player, slots)
    }

    /** Everything saved in [player]'s bag, in slot order, for the opening menu. */
    fun contents(player: OfflinePlayer): List<ItemStack> = store.legacyItems(player) + store.items(player)

    /** The talismans in [player]'s bag, read once and then kept until they leave or the open bag changes. */
    fun talismansOf(player: Player): List<ItemStack> = savedTalismans.computeIfAbsent(player.uniqueId) { _ ->
        (store.legacyItems(player) + store.items(player)).filter { itemStore.talismanOf(it) != null }
    }

    /** Saves the talismans among [items] while the bag is open, when they changed since the last save. */
    fun saveOpen(player: Player, items: List<ItemStack>) {
        val talismans = items.filter { itemStore.talismanOf(it) != null }

        if (savedTalismans.put(player.uniqueId, talismans) != talismans) {
            store.saveItems(player, talismans)
        }
    }

    /** Saves the talismans among [items] as the bag closes, and empties the old lookup string save. */
    fun saveClosed(player: Player, items: List<ItemStack>) {
        store.saveItems(player, items.filter { itemStore.talismanOf(it) != null })
        store.clearLegacyItems(player)
    }

    /** Forgets the kept talismans of the player with [uuid], who left. */
    fun forget(uuid: UUID) {
        savedTalismans.remove(uuid)
    }
}
