package com.willfp.talismans.bag

import com.willfp.talismans.plugin
import com.willfp.talismans.talismans.util.TalismanChecks
import org.bukkit.Bukkit
import org.bukkit.Material
import org.bukkit.OfflinePlayer
import org.bukkit.entity.Player
import org.bukkit.event.EventHandler
import org.bukkit.event.Listener
import org.bukkit.event.player.PlayerQuitEvent
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.highestNumericalPermission
import wiki.ecohub.data.PersistentDataKey
import wiki.ecohub.data.PersistentDataKeyType
import wiki.ecohub.game.drop.DropQueue
import wiki.ecohub.game.entity.player.profile
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.game.item.toSNBT
import wiki.ecohub.modules.menus.SlotLocation
import wiki.ecohub.modules.menus.component.closeButton
import wiki.ecohub.modules.menus.getConfigItem
import wiki.ecohub.modules.menus.getSlotLocations
import wiki.ecohub.modules.menus.menu
import wiki.ecohub.modules.menus.menu.Menu
import wiki.ecohub.modules.menus.menu.MenuBuilder
import wiki.ecohub.modules.menus.onLeftClick
import wiki.ecohub.modules.menus.slot
import wiki.ecohub.modules.menus.slot.ConfigSlot
import wiki.ecohub.ui.placeholder.PlaceholderManager
import wiki.ecohub.ui.placeholder.type.PlayerPlaceholder
import java.util.*
import java.util.concurrent.ConcurrentHashMap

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

private val Menu.talismanBagLoaded
    get() = MenuState(this, "talisman_bag_loaded", false)

object TalismanBag : Listener {
    private val menus = ConcurrentHashMap<Int, Menu>()

    private val bagSlotCounts = ConcurrentHashMap<Int, Int>()

    @Volatile
    private lateinit var legacyKey: PersistentDataKey<List<String>>

    @Volatile
    private lateinit var key: PersistentDataKey<List<String>>

    @Volatile
    private lateinit var bagSlotsKey: PersistentDataKey<Int>

    @Volatile
    private lateinit var emptyItem: ItemStack

    @Volatile
    private var upgrade: BagUpgrade? = null

    private val savedItems = ConcurrentHashMap<UUID, List<ItemStack>>()

    private val Player.baseBagSize: Int
        get() {
            val configSize = plugin.configYml.getInt("bag.size")
            if (configSize > 0) {
                return configSize
            }

            val highest = this.highestNumericalPermission("talismans.bagsize", -1.0).toInt()
            return if (highest < 0) {
                UNLIMITED_BAG_SIZE
            } else {
                highest
            }
        }

    private val Player.bagSize: Int
        get() = effectiveBagSize(base = baseBagSize, bought = getBoughtSlots(this))

    private val BagUpgrade?.reservedLocations: List<SlotLocation>
        get() = this?.locations.orEmpty()

    private fun ItemStack.isDroppedFromBag(): Boolean =
        TalismanChecks.getTalismanOnItem(this) == null && !isSimilar(emptyItem)

    fun getBoughtSlots(player: OfflinePlayer): Int = player.profile.read(bagSlotsKey)

    fun setBoughtSlots(player: OfflinePlayer, slots: Int) {
        player.profile.write(bagSlotsKey, slots.coerceAtLeast(0))
    }

