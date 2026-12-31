package wiki.ecohub.talismans.commands

import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.itemAmountCompletions
import wiki.ecohub.game.entity.player.giveOrDrop
import wiki.ecohub.game.entity.runOwned
import wiki.ecohub.ui.text.formatEco

private const val AMOUNT_ARGS = 3

/**
 * Gives on the receiver's region, as the console runs off it on Folia.
 */
internal fun CommandBuilder<CommandSender>.giveCommand(services: CommandServices) = subcommand(
    name = "give",
    permission = "talismans.command.give"
) {
    executes {
        val receiver = player(0, "needs-player")
        val talismanName = argument(1, "needs-talisman")
        val amount = intOrDefault(index = 2, default = 1)

        if (amount < 1) {
            fail("invalid-amount")
        }

        val talisman = services.talismans.find(talismanName) ?: fail("invalid-talisman")

        receiver.runOwned(plugin) {
            sender.sendMessage(
                plugin.langYml.getMessage("give-success")
                    .replace(oldValue = "%talisman%", newValue = talisman.name.formatEco())
                    .replace(oldValue = "%recipient%", newValue = receiver.name)
            )

            receiver.giveOrDrop(talisman.itemStack.apply { this.amount = amount })
        }
    }

    completes {
        when (args.size) {
            1 -> playerNames()
            2 -> services.talismans.all().map { it.id }
            AMOUNT_ARGS -> itemAmountCompletions
            else -> emptyList()
        }
    }
}
