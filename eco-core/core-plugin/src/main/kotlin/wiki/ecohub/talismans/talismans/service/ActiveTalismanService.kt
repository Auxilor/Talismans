package wiki.ecohub.talismans.talismans.service

import wiki.ecohub.talismans.talismans.integration.TalismanSettings
import wiki.ecohub.talismans.talismans.model.limitedByKey
import wiki.ecohub.talismans.talismans.model.topLevelOnly
import org.bukkit.Tag
import org.bukkit.block.ShulkerBox
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.BlockStateMeta
import wiki.ecohub.data.cache.EcoCache
import wiki.ecohub.rules.holder.ItemProvidedHolder
import java.time.Duration
import java.util.concurrent.CopyOnWriteArrayList

private val CACHE_DURATION: Duration = Duration.ofSeconds(2)

/** Finds the talismans a player has active, from the places [sources] read. */
class ActiveTalismanService(
    private val talismans: TalismanService,
    private val itemStore: TalismanItemStore,
    private val settings: TalismanSettings,
    sources: List<(Player) -> List<ItemStack>>
) {
    private val sources = CopyOnWriteArrayList(sources)

    private val cachedItems: EcoCache<Player, Set<ItemStack>> = EcoCache.builder<Player, Set<ItemStack>>()
        .expireAfterWrite(CACHE_DURATION)
        .build()

    private val cachedHolders: EcoCache<Player, Set<ItemProvidedHolder>> =
        EcoCache.builder<Player, Set<ItemProvidedHolder>>()
            .expireAfterWrite(CACHE_DURATION)
            .build()

    /** The active talisman items [player] has: one per talisman, up to their limit. */
    fun itemsOn(player: Player): Set<ItemStack> = cachedItems.get(player) { find(it) }

    /** The active talismans [player] has, as holders on their items. */
    fun holdersOn(player: Player): Set<ItemProvidedHolder> = cachedHolders.get(player) { owner ->
        itemsOn(owner).mapNotNull { item ->
            itemStore.talismanOf(item)?.let { ItemProvidedHolder(it.holder, item) }
        }.toSet()
    }

    /** Reads talismans from [source] too, after the sources given at construction. */
    fun addSource(source: (Player) -> List<ItemStack>) {
        sources += source
    }

    /** Forgets [player]'s cached talismans, so the next read finds them again. */
    fun clearCache(player: Player) {
        cachedItems.invalidate(player)
        cachedHolders.invalidate(player)
    }

    private fun find(player: Player): Set<ItemStack> {
        val raw = buildList {
            if (settings.offhandOnly) {
                add(player.inventory.itemInOffHand)
            }

            for (source in sources) {
                addAll(source(player))
            }
        }

        val found = limitedByKey(
            raw.asSequence().flatMap { shulkerContentsOrSelf(it) }.mapNotNull { item ->
                itemStore.convertLegacy(item)
                itemStore.talismanOf(item)?.let { it.id to item }
            }
        ) { settings.limitFor(player) }

        val active = if (settings.topLevelOnly) topLevelOnly(found.keys, talismans::lowerLevelOf) else found.keys
        return found.filterKeys { it in active }.values.toSet()
    }

    private fun shulkerContentsOrSelf(item: ItemStack): List<ItemStack> {
        val opens = settings.readsShulkerBoxes &&
            (Tag.SHULKER_BOXES.isTagged(item.type) || itemStore.isTalismanMaterial(item.type))
        val meta = if (opens) item.itemMeta as? BlockStateMeta else null

        return when {
            meta == null -> listOf(item)
            !meta.hasBlockState() -> emptyList()
            else -> (meta.blockState as? ShulkerBox)?.inventory?.contents?.filterNotNull() ?: listOf(item)
        }
    }
}
