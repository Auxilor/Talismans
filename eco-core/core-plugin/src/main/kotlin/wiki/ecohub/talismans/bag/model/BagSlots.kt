package wiki.ecohub.talismans.bag.model

const val UNLIMITED_BAG_SIZE = 10_000

const val MAX_BAG_ROWS = 6

fun effectiveBagSize(base: Int, bought: Int): Int {
    if (base >= UNLIMITED_BAG_SIZE) {
        return base
    }

    return (base.toLong() + bought.coerceAtLeast(0)).coerceAtMost(UNLIMITED_BAG_SIZE.toLong()).toInt()
}

fun upgradeCap(maxSize: Int, displayableSlots: Int): Int = minOf(a = maxSize, b = displayableSlots)

fun bagRows(size: Int, minimumRows: Int, slotCounts: Map<Int, Int>): Int =
    (minimumRows.coerceIn(minimumValue = 1, maximumValue = MAX_BAG_ROWS)..MAX_BAG_ROWS)
        .firstOrNull { slotCounts[it] ?: 0 >= size }
        ?: MAX_BAG_ROWS

enum class BagSlotAction {
    ADD,
    SET,
    REMOVE;

    fun apply(current: Int, amount: Int): Int = when (this) {
        ADD -> current.toLong() + amount
        SET -> amount.toLong()
        REMOVE -> current.toLong() - amount
    }.coerceIn(minimumValue = 0, maximumValue = Int.MAX_VALUE.toLong()).toInt()

    companion object {
        fun fromArg(arg: String): BagSlotAction? = entries.firstOrNull { it.name.equals(arg, ignoreCase = true) }
    }
}

/** What clicking the upgrade button does. */
enum class BagUpgradeStatus {
    /** The bag is already at its largest size. */
    MAX,

    /** The player cannot pay for the next slot. */
    CANNOT_AFFORD,

    /** The next slot can be bought. */
    BUYABLE,

    /** The next slot could be bought, but `TalismanBagUpgradeEvent` was cancelled. */
    CANCELLED
}

/** Whether a bag of [size] can grow past [cap]; [canAfford] is only asked when it can. */
fun upgradeStatus(size: Int, cap: Int, canAfford: () -> Boolean): BagUpgradeStatus = when {
    size >= cap -> BagUpgradeStatus.MAX
    !canAfford() -> BagUpgradeStatus.CANNOT_AFFORD
    else -> BagUpgradeStatus.BUYABLE
}
