package com.willfp.talismans.api.menu

import org.bukkit.entity.Player

interface TalismanMenusManager {
    /**
     * Opens [player]'s talisman bag, as `/talismans bag` does: fires `TalismanBagOpenEvent`.
     *
     * @return False, with no menu opened, when the event was cancelled.
     */
    fun openBag(player: Player): Boolean
}
