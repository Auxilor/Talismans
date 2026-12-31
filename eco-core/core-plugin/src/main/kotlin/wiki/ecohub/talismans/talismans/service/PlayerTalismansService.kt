package wiki.ecohub.talismans.talismans.service

import wiki.ecohub.talismans.api.player.PlayerTalismansManager
import wiki.ecohub.talismans.api.player.TalismanOptions
import wiki.ecohub.talismans.api.talisman.Talisman as ApiTalisman
import wiki.ecohub.talismans.talismans.integration.TalismanSettings
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import java.util.function.Function

/** The talismans players have active, for the API. */
class PlayerTalismansService(
    private val active: ActiveTalismanService,
    private val settings: TalismanSettings
) : PlayerTalismansManager {
    override fun getOptions(): TalismanOptions = settings.options()

    override fun getActiveTalismans(player: Player): Set<Talisman> =
        active.holdersOn(player).mapNotNull { (it.holder as? TalismanHolder)?.talisman }.toSet()

    override fun getActiveTalismanItems(player: Player): Set<ItemStack> = active.itemsOn(player)

    override fun hasTalisman(player: Player, talisman: ApiTalisman): Boolean =
        getActiveTalismans(player).any { it.id == talisman.id }

    override fun getTalismanLimit(player: Player): Int = settings.limitFor(player)

    override fun registerItemSource(source: Function<Player, List<ItemStack>>) {
        active.addSource { source.apply(it) }
    }

    override fun refresh(player: Player) {
        active.clearCache(player)
    }
}
