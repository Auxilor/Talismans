package wiki.ecohub.talismans.core.persistence

import wiki.ecohub.core.platform.namespacedKeyOf
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType

/** Every persistent data key the talisman bag writes, registered on first use. */
class BagDataKeys {
    /** The bag's items as lookup strings, from before items were saved whole; emptied once the bag is closed. */
    val legacyItems: PersistentDataKey<List<String>> by lazy {
        PersistentDataKey(
            namespacedKeyOf(namespace = TalismanKeys.NAMESPACE, key = "talisman_bag"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        )
    }

    /** The bag's items as SNBT. */
    val items: PersistentDataKey<List<String>> by lazy {
        PersistentDataKey(
            namespacedKeyOf(namespace = TalismanKeys.NAMESPACE, key = "bag"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        )
    }

    /** The bag slots a player has bought. */
    val boughtSlots: PersistentDataKey<Int> by lazy {
        PersistentDataKey(
            namespacedKeyOf(namespace = TalismanKeys.NAMESPACE, key = "bag_slots"),
            PersistentDataKeyType.INT,
            0
        )
    }
}
