package wiki.ecohub.talismans.talismans.integration

import wiki.ecohub.game.lookup.LookupKey
import wiki.ecohub.talismans.api.talisman.TalismanRecipe
import wiki.ecohub.talismans.core.error.LoadContext
import wiki.ecohub.talismans.core.persistence.TalismanKeys
import wiki.ecohub.talismans.core.registry.ConfigLoader
import wiki.ecohub.talismans.talismans.service.Talisman
import wiki.ecohub.talismans.talismans.service.TalismanEffects
import wiki.ecohub.talismans.talismans.service.TalismanItem
import wiki.ecohub.talismans.talismans.service.TalismanItemStore
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.config.Config
import wiki.ecohub.core.plugin.EcoPlugin
import wiki.ecohub.game.item.CustomItem
import wiki.ecohub.game.item.Items
import wiki.ecohub.game.item.builder.ItemStackBuilder
import wiki.ecohub.game.item.lookup.EmptyTestableItem
import wiki.ecohub.modules.recipe.crafting.Recipes
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.effect.Effects
import wiki.ecohub.ui.display.Display
import wiki.ecohub.ui.text.formatEco

/** Reads a talisman from `talismans/`, and registers its custom item and recipe. */
class TalismanLoader(
    private val plugin: EcoPlugin,
    private val itemStore: () -> TalismanItemStore
) : ConfigLoader<Talisman> {
    override fun load(id: String, config: Config, context: LoadContext): Talisman? {
        val base = Items.lookup(config.getString("item"))
        if (base is EmptyTestableItem) {
            context.violation(param = "item", message = "Item specified in $id is invalid!")
            return null
        }

        val name = config.getString("name")
        val description = config.getStrings("description")
        itemStore().registerMaterial(base.getItem().type)

        val item = ItemStackBuilder(base.getItem())
            .setAmount(1)
            .setDisplayName(name.formatEco())
            .addLoreLines(description.map { Display.PREFIX + it.formatEco() })
            .writeMetaKey(TalismanKeys.talisman, PersistentDataType.STRING, id)
            .build()

        @LookupKey("talismans:<id>")
        CustomItem(TalismanKeys.holder(id), { itemStore().talismanOf(it)?.id == id }, item.clone()).register()

        return Talisman(
            id = id,
            name = name,
            description = description,
            higherLevelOf = config.getStringOrNull("higherLevelOf"),
            item = talismanItem(id, item, config),
            effects = TalismanEffects(
                effects = Effects.compile(config.getSubsections("effects"), context.violationContext),
                conditions = Conditions.compile(config.getSubsections("conditions"), context.violationContext)
            )
        )
    }

    private fun recipeSettings(config: Config): TalismanRecipe? = config.getBool("craftable").takeIf { it }?.let {
        TalismanRecipe(
            ingredients = config.getStrings("recipe"),
            permission = config.getStringOrNull("crafting-permission") ?: config.getStringOrNull("recipe-permission"),
            shapeless = config.getBool("shapeless")
        )
    }

    private fun talismanItem(id: String, item: ItemStack, config: Config): TalismanItem {
        val recipe = recipeSettings(config)

        return TalismanItem(
            item = item,
            lookup = config.getString("item"),
            recipe = recipe,
            craftingRecipe = recipe?.let {
                Recipes.createAndRegisterRecipe(plugin, id, item.clone(), it.ingredients, it.permission, it.shapeless)
            }
        )
    }
}
