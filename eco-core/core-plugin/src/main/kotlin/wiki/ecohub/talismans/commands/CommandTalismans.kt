package wiki.ecohub.talismans.commands

import wiki.ecohub.core.command.command
import wiki.ecohub.core.command.reloadSubcommand
import wiki.ecohub.core.plugin.EcoPlugin

internal fun EcoPlugin.talismansCommand(services: CommandServices) = command(
    name = "talismans",
    permission = "talismans.command.talismans"
) {
    aliases("talis", "tal", "talismen", "talisman")

    reloadSubcommand(
        "talismans.command.reload",
        "count" to { services.talismans.all().size }
    )
    giveCommand(services)
    bagCommand(services)
    bagSlotsCommand(services)
}
