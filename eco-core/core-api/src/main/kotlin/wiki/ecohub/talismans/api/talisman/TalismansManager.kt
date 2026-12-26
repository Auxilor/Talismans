package wiki.ecohub.talismans.api.talisman

/** Every loaded talisman. */
interface TalismansManager {
    /** Every loaded talisman, sorted by id. */
    fun getTalismans(): Collection<Talisman>

    /** The talisman with [id], or null when there is none. */
    fun getTalisman(id: String): Talisman?

    /** The loaded talisman [talisman] is a higher level of, or null when there is none. */
    fun getLowerLevel(talisman: Talisman): Talisman?
}
