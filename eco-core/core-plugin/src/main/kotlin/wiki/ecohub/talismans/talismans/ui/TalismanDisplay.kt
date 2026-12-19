package wiki.ecohub.talismans.talismans.ui

import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import net.kyori.adventure.text.Component
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.fast
import wiki.ecohub.rules.holder.ItemProvidedHolder
import wiki.ecohub.ui.display.DisplayContext
import wiki.ecohub.ui.display.DisplayModule
import wiki.ecohub.ui.display.DisplayPriority
import wiki.ecohub.ui.text.StringUtils
import wiki.ecohub.ui.text.formatEco

/** Shows a talisman item's name, model, description and the conditions its holder does not meet. */
class TalismanDisplay(
    plugin: EcoPlugin,
    private val itemStore: TalismanItemStore
) : DisplayModule(plugin, DisplayPriority.LOWEST) {
    override fun display(context: DisplayContext) {
        val itemStack = context.getItemStack()
        val talisman = itemStack.takeIf { itemStore.isTalismanMaterial(it.type) && it.hasItemMeta() }
            ?.let { itemStore.talismanOf(it) }
            ?: return
        val fastItem = itemStack.fast()

        fastItem.setDisplayName(talisman.name.formatEco(context.getPlaceholderContext()))

        talisman.itemStack.fast().getCustomModelData()?.let { fastItem.setCustomModelData(it) }

        context.getLore().prepend(
            talisman.description.map { StringUtils.formatToRichComponent(it, context.getPlaceholderContext()) }
        )

        val lines = context.getPlayer()?.let { player ->
            ItemProvidedHolder(talisman.holder, itemStack).getNotMetLineComponents(player)
        }

        if (!lines.isNullOrEmpty()) {
            context.getLore().append(listOf(Component.empty()) + lines)
        }
    }
}
