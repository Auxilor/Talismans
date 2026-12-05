package com.willfp.talismans.api.event

import org.bukkit.entity.Player
import org.bukkit.event.Cancellable
import org.bukkit.event.HandlerList
import org.bukkit.event.player.PlayerEvent

/**
 * Fired before [player] buys one bag slot, growing their bag to [size], from the upgrade button or through
 * the API. The player can afford it and the bag is not at its largest. Cancelling it buys nothing and takes
 * no payment.
 */
class TalismanBagUpgradeEvent(
    player: Player,
    val size: Int
) : PlayerEvent(player), Cancellable {
    private var cancelled = false

    override fun isCancelled(): Boolean = cancelled

    override fun setCancelled(cancel: Boolean) {
        cancelled = cancel
    }

    override fun getHandlers(): HandlerList = handlerList

    companion object {
        @JvmStatic
        val handlerList = HandlerList()
    }
}
