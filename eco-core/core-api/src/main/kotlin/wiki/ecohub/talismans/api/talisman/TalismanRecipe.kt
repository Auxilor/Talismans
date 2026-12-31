package wiki.ecohub.talismans.api.talisman

/** A craftable talisman's recipe. */
data class TalismanRecipe(
    /** `recipe`: the ingredient lookup strings. */
    val ingredients: List<String>,
    /** `crafting-permission`, or the older `recipe-permission`: needed to craft it, or null for none. */
    val permission: String?,
    /** `shapeless`. */
    val shapeless: Boolean
)
