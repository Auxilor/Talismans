package wiki.ecohub.talismans.bag.ui

import wiki.ecohub.talismans.api.menu.TalismanMenusManager
import org.bukkit.entity.Player

/** Opening the talisman bag, for the API. */
class TalismanMenusService(private val bagMenu: BagMenu) : TalismanMenusManager {
    override fun openBag(player: Player): Boolean = bagMenu.open(player)
}
