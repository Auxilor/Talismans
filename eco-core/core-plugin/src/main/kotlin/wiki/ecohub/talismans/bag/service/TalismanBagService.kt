package wiki.ecohub.talismans.bag.service

import wiki.ecohub.talismans.api.bag.BagOptions
import wiki.ecohub.talismans.api.bag.BagUpgradeResult
import wiki.ecohub.talismans.api.bag.TalismanBagManager
import wiki.ecohub.talismans.bag.integration.BagSettings
import wiki.ecohub.talismans.bag.model.BagUpgradeStatus
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack

/** Players' talisman bags, for the API. */
class TalismanBagService(
    private val bag: BagService,
    private val upgrades: BagUpgradeService,
    private val settings: BagSettings
) : TalismanBagManager {
    override fun getOptions(): BagOptions = settings.options()

    override fun getBagSize(player: Player): Int = bag.size(player)

    override fun getBoughtSlots(player: OfflinePlayer): Int = bag.boughtSlots(player)

    override fun setBoughtSlots(player: OfflinePlayer, slots: Int) {
        bag.setBoughtSlots(player, slots.coerceAtLeast(0))
    }

    override fun getBagTalismans(player: Player): List<ItemStack> = bag.talismansOf(player)

    override fun getUpgradeCap(): Int? = settings.upgrade()?.let { upgrades.cap(it) }

    override fun buySlot(player: Player): BagUpgradeResult {
        val upgrade = settings.upgrade() ?: return BagUpgradeResult.DISABLED

        return when (upgrades.buy(player, upgrade)) {
            BagUpgradeStatus.BUYABLE -> BagUpgradeResult.BOUGHT
            BagUpgradeStatus.MAX -> BagUpgradeResult.MAX
            BagUpgradeStatus.CANNOT_AFFORD -> BagUpgradeResult.CANNOT_AFFORD
            BagUpgradeStatus.CANCELLED -> BagUpgradeResult.CANCELLED
        }
    }
}
