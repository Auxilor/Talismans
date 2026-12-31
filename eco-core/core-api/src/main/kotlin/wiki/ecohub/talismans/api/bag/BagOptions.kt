package wiki.ecohub.talismans.api.bag

/** The `bag` section of `config.yml`. */
data class BagOptions(
    /** `bag.title`, formatted. */
    val title: String,
    /** `bag.size`: every player's base bag size; 0 to use `talismans.bagsize.<n>` permissions. */
    val size: Int,
    /** `bag.close.enabled`: the bag has a close button. */
    val closeButton: Boolean,
    /** `bag.upgrade`, or null when it is not enabled. */
    val upgrade: BagUpgradeOptions?
)

/** The `bag.upgrade` section: the button that buys one more bag slot. */
data class BagUpgradeOptions(
    /** `bag.upgrade.max-size`: the largest size slots can be bought up to. */
    val maxSize: Int
)

/** What buying a bag slot did. */
enum class BagUpgradeResult {
    /** The slot was paid for and added. */
    BOUGHT,

    /** The bag is already at its largest size. */
    MAX,

    /** The player cannot pay for the next slot. */
    CANNOT_AFFORD,

    /** `TalismanBagUpgradeEvent` was cancelled. */
    CANCELLED,

    /** `bag.upgrade` is not enabled. */
    DISABLED
}
