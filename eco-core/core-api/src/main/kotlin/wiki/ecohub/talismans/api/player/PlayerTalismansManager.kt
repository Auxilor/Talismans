package wiki.ecohub.talismans.api.player

import wiki.ecohub.talismans.api.talisman.Talisman
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.function.Function

/** The talismans players have active, and where they are read from. */
interface PlayerTalismansManager {
    /** The `config.yml` settings for where talismans are read from and which count. */
    fun getOptions(): TalismanOptions

    /** The talismans that give [player] their effects: one per talisman, up to their limit. */
    fun getActiveTalismans(player: Player): Set<Talisman>

    /** The items of [getActiveTalismans]. */
    fun getActiveTalismanItems(player: Player): Set<ItemStack>

    /** If [talisman] is one of [player]'s active talismans. */
    fun hasTalisman(player: Player, talisman: Talisman): Boolean

    /** The most talismans that count for [player]: `talisman-limit`, or their `talismans.limit.<n>` permission. */
    fun getTalismanLimit(player: Player): Int

    /**
     * Adds a place talismans are read from, such as another plugin's backpack. [source] runs on the thread
     * that reads a player's talismans, each time they are found again, at most every 2 seconds per player.
     */
    fun registerItemSource(source: Function<Player, List<ItemStack>>)

    /** Finds [player]'s active talismans again on the next read, instead of within 2 seconds. */
    fun refresh(player: Player)
}
