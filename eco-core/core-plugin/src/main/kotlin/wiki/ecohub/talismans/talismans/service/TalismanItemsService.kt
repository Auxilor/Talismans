package wiki.ecohub.talismans.talismans.service

import wiki.ecohub.talismans.api.item.TalismanItemsManager
import wiki.ecohub.talismans.api.talisman.Talisman as ApiTalisman
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.game.entity.player.giveOrDrop

/** Which talisman an item is, and giving talismans. */
class TalismanItemsService(
    private val talismans: TalismanService,
    private val itemStore: TalismanItemStore
) : TalismanItemsManager {
    override fun getTalisman(itemStack: ItemStack): Talisman? = itemStore.talismanOf(itemStack)

    override fun giveTalisman(player: Player, talisman: ApiTalisman, amount: Int): Boolean {
        val loaded = talismans.find(talisman.id)?.takeIf { amount >= 1 } ?: return false

        player.giveOrDrop(loaded.itemStack.apply { this.amount = amount })
        return true
    }
}
