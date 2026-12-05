package com.willfp.talismans.bag.service

import com.willfp.talismans.bag.integration.BagUpgrade
import com.willfp.talismans.bag.model.BagUpgradeStatus
import com.willfp.talismans.bag.model.upgradeStatus
import org.bukkit.entity.Player
import wiki.ecohub.core.price.ConfiguredPrice

/** Buying bag slots with the upgrade button. */
class BagUpgradeService(
    private val bag: BagService
) {
    /** What the next slot costs [player]. */
    fun nextPrice(player: Player, upgrade: BagUpgrade): ConfiguredPrice = upgrade.priceFor(bag.size(player) + 1)

    /** The largest size [upgrade] buys up to. */
    fun cap(upgrade: BagUpgrade): Int = bag.layout.upgradeCap(upgrade)

    /**
     * [player] buys one bag slot: pays for it and adds it to their bought slots when it is [BagUpgradeStatus.BUYABLE].
     *
     * @return The status before buying.
     */
    fun buy(player: Player, upgrade: BagUpgrade): BagUpgradeStatus {
        val price = nextPrice(player, upgrade)
        val status = upgradeStatus(size = bag.size(player), cap = cap(upgrade)) { price.canAfford(player) }

        if (status == BagUpgradeStatus.BUYABLE) {
            price.pay(player)
            bag.setBoughtSlots(player, bag.boughtSlots(player) + 1)
        }

        return status
    }
}