    internal fun update() {
        legacyKey = PersistentDataKey(
            plugin.namespacedKeyFactory.create("talisman_bag"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        )

        key = PersistentDataKey(
            plugin.namespacedKeyFactory.create("bag"),
            PersistentDataKeyType.STRING_LIST,
            emptyList()
        )

        bagSlotsKey = PersistentDataKey(
            plugin.namespacedKeyFactory.create("bag_slots"),
            PersistentDataKeyType.INT,
            0
        )

        val blockedLore = plugin.configYml.getStrings("bag.blocked-item-lore")
        emptyItem = plugin.configYml.getSubsectionOrNull("bag.blocked-item")?.getConfigItem(lore = blockedLore)
            ?: ItemStackBuilder(Items.lookup(plugin.configYml.getString("bag.blocked-item")))
                .addLoreLines(blockedLore)
                .build()

        val customSlots = plugin.configYml.getSubsections("bag.custom-slots")
            .map { ConfigSlot(it) to it.getSlotLocations() }

        val close = closeButton(plugin.configYml.getSubsection("bag.close"), enabledByDefault = false)

        val bagUpgrade = readUpgrade().also { upgrade = it }

        val reserved = customSlots.flatMap { it.second }.toSet() +
                (if (close.isEnabled) close.locations else emptyList()) +
                bagUpgrade.reservedLocations

        for (rows in 1..6) {
            val bagLocations = (1..rows)
                .flatMap { row -> (1..9).map { column -> SlotLocation(row, column) } }
                .filterNot { it in reserved }

            bagSlotCounts[rows] = bagLocations.size

            menus[rows] = menu(rows) {
                setTitle(plugin.configYml.getFormattedString("bag.title"))

                allowChangingHeldItem()

                for ((index, location) in bagLocations.withIndex()) {
                    setSlot(row = location.row, column = location.column, slot = slot({ player, menu ->
                        if (index >= player.bagSize) {
                            emptyItem
                        } else {
                            menu.talismanBag[player].getOrNull(index)?.clone() ?: ItemStack(Material.AIR)
                        }
                    }) {
                        setCaptive(true)
                        notCaptiveFor { index >= it.bagSize }

                        setCaptiveFilter { _, _, itemStack ->
                            TalismanChecks.getTalismanOnItem(itemStack) != null
                        }
                    })
                }

                for ((slot, locations) in customSlots) {
                    for ((row, column) in locations.filter { it.row <= rows }) {
                        setSlot(row, column, slot)
                    }
                }

                if (close.isEnabled) {
                    for ((row, column) in close.locations.filter { it.row <= rows }) {
                        setSlot(row, column, close.getSlotAt(row, column))
                    }
                }

                addUpgradeSlot(rows, bagUpgrade)

                onOpen { player, menu ->
                    menu.talismanBag[player] = player.profile.read(legacyKey).map { Items.lookup(it).getItem() } +
                            player.profile.read(key).mapNotNull { Items.fromSNBT(it) }
                    menu.talismanBagLoaded[player] = true
                }

                onRender { player, menu ->
                    if (menu.talismanBagLoaded[player]) {
                        val toWrite = menu.getCaptiveItems(player)
                            .filterNot { EmptyTestableItem().matches(it) }
                            .filter { TalismanChecks.getTalismanOnItem(it) != null }

                        if (savedItems.put(player.uniqueId, toWrite) != toWrite) {
                            player.profile.write(key, toWrite.map { it.toSNBT() })
                        }
                    }
                }

                onClose { event, menu ->
                    val player = event.player as Player

                    val items = menu.getCaptiveItems(player)
                        .filterNot { EmptyTestableItem().matches(it) }

                    if (menu.talismanBagLoaded[player]) {
                        val toWrite = items.filter { TalismanChecks.getTalismanOnItem(it) != null }

                        player.profile.write(key, toWrite.map { it.toSNBT() })
                        player.profile.write(legacyKey, emptyList())
                    }

                    val toDrop = items.filter { it.isDroppedFromBag() }

                    DropQueue(player)
                        .setLocation(player.eyeLocation)
                        .giveDirectly()
                        .addItems(toDrop)
                        .push()
                }
            }
        }

        PlaceholderManager.registerPlaceholder(
            PlayerPlaceholder(
                plugin,
                "bagsize"
            ) { it.bagSize.toString() }
        )

        PlaceholderManager.registerPlaceholder(
            PlayerPlaceholder(
                plugin,
                "bag_slots"
            ) { getBoughtSlots(it).toString() }
        )
    }

    private fun readUpgrade(): BagUpgrade? = plugin.configYml.getSubsectionOrNull("bag.upgrade")
        ?.takeIf { it.getBool("enabled") }
        ?.let { BagUpgrade(it) }

    private val BagUpgrade.cap: Int
        get() = upgradeCap(maxSize = maxSize, displayableSlots = bagSlotCounts.getValue(MAX_BAG_ROWS))

    private fun MenuBuilder.addUpgradeSlot(rows: Int, bagUpgrade: BagUpgrade?) {
        bagUpgrade ?: return

        val upgradeSlot = slot({ player, _ ->
            bagUpgrade.buildItem(player, size = player.bagSize, cap = bagUpgrade.cap, bought = getBoughtSlots(player))
        }) {
            onLeftClick { player, _, _, _ -> buySlot(player, bagUpgrade) }
        }

        for ((row, column) in bagUpgrade.locations.filter { it.row <= rows }) {
            setSlot(row, column, upgradeSlot)
        }
    }

    private fun Player.bagRows(): Int =
        bagRows(size = bagSize, minimumRows = upgrade?.minimumRows ?: 1, slotCounts = bagSlotCounts)

    fun open(player: Player) {
        menus.getValue(player.bagRows()).open(player)
    }

    private fun buySlot(player: Player, bagUpgrade: BagUpgrade) {
        val size = player.bagSize
        val price = bagUpgrade.priceFor(size + 1)

        when {
            size >= bagUpgrade.cap -> {
                player.sendMessage(plugin.langYml.getMessage("bag-upgrade-max"))
            }

            !price.canAfford(player) -> {
                player.sendMessage(
                    plugin.langYml.getMessage("bag-upgrade-cannot-afford")
                        .replace(oldValue = "%price%", newValue = price.getDisplay(player))
                )
            }

            else -> {
                price.pay(player)
                setBoughtSlots(player, getBoughtSlots(player) + 1)

                player.sendMessage(
                    plugin.langYml.getMessage("bag-upgrade-success")
                        .replace(oldValue = "%size%", newValue = player.bagSize.toString())
                )

                player.closeInventory()
                plugin.scheduler.on(player).runLater(1) {
                    if (player.isOnline) {
                        open(player)
                    }
                }
            }
        }
    }

    @EventHandler
    fun onQuit(event: PlayerQuitEvent) {
        val uuid = event.player.uniqueId

        plugin.scheduler.global().runLater(1) {
            if (Bukkit.getPlayer(uuid) == null) {
                savedItems.remove(uuid)
            }
        }
    }

    fun getTalismans(player: Player): List<ItemStack> {
        return savedItems.computeIfAbsent(player.uniqueId) {
            val legacyItems = player.profile.read(legacyKey)
                .asSequence()
                .map { id -> Items.lookup(id).getItem() }
                .filterNot { EmptyTestableItem().matches(it) }
                .filter { TalismanChecks.getTalismanOnItem(it) != null }
                .toList()

            val items = player.profile.read(key)
                .mapNotNull { Items.fromSNBT(it) }
                .filter { TalismanChecks.getTalismanOnItem(it) != null }

            (legacyItems + items).toList()
        }
    }
}
