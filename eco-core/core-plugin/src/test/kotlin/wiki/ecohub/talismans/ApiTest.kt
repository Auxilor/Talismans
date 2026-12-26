package wiki.ecohub.talismans

import wiki.ecohub.talismans.api.bag.BagOptions
import wiki.ecohub.talismans.api.bag.BagUpgradeResult
import wiki.ecohub.talismans.api.event.TalismanBagOpenEvent
import wiki.ecohub.talismans.api.player.TalismanOptions
import wiki.ecohub.talismans.api.talisman.TalismanRecipe
import wiki.ecohub.talismans.bag.integration.BagSettings
import wiki.ecohub.talismans.bag.integration.BagUpgrade
import wiki.ecohub.talismans.bag.service.BagLayout
import wiki.ecohub.talismans.bag.service.BagService
import wiki.ecohub.talismans.bag.service.BagUpgradeService
import wiki.ecohub.talismans.bag.service.TalismanBagService
import wiki.ecohub.talismans.bag.ui.BagMenu
import wiki.ecohub.talismans.bag.ui.TalismanMenusService
import wiki.ecohub.talismans.core.persistence.TalismanKeys
import wiki.ecohub.talismans.talismans.integration.TalismanSettings
import wiki.ecohub.talismans.talismans.service.ActiveTalismanService
import wiki.ecohub.talismans.talismans.service.PlayerTalismansService
import wiki.ecohub.talismans.talismans.service.Talisman
import wiki.ecohub.talismans.talismans.service.TalismanEffects
import wiki.ecohub.talismans.talismans.service.TalismanItem
import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import wiki.ecohub.talismans.talismans.service.TalismanItemsService
import io.mockk.every
import io.mockk.mockk
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import wiki.ecohub.core.price.ConfiguredPrice
import wiki.ecohub.game.item.fast
import java.util.UUID
import java.util.function.Function

class ApiTest {
    private val boss = talisman("boss_1")
    private val talismans = talismanServiceOf(boss)
    private val itemStore = TalismanItemStore(talismans).apply { registerMaterial(Material.EMERALD) }
    private val player = mockk<Player>(relaxed = true) { every { uniqueId } returns UUID.randomUUID() }

    private val bossItem: ItemStack = fakeItem().also {
        it.fast().persistentDataContainer.set(TalismanKeys.talisman, PersistentDataType.STRING, "boss_1")
    }

    private val talismanSettings = mockk<TalismanSettings> {
        every { offhandOnly } returns false
        every { readsShulkerBoxes } returns false
        every { topLevelOnly } returns false
        every { limitFor(any()) } returns 4
    }

    private val store = FakeBagStore(bought = 1)
    private val bagSettings = mockk<BagSettings> { every { baseSize(any()) } returns 5 }
    private val bag = BagService(store, bagSettings, itemStore)

    private fun bags(events: RecordingEvents = RecordingEvents()) =
        TalismanBagService(bag, BagUpgradeService(bag, events), bagSettings)

    @Test
    fun `talisman exposes config`() {
        val recipe = TalismanRecipe(listOf("diamond"), permission = null, shapeless = true)
        val crafted = Talisman(
            id = "lucky",
            name = "&aLucky",
            description = emptyList(),
            higherLevelOf = null,
            item = TalismanItem(bossItem, lookup = "emerald", recipe = recipe, craftingRecipe = null),
            effects = TalismanEffects(mockk(), mockk())
        )

        assertEquals("emerald", crafted.itemLookup)
        assertSame(recipe, crafted.recipe)
        assertNull(boss.recipe)
    }

    @Test
    fun `items read talismans`() {
        val items = TalismanItemsService(talismans, itemStore)

        assertSame(boss, items.getTalisman(bossItem))
        assertNull(items.getTalisman(fakeItem(Material.DIRT)))
    }

    @Test
    fun `give rejects bad requests`() {
        val items = TalismanItemsService(talismans, itemStore)

        assertFalse(items.giveTalisman(player, talisman("gone"), 1))
        assertFalse(items.giveTalisman(player, boss, 0))
    }

    @Test
    fun `players read sources`() {
        val active = ActiveTalismanService(talismans, itemStore, talismanSettings, emptyList())
        val players = PlayerTalismansService(active, talismanSettings)

        assertEquals(emptySet<Talisman>(), players.getActiveTalismans(player))

        players.registerItemSource(Function { listOf(bossItem) })
        players.refresh(player)

        assertEquals(setOf(boss), players.getActiveTalismans(player))
        assertEquals(setOf(bossItem), players.getActiveTalismanItems(player))
        assertTrue(players.hasTalisman(player, boss))
        assertFalse(players.hasTalisman(player, talisman("gone")))
        assertEquals(4, players.getTalismanLimit(player))
    }

    @Test
    fun `options come from config`() {
        val options = mockk<TalismanOptions>()
        val bagOptions = mockk<BagOptions>()
        every { talismanSettings.options() } returns options
        every { bagSettings.options() } returns bagOptions

        assertSame(options, PlayerTalismansService(mockk(), talismanSettings).getOptions())
        assertSame(bagOptions, bags().getOptions())
    }

    @Test
    fun `bags read and set slots`() {
        val bags = bags()
        store.saved = listOf(bossItem, fakeItem(Material.DIRT))

        assertEquals(6, bags.getBagSize(player))
        assertEquals(1, bags.getBoughtSlots(player))
        assertEquals(listOf(bossItem), bags.getBagTalismans(player))

        bags.setBoughtSlots(player, -3)

        assertEquals(0, bags.getBoughtSlots(player))
    }

    @Test
    fun `no upgrade buys nothing`() {
        every { bagSettings.upgrade() } returns null

        assertNull(bags().getUpgradeCap())
        assertEquals(BagUpgradeResult.DISABLED, bags().buySlot(player))
    }

    @Test
    fun `buy slot fires the event`() {
        val price = mockk<ConfiguredPrice>(relaxed = true) { every { canAfford(player) } returns true }
        val upgrade = mockk<BagUpgrade> {
            every { maxSize } returns 27
            every { minimumRows } returns 1
            every { priceFor(any()) } returns price
        }
        every { bagSettings.upgrade() } returns upgrade
        bag.useLayout(BagLayout(mapOf(6 to 53), upgrade))

        assertEquals(27, bags().getUpgradeCap())
        assertEquals(BagUpgradeResult.CANCELLED, bags(RecordingEvents { true }).buySlot(player))
        assertEquals(BagUpgradeResult.BOUGHT, bags().buySlot(player))
        assertEquals(2, store.bought)
    }

    @Test
    fun `cancelled open stays shut`() {
        val events = RecordingEvents { true }
        val menu = BagMenu(mockk(), bagSettings, bag, itemStore, mockk(), events)

        assertFalse(TalismanMenusService(menu).openBag(player))
        assertSame(player, (events.fired.single() as TalismanBagOpenEvent).player)
    }
}
