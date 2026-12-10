package com.willfp.talismans

import com.willfp.talismans.api.TalismansApi
import com.willfp.talismans.bag.integration.BagPlaceholders
import com.willfp.talismans.bag.integration.BagQuitListener
import com.willfp.talismans.bag.integration.BagSettings
import com.willfp.talismans.bag.service.BagService
import com.willfp.talismans.bag.service.BagUpgradeService
import com.willfp.talismans.bag.service.ProfileBagStore
import com.willfp.talismans.bag.service.TalismanBagService
import com.willfp.talismans.bag.ui.BagMenu
import com.willfp.talismans.bag.ui.BagUpgradeButton
import com.willfp.talismans.bag.ui.TalismanMenusService
import com.willfp.talismans.commands.CommandServices
import com.willfp.talismans.commands.talismansCommand
import com.willfp.talismans.core.api.TalismansServices
import com.willfp.talismans.core.error.LoadReport
import com.willfp.talismans.core.event.BukkitEventDispatcher
import com.willfp.talismans.core.persistence.BagDataKeys
import com.willfp.talismans.core.placeholders.PlaceholderRegistrar
import com.willfp.talismans.core.registry.CategoryOptions
import com.willfp.talismans.core.registry.ConfigDrivenRegistry
import com.willfp.talismans.libreforge.LibreforgeRegistrations
import com.willfp.talismans.talismans.integration.HigherLevelCycles
import com.willfp.talismans.talismans.integration.PlayerItemSources
import com.willfp.talismans.talismans.integration.TalismanLoader
import com.willfp.talismans.talismans.integration.TalismanSettings
import com.willfp.talismans.talismans.integration.TalismanTag
import com.willfp.talismans.talismans.service.ActiveTalismanService
import com.willfp.talismans.talismans.service.PlayerTalismansService
import com.willfp.talismans.talismans.service.Talisman
import com.willfp.talismans.talismans.service.TalismanCatalogueService
import com.willfp.talismans.talismans.service.TalismanItemStore
import com.willfp.talismans.talismans.service.TalismanItemsService
import com.willfp.talismans.talismans.service.TalismanService
import com.willfp.talismans.talismans.ui.TalismanDisplay
import org.bukkit.entity.Player
import org.bukkit.event.EventPriority
import org.bukkit.event.Listener
import org.bukkit.plugin.ServicePriority
import wiki.ecohub.config.LegacyLocation
import wiki.ecohub.config.category.NativeConfigCategory
import wiki.ecohub.core.command.EcoCommand
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.block.guard.preventPlacing
import wiki.ecohub.game.item.Items
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.provider.metrics.EcoMetricsChart
import wiki.ecohub.rules.holder.registerSpecificHolderProvider
import wiki.ecohub.rules.holder.registerSpecificRefreshFunction
import wiki.ecohub.ui.display.DisplayModule

private fun chartValue(enabled: Boolean): String = if (enabled) "enabled" else "disabled"

/** Composition root: wiring only. */
class TalismansPlugin : EcoPlugin() {
    private val report = LoadReport().apply { quiet = true }
    private val settings = TalismanSettings(this)

    private val talismanRegistry: ConfigDrivenRegistry<Talisman> = ConfigDrivenRegistry(
        id = "talisman",
        directory = "talismans",
        displayName = "talismans",
        loader = TalismanLoader(this, ::talismanItemStore),
        report = report,
        options = CategoryOptions(
            legacyLocation = LegacyLocation(filename = "talismans.yml", section = "talismans"),
            onBeforeReload = ::unloadTalismans
        )
    )

    private val talismans = TalismanService(talismanRegistry)
    private val itemStore = TalismanItemStore(talismans)

    private val bagSettings = BagSettings(this)
    private val bag = BagService(ProfileBagStore(BagDataKeys()), bagSettings, itemStore)
    private val upgrades = BagUpgradeService(bag, BukkitEventDispatcher)
    private val bagMenu = BagMenu(
        this,
        bagSettings,
        bag,
        itemStore,
        BagUpgradeButton(this, bag, upgrades),
        BukkitEventDispatcher
    )

    private val sources = PlayerItemSources(settings)
    private val active = ActiveTalismanService(
        talismans,
        itemStore,
        settings,
        listOf(bag::talismansOf, sources::inventory, sources::enderChest)
    )

    private val libreforge = LibreforgeRegistrations(active)
    private val placeholderRegistrar = PlaceholderRegistrar(this)

    override fun handleLoad() {
        Items.registerTag(TalismanTag(this, talismans, itemStore))
        libreforge.registerConditions()
    }

    override fun handleEnable() {
        libreforge.registerSlotTypes()

        registerSpecificHolderProvider<Player> { active.holdersOn(it) }
        registerSpecificRefreshFunction<Player> { active.clearCache(it) }

        preventPlacing(EventPriority.LOW) { itemStore.blocksPlacing(it, settings.preventsShulkerPlace) }

        server.servicesManager.register(
            TalismansApi::class.java,
            TalismansServices(
                talismans = TalismanCatalogueService(talismans),
                items = TalismanItemsService(talismans, itemStore),
                players = PlayerTalismansService(active, settings),
                bags = TalismanBagService(bag, upgrades, bagSettings),
                menus = TalismanMenusService(bagMenu)
            ),
            this,
            ServicePriority.Normal
        )
    }

    override fun handleReload() {
        bagMenu.rebuild()
        placeholderRegistrar.registerAll(listOf(BagPlaceholders(bag)))
        HigherLevelCycles(logger, talismans).warn()

        if (!report.quiet) {
            logger.info(report.summary())
        }
        report.reset()
    }

    override fun handleAfterLoad() {
        report.quiet = false
    }

    override fun loadConfigCategories(): List<NativeConfigCategory> = listOf(talismanRegistry)

    override fun loadPluginCommands(): List<EcoCommand> = listOf(
        talismansCommand(CommandServices(talismans, bag, bagMenu))
    )

    override fun loadListeners(): List<Listener> = listOf(BagQuitListener(this, bag))

    override fun loadDisplayModules(): List<DisplayModule> = listOf(TalismanDisplay(this, itemStore))

    override val discoversRecipes: Boolean
        get() = settings.discoversRecipes

    override fun getCustomCharts() = listOf(
        EcoMetricsChart.SingleLine("total_talismans") { talismans.all().size },
        EcoMetricsChart.SimplePie("discover_recipes") { chartValue(discoversRecipes) },
        EcoMetricsChart.SimplePie("read_inventory") { chartValue(settings.readsInventory) },
        EcoMetricsChart.SimplePie("read_enderchest") { chartValue(settings.readsEnderChest) },
        EcoMetricsChart.SimplePie("read_shulkerboxes") { chartValue(settings.readsShulkerBoxes) },
        EcoMetricsChart.SimplePie("top_level_only") { chartValue(settings.topLevelOnly) },
        EcoMetricsChart.SimplePie("offhand_only") { chartValue(settings.offhandOnly) }
    )

    private fun talismanItemStore(): TalismanItemStore = itemStore

    private fun unloadTalismans() {
        for (talisman in talismans.all()) {
            talisman.item.craftingRecipe?.let { Recipes.unregister(it) }
        }

        itemStore.clearMaterials()
    }
}
