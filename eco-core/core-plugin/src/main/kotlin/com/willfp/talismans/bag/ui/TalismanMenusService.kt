package com.willfp.talismans.bag.ui

import com.willfp.talismans.api.menu.TalismanMenusManager
import org.bukkit.entity.Player

/** Opening the talisman bag, for the API. */
class TalismanMenusService(private val bagMenu: BagMenu) : TalismanMenusManager {
    override fun openBag(player: Player): Boolean = bagMenu.open(player)
}
