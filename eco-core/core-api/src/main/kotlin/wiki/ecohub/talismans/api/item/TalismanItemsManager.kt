package wiki.ecohub.talismans.api.item

import wiki.ecohub.talismans.api.talisman.Talisman
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Which talisman an item is, and giving talismans. */
interface TalismanItemsManager {
    /** The loaded talisman [itemStack] is, or null. */
    fun getTalisman(itemStack: ItemStack): Talisman?

    /**
     * Gives [player] [amount] of [talisman], dropping what does not fit, as `/talismans give` does. Fires no
     * event. Runs on the caller's thread.
     *
     * @return False, with nothing given, when the talisman is not loaded or [amount] is below 1.
     */
    fun giveTalisman(player: Player, talisman: Talisman, amount: Int): Boolean
}
