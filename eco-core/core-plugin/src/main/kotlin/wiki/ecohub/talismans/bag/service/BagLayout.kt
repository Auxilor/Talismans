package wiki.ecohub.talismans.bag.service

import wiki.ecohub.talismans.bag.integration.BagUpgrade
import wiki.ecohub.talismans.bag.model.MAX_BAG_ROWS
import wiki.ecohub.talismans.bag.model.bagRows
import wiki.ecohub.talismans.bag.model.upgradeCap

/** How many bag slots each menu height has, and the upgrade button, as last built. */
class BagLayout(
    private val slotCounts: Map<Int, Int>,
    val upgrade: BagUpgrade?
) {
    /** The menu height that shows [size] bag slots and the upgrade button. */
    fun rowsFor(size: Int): Int = bagRows(size = size, minimumRows = upgrade?.minimumRows ?: 1, slotCounts = slotCounts)

    /** The largest size slots can be bought up to: `max-size`, or fewer if the tallest menu cannot show it. */
    fun upgradeCap(upgrade: BagUpgrade): Int =
        upgradeCap(maxSize = upgrade.maxSize, displayableSlots = slotCounts[MAX_BAG_ROWS] ?: 0)

    companion object {
        /** Before the first build. */
        val EMPTY = BagLayout(emptyMap(), null)
    }
}
