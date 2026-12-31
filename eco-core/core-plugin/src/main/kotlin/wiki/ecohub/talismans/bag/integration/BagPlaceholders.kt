package wiki.ecohub.talismans.bag.integration

import wiki.ecohub.talismans.bag.service.BagService
import wiki.ecohub.talismans.core.placeholders.PlaceholderSource
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.ui.placeholder.Placeholder
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder

/** `%talismans_bagsize%` and `%talismans_bag_slots%`. */
class BagPlaceholders(
    private val bag: BagService
) : PlaceholderSource {
    override fun externalPlaceholders(plugin: EcoPlugin): List<Placeholder> = listOf(
        PlayerPlaceholder(plugin, "bagsize") { bag.size(it).toString() },
        PlayerPlaceholder(plugin, "bag_slots") { bag.boughtSlots(it).toString() }
    )
}
