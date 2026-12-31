package wiki.ecohub.talismans.talismans.integration

import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import wiki.ecohub.talismans.talismans.service.TalismanService
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.lookup.CustomItemTag

/** The `talismans:talisman` item tag: any talisman. */
@LookupKey("#talismans:talisman")
class TalismanTag(
    plugin: EcoPlugin,
    private val talismans: TalismanService,
    private val itemStore: TalismanItemStore
) : CustomItemTag(plugin.createNamespacedKey("talisman")) {
    override fun matches(p0: ItemStack): Boolean = itemStore.talismanOf(p0) != null

    override fun getExampleItem(): ItemStack? = talismans.all().randomOrNull()?.itemStack
}
