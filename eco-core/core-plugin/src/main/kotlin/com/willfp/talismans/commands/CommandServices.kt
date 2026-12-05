package com.willfp.talismans.commands

import com.willfp.talismans.bag.service.BagService
import com.willfp.talismans.bag.ui.BagMenu
import com.willfp.talismans.talismans.service.TalismanService

/** What the commands call. */
class CommandServices(
    val talismans: TalismanService,
    val bag: BagService,
    val bagMenu: BagMenu
)
