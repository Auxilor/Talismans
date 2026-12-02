package com.willfp.talismans.command

import com.willfp.talismans.TalismansPlugin
import com.willfp.talismans.talismans.Talismans
import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand

internal fun TalismansPlugin.talismansCommand() = command(
    name = "talismans",
    permission = "talismans.command.talismans"
) {
    aliases("talis", "tal", "talismen", "talisman")

    reloadSubcommand(
        "talismans.command.reload",
        "count" to { Talismans.values().size }
    )
    giveCommand()
    bagCommand()
    bagSlotsCommand()
}
