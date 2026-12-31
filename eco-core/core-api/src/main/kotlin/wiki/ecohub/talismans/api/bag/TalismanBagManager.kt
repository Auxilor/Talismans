package wiki.ecohub.talismans.api.bag

import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Players' talisman bags: their size, bought slots and saved talismans. */
interface TalismanBagManager {
    /** The `bag` settings from `config.yml`. */
    fun getOptions(): BagOptions

    /** The bag slots [player] can use: `bag.size` or their `talismans.bagsize.<n>` permission, plus bought slots. */
    fun getBagSize(player: Player): Int

    /** The bag slots [player] has bought, as `%talismans_bag_slots%` shows. */
    fun getBoughtSlots(player: OfflinePlayer): Int

    /** Sets [player]'s bought bag slots, never below 0, as `/talismans bagslots set` does. Fires no event. */
    fun setBoughtSlots(player: OfflinePlayer, slots: Int)

    /** The talismans saved in [player]'s bag. */
    fun getBagTalismans(player: Player): List<ItemStack>

    /**
     * The largest size slots can be bought up to: `bag.upgrade.max-size`, or fewer when the tallest bag cannot
     * show that many; null when `bag.upgrade` is not enabled.
     */
    fun getUpgradeCap(): Int?

    /**
     * [player] buys one bag slot, paying its price, as the upgrade button does: fires `TalismanBagUpgradeEvent`.
     * Sends no message.
     */
    fun buySlot(player: Player): BagUpgradeResult
}
