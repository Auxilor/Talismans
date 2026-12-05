package com.willfp.talismans.core.api

import com.willfp.talismans.api.TalismansApi
import com.willfp.talismans.api.talisman.TalismansManager

/** The API, as registered with the services manager. */
class TalismansServices(
    override val talismans: TalismansManager
) : TalismansApi
