package wiki.ecohub.talismans.bag.ui

import wiki.ecohub.talismans.bag.integration.BagUpgrade
import wiki.ecohub.talismans.bag.model.BagUpgradeStatus
import wiki.ecohub.talismans.bag.service.BagService
import wiki.ecohub.talismans.bag.service.BagUpgradeService
import org.bukkit.entity.Player
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.helper.onLeftClick
import wiki.ecohub.modules.menus.helper.slot

/** The bag's upgrade button, which buys one more bag slot. */
class BagUpgradeButton(
    private val plugin: EcoPlugin,
    private val bag: BagService,
    private val upgrades: BagUpgradeService
) {
    /** Puts the button in [builder]'s menu of [rows] rows; [reopen] shows the bag again after a slot is bought. */
    fun addTo(builder: MenuBuilder, rows: Int, upgrade: BagUpgrade, reopen: (Player) -> Unit) {
        val upgradeSlot = slot({ player, _ ->
            upgrade.buildItem(
                player,
                size = bag.size(player),
                cap = upgrades.cap(upgrade),
                bought = bag.boughtSlots(player)
            )
        }) {
            onLeftClick { player, _, _, _ -> buy(player, upgrade, reopen) }
        }

        for ((row, column) in upgrade.locations.filter { it.row <= rows }) {
            builder.setSlot(row, column, upgradeSlot)
        }
    }

    private fun buy(player: Player, upgrade: BagUpgrade, reopen: (Player) -> Unit) {
        when (upgrades.buy(player, upgrade)) {
            BagUpgradeStatus.MAX -> {
                player.sendMessage(plugin.langYml.getMessage("bag-upgrade-max"))
            }

            BagUpgradeStatus.CANNOT_AFFORD -> {
                player.sendMessage(
                    plugin.langYml.getMessage("bag-upgrade-cannot-afford").replace(
                        oldValue = "%price%",
                        newValue = upgrades.nextPrice(player, upgrade).getDisplay(player)
                    )
                )
            }

            BagUpgradeStatus.BUYABLE -> {
                player.sendMessage(
                    plugin.langYml.getMessage("bag-upgrade-success")
                        .replace(oldValue = "%size%", newValue = bag.size(player).toString())
                )
                reopen(player)
            }

            BagUpgradeStatus.CANCELLED -> {
                return
            }
        }
    }
}
