package wiki.ecohub.talismans.api

import wiki.ecohub.talismans.api.bag.TalismanBagManager
import wiki.ecohub.talismans.api.item.TalismanItemsManager
import wiki.ecohub.talismans.api.menu.TalismanMenusManager
import wiki.ecohub.talismans.api.player.PlayerTalismansManager
import wiki.ecohub.talismans.api.talisman.TalismansManager
import org.bukkit.Bukkit

/** Talismans' public API, registered with Bukkit's services manager while Talismans is enabled. */
interface TalismansApi {
    /** Every loaded talisman. */
    val talismans: TalismansManager

    /** Which talisman an item is, and giving talismans: `/talismans give`. */
    val items: TalismanItemsManager

    /** The talismans players have active, and where they are read from. */
    val players: PlayerTalismansManager

    /** Players' talisman bags: their size, bought slots and saved talismans, `/talismans bagslots`. */
    val bags: TalismanBagManager

    /** Opening the talisman bag: `/talismans bag`. */
    val menus: TalismanMenusManager

    /** Looks up the registered API. */
    companion object {
        /**
         * Gets the API from Bukkit's services manager.
         *
         * @return The API.
         * @throws IllegalStateException When Talismans is not enabled.
         */
        @JvmStatic
        fun get(): TalismansApi =
            Bukkit.getServicesManager().load(TalismansApi::class.java) ?: error("Talismans is not enabled")
    }
}
