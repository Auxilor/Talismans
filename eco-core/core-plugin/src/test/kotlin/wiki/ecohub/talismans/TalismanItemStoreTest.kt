package wiki.ecohub.talismans

import wiki.ecohub.talismans.core.persistence.TalismanKeys
import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.persistence.PersistentDataType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test
import wiki.ecohub.game.item.fast

class TalismanItemStoreTest {
    private val archery = talisman("archery_2")
    private val store = TalismanItemStore(talismanServiceOf(archery)).apply { registerMaterial(Material.EMERALD) }

    @Test
    fun `reads talisman id`() {
        val item = fakeItem()
        item.fast().persistentDataContainer.set(TalismanKeys.talisman, PersistentDataType.STRING, "archery_2")

        assertSame(archery, store.talismanOf(item))
    }

    @Test
    fun `other materials skipped`() {
        val item = fakeItem(Material.DIAMOND)
        item.fast().persistentDataContainer.set(TalismanKeys.talisman, PersistentDataType.STRING, "archery_2")

        assertNull(store.talismanOf(item))
        assertNull(store.talismanOf(null))
    }

    @Test
    fun `unloaded id is no talisman`() {
        val item = fakeItem()
        item.fast().persistentDataContainer.set(TalismanKeys.talisman, PersistentDataType.STRING, "gone")

        assertNull(store.talismanOf(item))
    }

    @Test
    fun `legacy level converts`() {
        val item = fakeItem()
        val container = item.fast().persistentDataContainer
        container.set(NamespacedKey("talismans", "archery"), PersistentDataType.INTEGER, 2)

        store.convertLegacy(item)

        assertEquals("archery_2", container.get(TalismanKeys.talisman, PersistentDataType.STRING))
        assertSame(archery, store.talismanOf(item))
    }

    @Test
    fun `current item not converted`() {
        val item = fakeItem()
        val container = item.fast().persistentDataContainer
        container.set(TalismanKeys.talisman, PersistentDataType.STRING, "archery_2")

        store.convertLegacy(item)

        assertEquals(setOf(TalismanKeys.talisman), container.keys)
    }

    @Test
    fun `cleared materials skipped`() {
        val item = fakeItem()
        item.fast().persistentDataContainer.set(TalismanKeys.talisman, PersistentDataType.STRING, "archery_2")
        store.clearMaterials()

        assertNull(store.talismanOf(item))
    }
}
