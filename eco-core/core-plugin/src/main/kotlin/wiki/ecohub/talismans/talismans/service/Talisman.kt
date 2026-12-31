package wiki.ecohub.talismans.talismans.service

import wiki.ecohub.talismans.api.talisman.Talisman as ApiTalisman
import wiki.ecohub.talismans.api.talisman.TalismanRecipe
import org.bukkit.inventory.ItemStack

/** A talisman loaded from `talismans/<id>.yml`. */
class Talisman(
    override val id: String,
    override val name: String,
    override val description: List<String>,
    override val higherLevelOf: String?,
    val item: TalismanItem,
    effects: TalismanEffects
) : ApiTalisman {
    /** The libreforge holder giving this talisman's effects to players carrying it. */
    val holder = TalismanHolder(this, effects)

    override val itemLookup: String
        get() = item.lookup

    override val recipe: TalismanRecipe?
        get() = item.recipe

    override val itemStack: ItemStack
        get() = item.itemStack

    override fun equals(other: Any?): Boolean = other is Talisman && other.id == id

    override fun hashCode(): Int = id.hashCode()

    override fun toString(): String = "Talisman{$id}"
}
