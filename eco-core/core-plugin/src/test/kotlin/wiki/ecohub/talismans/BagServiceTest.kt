package wiki.ecohub.talismans

import wiki.ecohub.talismans.api.event.TalismanBagUpgradeEvent
import wiki.ecohub.talismans.bag.integration.BagSettings
import wiki.ecohub.talismans.bag.integration.BagUpgrade
import wiki.ecohub.talismans.bag.model.BagUpgradeStatus
import wiki.ecohub.talismans.bag.service.BagLayout
import wiki.ecohub.talismans.bag.service.BagService
import wiki.ecohub.talismans.bag.service.BagUpgradeService
import wiki.ecohub.talismans.core.persistence.TalismanKeys
import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.item.fast
import java.util.UUID

class BagServiceTest {
    private val store = FakeBagStore(bought = 2)
    private val settings = mockk<BagSettings> { every { baseSize(any()) } returns 5 }
    private val itemStore = TalismanItemStore(talismanServiceOf(talisman("boss_1"))).apply {
        registerMaterial(Material.EMERALD)
    }
    private val bag = BagService(store, settings, itemStore)
    private val upgrades = BagUpgradeService(bag, RecordingEvents())
    private val player = mockk<Player>(relaxed = true) { every { uniqueId } returns UUID.randomUUID() }

    private val talismanItem: ItemStack = fakeItem().also {
        it.fast().persistentDataContainer.set(TalismanKeys.talisman, PersistentDataType.STRING, "boss_1")
    }

    private val dirt = fakeItem(Material.DIRT)

    @Test
    fun `size adds bought slots`() {
        assertEquals(7, bag.size(player))
    }

    @Test
    fun `rows follow the layout`() {
        bag.useLayout(BagLayout(mapOf(1 to 8, 2 to 17), upgrade = null))

        assertEquals(1, bag.rows(player))
    }

    @Test
    fun `talismans only from saves`() {
        store.legacy = listOf(dirt)
        store.saved = listOf(talismanItem, dirt)

        assertEquals(listOf(talismanItem), bag.talismansOf(player))
        assertEquals(listOf(dirt, talismanItem, dirt), bag.contents(player))
    }

    @Test
    fun `open save skips unchanged`() {
        bag.saveOpen(player, listOf(talismanItem, dirt))
        bag.saveOpen(player, listOf(talismanItem))

        assertEquals(listOf(listOf(talismanItem)), store.saves)
        assertEquals(listOf(talismanItem), bag.talismansOf(player))
    }

    @Test
    fun `closing clears legacy save`() {
        store.legacy = listOf(talismanItem)

        bag.saveClosed(player, listOf(talismanItem, dirt))

        assertEquals(listOf(talismanItem), store.saved)
        assertEquals(emptyList<ItemStack>(), store.legacy)
    }

    @Test
    fun `hidden items stay saved`() {
        val hidden = fakeItem()

        bag.saveOpen(player, items = listOf(talismanItem), hidden = listOf(hidden))
        bag.saveClosed(player, items = listOf(talismanItem), hidden = listOf(hidden))

        assertEquals(List(2) { listOf(talismanItem, hidden) }, store.saves)
        assertEquals(listOf(talismanItem), bag.talismansOf(player))
    }

    @Test
    fun `hidden items do not count`() {
        store.saved = List(9) { talismanItem }

        assertEquals(7, bag.talismansOf(player).size)
    }

    @Test
    fun `forget reads again`() {
        bag.talismansOf(player)
        store.saved = listOf(talismanItem)
        bag.forget(player.uniqueId)

        assertEquals(listOf(talismanItem), bag.talismansOf(player))
    }

    @Test
    fun `buying pays and adds slot`() {
        val price = mockk<ConfiguredPrice>(relaxed = true) { every { canAfford(player) } returns true }
        val upgrade = upgradeCosting(price)

        assertEquals(BagUpgradeStatus.BUYABLE, upgrades.buy(player, upgrade))
        assertEquals(3, store.bought)
        verify { price.pay(player) }
    }

    @Test
    fun `poor player buys nothing`() {
        val price = mockk<ConfiguredPrice>(relaxed = true) { every { canAfford(player) } returns false }

        assertEquals(BagUpgradeStatus.CANNOT_AFFORD, upgrades.buy(player, upgradeCosting(price)))
        assertEquals(2, store.bought)
        verify(exactly = 0) { price.pay(any()) }
    }

    @Test
    fun `full bag buys nothing`() {
        val upgrade = upgradeCosting(mockk(relaxed = true), max = 7)

        assertEquals(BagUpgradeStatus.MAX, upgrades.buy(player, upgrade))
        assertEquals(2, store.bought)
    }

    @Test
    fun `cancelled upgrade buys nothing`() {
        val price = mockk<ConfiguredPrice>(relaxed = true) { every { canAfford(player) } returns true }
        val events = RecordingEvents { true }

        val status = BagUpgradeService(bag, events).buy(player, upgradeCosting(price))

        assertEquals(BagUpgradeStatus.CANCELLED, status)
        assertEquals(8, (events.fired.single() as TalismanBagUpgradeEvent).size)
        assertEquals(2, store.bought)
        verify(exactly = 0) { price.pay(any()) }
    }

    private fun upgradeCosting(price: ConfiguredPrice, max: Int = 27): BagUpgrade {
        val upgrade = mockk<BagUpgrade> {
            every { maxSize } returns max
            every { minimumRows } returns 1
            every { priceFor(8) } returns price
        }
        bag.useLayout(BagLayout(mapOf(6 to 53), upgrade))
        return upgrade
    }
}
