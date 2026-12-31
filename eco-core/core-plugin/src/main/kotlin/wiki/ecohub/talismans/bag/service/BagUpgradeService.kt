package wiki.ecohub.talismans.bag.service

import wiki.ecohub.talismans.api.event.TalismanBagUpgradeEvent
import wiki.ecohub.talismans.bag.integration.BagUpgrade
import wiki.ecohub.talismans.bag.model.BagUpgradeStatus
import wiki.ecohub.talismans.bag.model.upgradeStatus
import wiki.ecohub.talismans.core.event.EventDispatcher
import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice

/** Buying bag slots with the upgrade button. */
class BagUpgradeService(
    private val bag: BagService,
    private val events: EventDispatcher
) {
    /** What the next slot costs [player]. */
    fun nextPrice(player: Player, upgrade: BagUpgrade): ConfiguredPrice = upgrade.priceFor(bag.size(player) + 1)

    /** The largest size [upgrade] buys up to. */
    fun cap(upgrade: BagUpgrade): Int = bag.layout.upgradeCap(upgrade)

    /**
     * [player] buys one bag slot when it is [BagUpgradeStatus.BUYABLE] and [TalismanBagUpgradeEvent] is not
     * cancelled: pays for it and adds it to their bought slots.
     *
     * @return The status before buying, or [BagUpgradeStatus.CANCELLED].
     */
    fun buy(player: Player, upgrade: BagUpgrade): BagUpgradeStatus {
        val price = nextPrice(player, upgrade)
        val size = bag.size(player)
        val status = upgradeStatus(size = size, cap = cap(upgrade)) { price.canAfford(player) }

        return when {
            status != BagUpgradeStatus.BUYABLE -> {
                status
            }

            !events.dispatch(TalismanBagUpgradeEvent(player, size + 1)) -> {
                BagUpgradeStatus.CANCELLED
            }

            else -> {
                price.pay(player)
                bag.setBoughtSlots(player, bag.boughtSlots(player) + 1)
                status
            }
        }
    }
}
