package wiki.ecohub.talismans.talismans.service

import wiki.ecohub.talismans.core.persistence.TalismanKeys
import org.bukkit.Material
import org.bukkit.Tag
import org.bukkit.block.ShulkerBox
import org.bukkit.inventory.ItemStack
import org.bukkit.inventory.meta.BlockStateMeta
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.fast
import java.util.concurrent.ConcurrentHashMap

/** Reads which talisman an item is. */
class TalismanItemStore(
    private val talismans: TalismanService
) {
    private val materials = ConcurrentHashMap.newKeySet<Material>()

    /** If a loaded talisman uses [material]: a cheap check before reading an item's data. */
    fun isTalismanMaterial(material: Material): Boolean = material in materials

    fun registerMaterial(material: Material) {
        materials += material
    }

    fun clearMaterials() {
        materials.clear()
    }

    /** The loaded talisman [item] is, or null. */
    fun talismanOf(item: ItemStack?): Talisman? {
        if (item == null || !isTalismanMaterial(item.type)) {
            return null
        }

        return talismans.find(item.fast().persistentDataContainer.get(TalismanKeys.talisman, PersistentDataType.STRING))
    }

    /** Rewrites a talisman item from before talismans had ids (`talismans:<name>` = level) to the current key. */
    fun convertLegacy(item: ItemStack?) {
        val container = item?.takeIf { isTalismanMaterial(it.type) }?.run { fast().persistentDataContainer } ?: return
        val legacyKey = container.keys.firstOrNull { it.namespace == TalismanKeys.NAMESPACE }
            ?.takeIf { container.has(it, PersistentDataType.INTEGER) }
            ?: return

        container.get(legacyKey, PersistentDataType.INTEGER)?.let { level ->
            container.remove(legacyKey)
            container.set(TalismanKeys.talisman, PersistentDataType.STRING, "${legacyKey.key}_$level")
        }
    }

    /** If [item] is a shulker box holding a talisman. */
    fun holdsTalisman(item: ItemStack): Boolean {
        val meta = (if (Tag.SHULKER_BOXES.isTagged(item.type)) item.itemMeta as? BlockStateMeta else null)
            ?.takeIf { it.hasBlockState() }
        val shulkerBox = meta?.blockState as? ShulkerBox ?: return false

        return shulkerBox.inventory.contents.any { content ->
            convertLegacy(content)
            talismanOf(content) != null
        }
    }

    /** If placing [item] is blocked: talismans always, and shulker boxes holding one when [shulkers] is set. */
    fun blocksPlacing(item: ItemStack, shulkers: Boolean): Boolean =
        talismanOf(item) != null || shulkers && holdsTalisman(item)
}
