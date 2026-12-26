package wiki.ecohub.talismans.bag.ui

import wiki.ecohub.talismans.api.event.TalismanBagOpenEvent
import wiki.ecohub.talismans.bag.integration.BagSettings
import wiki.ecohub.talismans.bag.model.MAX_BAG_ROWS
import wiki.ecohub.talismans.bag.service.BagLayout
import wiki.ecohub.talismans.bag.service.BagService
import wiki.ecohub.talismans.core.event.EventDispatcher
import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import org.bukkit.Material
import org.bukkit.entity.Player
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.modules.menus.helper.SlotLocation
import wiki.ecohub.modules.menus.component.ConfigButton
import wiki.ecohub.modules.menus.helper.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.helper.slot
import wiki.ecohub.modules.menus.slot.ConfigSlot
import java.util.concurrent.ConcurrentHashMap

private const val COLUMNS = 9

private val emptyItem = EmptyTestableItem()

private class MenuState<T : Any>(
    private val menu: Menu,
    private val key: String,
    private val default: T
) {
    operator fun get(player: Player): T = menu.getState<T>(player, key) ?: default

    operator fun set(player: Player, value: T) = menu.setState(player, key, value)
}

private val Menu.talismanBag
    get() = MenuState<List<ItemStack>>(this, "talisman_bag", emptyList())

private val Menu.hiddenItems
    get() = MenuState<List<ItemStack>>(this, "talisman_bag_hidden", emptyList())

private val Menu.talismanBagLoaded
    get() = MenuState(this, "talisman_bag_loaded", false)

/** The talisman bag menu, one per height, rebuilt on each reload. */
class BagMenu(
    private val plugin: EcoPlugin,
    private val settings: BagSettings,
    private val bag: BagService,
    private val itemStore: TalismanItemStore,
    private val upgradeButton: BagUpgradeButton,
    private val events: EventDispatcher
) {
    private val menus = ConcurrentHashMap<Int, Menu>()

    /**
     * Opens [player]'s bag unless [TalismanBagOpenEvent] is cancelled.
     *
     * @return False when it was cancelled.
     */
    fun open(player: Player): Boolean {
        if (!events.dispatch(TalismanBagOpenEvent(player))) {
            return false
        }

        menus.getValue(bag.rows(player)).open(player)
        return true
    }

    fun rebuild() {
        val blockedItem = settings.blockedItem()
        val customSlots = settings.customSlots()
        val close = settings.closeButton()
        val upgrade = settings.upgrade()

        val reserved = customSlots.flatMap { it.second }.toSet() +
            (if (close.isEnabled) close.locations else emptyList()) +
            upgrade?.locations.orEmpty()

        val slotCounts = mutableMapOf<Int, Int>()

        for (rows in 1..MAX_BAG_ROWS) {
            val bagLocations = (1..rows)
                .flatMap { row -> (1..COLUMNS).map { column -> SlotLocation(row, column) } }
                .filterNot { it in reserved }

            slotCounts[rows] = bagLocations.size

            menus[rows] = menu(rows) {
                setTitle(settings.title)
                allowChangingHeldItem()
                addBagSlots(bagLocations, blockedItem)
                addCustomSlots(rows, customSlots)
                addCloseButton(rows, close)
                upgrade?.let { upgradeButton.addTo(this, rows, it, ::reopen) }
                saveWith(blockedItem, slotCount = bagLocations.size)
            }
        }

        bag.useLayout(BagLayout(slotCounts, upgrade))
    }

    private fun MenuBuilder.addBagSlots(locations: List<SlotLocation>, blockedItem: ItemStack) {
        for ((index, location) in locations.withIndex()) {
            setSlot(row = location.row, column = location.column, slot = slot({ player, menu ->
                if (index >= bag.size(player)) {
                    blockedItem
                } else {
                    menu.talismanBag[player].getOrNull(index)?.clone() ?: ItemStack(Material.AIR)
                }
            }) {
                setCaptive(true)
                notCaptiveFor { index >= bag.size(it) }

                setCaptiveFilter { _, _, itemStack ->
                    itemStore.talismanOf(itemStack) != null
                }
            })
        }
    }

    private fun MenuBuilder.addCustomSlots(rows: Int, customSlots: List<Pair<ConfigSlot, List<SlotLocation>>>) {
        for ((slot, locations) in customSlots) {
            for ((row, column) in locations.filter { it.row <= rows }) {
                setSlot(row, column, slot)
            }
        }
    }

    private fun MenuBuilder.addCloseButton(rows: Int, close: ConfigButton) {
        if (!close.isEnabled) {
            return
        }

        for ((row, column) in close.locations.filter { it.row <= rows }) {
            setSlot(row, column, close.getSlotAt(row, column))
        }
    }

    private fun MenuBuilder.saveWith(blockedItem: ItemStack, slotCount: Int) {
        onOpen { player, menu ->
            val contents = bag.contents(player)
            menu.talismanBag[player] = contents
            menu.hiddenItems[player] = contents.drop(minOf(a = bag.size(player), b = slotCount))
            menu.talismanBagLoaded[player] = true
        }

        onRender { player, menu ->
            if (menu.talismanBagLoaded[player]) {
                bag.saveOpen(player, items = menu.getCaptiveItems(player), hidden = menu.hiddenItems[player])
            }
        }

        onClose { event, menu ->
            val player = event.player as Player
            val items = menu.getCaptiveItems(player).filterNot { emptyItem.matches(it) }

            if (menu.talismanBagLoaded[player]) {
                bag.saveClosed(player, items = items, hidden = menu.hiddenItems[player])
            }

            DropQueue(player)
                .setLocation(player.eyeLocation)
                .giveDirectly()
                .addItems(items.filter { itemStore.talismanOf(it) == null && !it.isSimilar(blockedItem) })
                .push()
        }
    }

    private fun reopen(player: Player) {
        player.closeInventory()
        plugin.scheduler.onEntity(player).runLater(1) {
            if (player.isOnline) {
                open(player)
            }
        }
    }
}
