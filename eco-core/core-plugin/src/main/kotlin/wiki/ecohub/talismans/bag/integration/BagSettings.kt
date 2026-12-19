package wiki.ecohub.talismans.bag.integration

import wiki.ecohub.talismans.api.bag.BagOptions
import wiki.ecohub.talismans.api.bag.BagUpgradeOptions
import wiki.ecohub.talismans.bag.model.UNLIMITED_BAG_SIZE
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.highestNumericalPermission
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.helper.getConfigItem
import wiki.ecohub.modules.menus.helper.getSlotLocations
import wiki.ecohub.modules.menus.slot.ConfigSlot

/** The `bag` section of `config.yml`. */
class BagSettings(private val plugin: EcoPlugin) {
    /** `bag.title`, formatted. */
    val title: String
        get() = plugin.configYml.getFormattedString("bag.title")

    /** `bag.blocked-item`: shown in slots past the player's bag size. */
    fun blockedItem(): ItemStack = plugin.configYml.getSubsection("bag.blocked-item").getConfigItem()

    /** `bag.custom-slots`, each with the slots it takes. */
    fun customSlots(): List<Pair<ConfigSlot, List<SlotLocation>>> =
        plugin.configYml.getSubsections("bag.custom-slots").map { ConfigSlot(it) to it.getSlotLocations() }

    /** `bag.close`: off unless enabled. */
    fun closeButton(): ConfigButton = closeButton(plugin.configYml.getSubsection("bag.close"), enabledByDefault = false)

    /** `bag.upgrade`, or null when it is not enabled. */
    fun upgrade(): BagUpgrade? = plugin.configYml.getSubsectionOrNull("bag.upgrade")
        ?.takeIf { it.getBool("enabled") }
        ?.let { BagUpgrade(it) }

    fun options(): BagOptions = BagOptions(
        title = title,
        size = plugin.configYml.getInt("bag.size"),
        closeButton = closeButton().isEnabled,
        upgrade = upgrade()?.let { BagUpgradeOptions(maxSize = it.maxSize) }
    )

    /** `bag.size`, or the highest `talismans.bagsize.<n>` permission when it is 0; unlimited with neither. */
    fun baseSize(player: Player): Int {
        val configSize = plugin.configYml.getInt("bag.size")
        if (configSize > 0) {
            return configSize
        }

        val highest = player.highestNumericalPermission("talismans.bagsize", -1.0).toInt()
        return if (highest < 0) UNLIMITED_BAG_SIZE else highest
    }
}
