package wiki.ecohub.talismans.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder

internal fun CommandBuilder<CommandSender>.bagCommand(services: CommandServices) = playerSubcommand(
    name = "bag",
    permission = "talismans.command.bag"
) {
    executes {
        services.bagMenu.open(sender)
    }
}
