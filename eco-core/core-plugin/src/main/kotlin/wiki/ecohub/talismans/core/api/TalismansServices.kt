package wiki.ecohub.talismans.core.api

import wiki.ecohub.talismans.api.TalismansApi
import wiki.ecohub.talismans.api.bag.TalismanBagManager
import wiki.ecohub.talismans.api.item.TalismanItemsManager
import wiki.ecohub.talismans.api.menu.TalismanMenusManager
import wiki.ecohub.talismans.api.player.PlayerTalismansManager
import wiki.ecohub.talismans.api.talisman.TalismansManager

/** The API, as registered with the services manager. */
class TalismansServices(
    override val talismans: TalismansManager,
    override val items: TalismanItemsManager,
    override val players: PlayerTalismansManager,
    override val bags: TalismanBagManager,
    override val menus: TalismanMenusManager
) : TalismansApi
