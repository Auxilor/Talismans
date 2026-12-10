package com.willfp.talismans.core.api

import com.willfp.talismans.api.TalismansApi
import com.willfp.talismans.api.bag.TalismanBagManager
import com.willfp.talismans.api.item.TalismanItemsManager
import com.willfp.talismans.api.menu.TalismanMenusManager
import com.willfp.talismans.api.player.PlayerTalismansManager
import com.willfp.talismans.api.talisman.TalismansManager

/** The API, as registered with the services manager. */
class TalismansServices(
    override val talismans: TalismansManager,
    override val items: TalismanItemsManager,
    override val players: PlayerTalismansManager,
    override val bags: TalismanBagManager,
    override val menus: TalismanMenusManager
) : TalismansApi
