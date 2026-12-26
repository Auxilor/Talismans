package wiki.ecohub.talismans.core.persistence

import org.bukkit.NamespacedKey
import wiki.ecohub.core.platform.namespacedKeyOf

/** Every item key Talismans writes or registers, in one place. */
object TalismanKeys {
    const val NAMESPACE = "talismans"

    /** The id of the talisman an item is. */
    val talisman: NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = "talisman")

    /** The holder, custom item and recipe id of the talisman with [id]. */
    fun holder(id: String): NamespacedKey = namespacedKeyOf(namespace = NAMESPACE, key = id)
}
