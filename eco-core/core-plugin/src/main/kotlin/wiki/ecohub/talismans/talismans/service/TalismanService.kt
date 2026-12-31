package wiki.ecohub.talismans.talismans.service

import wiki.ecohub.talismans.core.registry.ConfigDrivenRegistry

/** The loaded talismans. */
class TalismanService(
    private val registry: ConfigDrivenRegistry<Talisman>
) {
    fun all(): Collection<Talisman> = registry.all()

    fun find(id: String?): Talisman? = registry.find(id)

    /** The loaded talisman [talisman] is a higher level of, or null. */
    fun lowerLevelOf(talisman: Talisman): Talisman? = find(talisman.higherLevelOf)

    /** The id of the loaded talisman the talisman with [id] is a higher level of, or null. */
    fun lowerLevelOf(id: String): String? = find(id)?.let { lowerLevelOf(it) }?.id
}
