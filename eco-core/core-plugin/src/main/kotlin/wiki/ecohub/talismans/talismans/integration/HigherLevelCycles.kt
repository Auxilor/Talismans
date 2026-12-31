package wiki.ecohub.talismans.talismans.integration

import wiki.ecohub.talismans.talismans.model.higherLevelCycle
import wiki.ecohub.talismans.talismans.service.TalismanService
import java.util.logging.Logger

/** Warns about talismans whose `higherLevelOf` chain leads back to themselves. */
class HigherLevelCycles(
    private val logger: Logger,
    private val talismans: TalismanService
) {
    fun warn() {
        for (talisman in talismans.all()) {
            val cycle = higherLevelCycle(talisman.id, talismans::lowerLevelOf) ?: continue

            logger.warning(
                "Talisman '${talisman.id}' is in a higherLevelOf cycle " +
                    "(${cycle.joinToString(", ")}). Fix higherLevelOf in its config."
            )
        }
    }
}
