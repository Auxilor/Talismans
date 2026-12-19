package wiki.ecohub.talismans.bag.integration

import wiki.ecohub.talismans.bag.service.BagService
import org.bukkit.Bukkit
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import wiki.ecohub.core.plugin.EcoPlugin

/** Forgets a player's kept bag talismans a tick after they leave, unless they are back by then. */
class BagQuitListener(
    private val plugin: EcoPlugin,
    private val bag: BagService
) : Listener {
    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        val uuid = event.player.uniqueId

        plugin.scheduler.global().runLater(1) {
            if (Bukkit.getPlayer(uuid) == null) {
                bag.forget(uuid)
            }
        }
    }
}
