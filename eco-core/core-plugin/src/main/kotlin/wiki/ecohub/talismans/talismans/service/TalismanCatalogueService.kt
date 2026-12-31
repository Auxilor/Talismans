package wiki.ecohub.talismans.talismans.service

import wiki.ecohub.talismans.api.talisman.Talisman as ApiTalisman
import wiki.ecohub.talismans.api.talisman.TalismansManager

/** The loaded talismans, for the API. */
class TalismanCatalogueService(
    private val talismans: TalismanService
) : TalismansManager {
    override fun getTalismans(): Collection<Talisman> = talismans.all()

    override fun getTalisman(id: String): Talisman? = talismans.find(id)

    override fun getLowerLevel(talisman: ApiTalisman): Talisman? = talismans.find(talisman.higherLevelOf)
}
