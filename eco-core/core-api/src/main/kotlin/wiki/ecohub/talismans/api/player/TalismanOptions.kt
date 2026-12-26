package wiki.ecohub.talismans.api.player

/** The `config.yml` settings for where talismans are read from and which count. */
data class TalismanOptions(
    /** The places talismans are read from. */
    val sources: TalismanSources,
    /** `top-level-only`: of a talisman and its lower levels, only the highest counts. */
    val topLevelOnly: Boolean,
    /** `talisman-limit`: the most talismans that count; 0 to use `talismans.limit.<n>` permissions. */
    val talismanLimit: Int,
    /** `prevent-talisman-shulker-place`. */
    val preventShulkerPlace: Boolean,
    /** `crafting.discover`: players get talisman recipes in their recipe book. */
    val discoverRecipes: Boolean
)

/** The `config.yml` settings for the places talismans are read from. The bag is always read. */
data class TalismanSources(
    /** `read-inventory`. */
    val inventory: Boolean,
    /** `read-enderchest`. */
    val enderChest: Boolean,
    /** `read-shulkerboxes`: talismans in shulker boxes count. */
    val shulkerBoxes: Boolean,
    /** `offhand-only`: only the offhand and the bag are read. */
    val offhandOnly: Boolean
)
