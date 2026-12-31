package wiki.ecohub.talismans.talismans.service

import wiki.ecohub.talismans.api.talisman.TalismanRecipe
import wiki.ecohub.talismans.core.persistence.TalismanKeys
import org.bukkit.inventory.ItemStack
import wiki.ecohub.modules.recipe.crafting.CraftingRecipe
import wiki.ecohub.rules.condition.ConditionList
import wiki.ecohub.rules.effect.EffectList
import wiki.ecohub.rules.holder.Holder

/** A talisman's item and the recipe that crafts it. */
class TalismanItem(
    private val item: ItemStack,
    /** `item`: the lookup string the item is made from. */
    val lookup: String,
    /** The recipe settings when `craftable` is true, or null. */
    val recipe: TalismanRecipe?,
    /** The registered recipe when `craftable` is true, or null. */
    val craftingRecipe: CraftingRecipe?
) {
    /** A fresh copy of the talisman item. */
    val itemStack: ItemStack
        get() = item.clone()
}

/** The effects a talisman gives and the conditions they need. */
class TalismanEffects(
    val effects: EffectList,
    val conditions: ConditionList
)

/** One talisman as a libreforge holder. */
class TalismanHolder(
    val talisman: Talisman,
    effects: TalismanEffects
) : Holder {
    override val id = TalismanKeys.holder(talisman.id)

    override val effects = effects.effects

    override val conditions = effects.conditions

    override fun equals(other: Any?): Boolean = other is TalismanHolder && other.id == id

    override fun hashCode(): Int = id.hashCode()
}
