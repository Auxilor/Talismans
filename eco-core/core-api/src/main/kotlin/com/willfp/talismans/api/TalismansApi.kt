package com.willfp.talismans.api

import com.willfp.talismans.api.talisman.TalismansManager
import org.bukkit.Bukkit

/** Talismans' public API, registered with Bukkit's services manager while Talismans is enabled. */
interface TalismansApi {
    /** Every loaded talisman. */
    val talismans: TalismansManager

    companion object {
        @JvmStatic
        fun get(): TalismansApi =
            Bukkit.getServicesManager().load(TalismansApi::class.java) ?: error("Talismans is not enabled")
    }
}
