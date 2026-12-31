package wiki.ecohub.talismans.commands

import wiki.ecohub.talismans.bag.service.BagService
import wiki.ecohub.talismans.bag.ui.BagMenu
import wiki.ecohub.talismans.talismans.service.TalismanService

/** What the commands call. */
class CommandServices(
    val talismans: TalismanService,
    val bag: BagService,
    val bagMenu: BagMenu
)
