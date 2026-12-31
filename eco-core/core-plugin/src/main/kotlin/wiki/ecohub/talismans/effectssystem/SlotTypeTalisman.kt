package wiki.ecohub.talismans.effectssystem

import org.bukkit.entity.LivingEntity
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.rules.holder.slot.SlotType
import wiki.ecohub.talismans.talismans.service.ActiveTalismanService

/** The `talisman` slot: a player's active talisman items. Nothing can be put in it. */
class SlotTypeTalisman(
    private val active: ActiveTalismanService
) : SlotType("talisman") {
    override fun getItems(entity: LivingEntity): List<ItemStack> =
        if (entity is Player) active.itemsOn(entity).toList() else emptyList()

    override fun addToSlot(player: Player, item: ItemStack): Boolean = false

    override fun getItemSlots(player: Player): List<Int> = emptyList()
}
