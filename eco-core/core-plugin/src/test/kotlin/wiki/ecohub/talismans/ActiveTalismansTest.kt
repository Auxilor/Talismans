package wiki.ecohub.talismans

import wiki.ecohub.talismans.core.persistence.TalismanKeys
import wiki.ecohub.talismans.talismans.integration.TalismanSettings
import wiki.ecohub.talismans.talismans.service.ActiveTalismanService
import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import io.mockk.every
import io.mockk.mockk
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.game.item.fast

class ActiveTalismansTest {
    private val first = talisman("archery_1")
    private val second = talisman("archery_2", higherLevelOf = "archery_1")
    private val other = talisman("boss_1")
    private val talismans = talismanServiceOf(first, second, other)
    private val store = TalismanItemStore(talismans).apply { registerMaterial(Material.EMERALD) }

    private val settings = mockk<TalismanSettings> {
        every { offhandOnly } returns false
        every { readsShulkerBoxes } returns false
        every { topLevelOnly } returns true
        every { limitFor(any()) } returns 10
    }

    private val player = mockk<Player>(relaxed = true)

    private fun item(id: String): ItemStack = fakeItem().also {
        it.fast().persistentDataContainer.set(TalismanKeys.talisman, PersistentDataType.STRING, id)
    }

    private fun active(vararg items: ItemStack) =
        ActiveTalismanService(talismans, store, settings, listOf { _: Player -> items.toList() })

    @Test
    fun `finds carried talismans`() {
        val boss = item("boss_1")

        assertEquals(setOf(boss), active(boss, fakeItem(Material.DIRT)).itemsOn(player))
    }

    @Test
    fun `top level only drops lower`() {
        val low = item("archery_1")
        val high = item("archery_2")

        assertEquals(setOf(high), active(low, high).itemsOn(player))
    }

    @Test
    fun `all levels without top level`() {
        every { settings.topLevelOnly } returns false
        val low = item("archery_1")
        val high = item("archery_2")

        assertEquals(setOf(low, high), active(low, high).itemsOn(player))
    }

    @Test
    fun `limit caps talismans`() {
        every { settings.limitFor(any()) } returns 1
        val boss = item("boss_1")

        assertEquals(setOf(boss), active(boss, item("archery_2")).itemsOn(player))
    }

    @Test
    fun `holders name their talisman`() {
        val holders = active(item("boss_1")).holdersOn(player)

        assertEquals(listOf(other.holder), holders.map { it.holder })
    }

    @Test
    fun `cache cleared reads again`() {
        val items = mutableListOf(item("boss_1"))
        val service = ActiveTalismanService(talismans, store, settings, listOf { _: Player -> items.toList() })
        service.itemsOn(player)
        items.clear()

        service.clearCache(player)

        assertEquals(emptySet<ItemStack>(), service.itemsOn(player))
    }
}
