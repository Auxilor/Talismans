package wiki.ecohub.talismans.commands

import wiki.ecohub.talismans.bag.model.BagSlotAction
import org.bukkit.command.CommandSender
import wiki.ecohub.core.command.CommandBuilder
import wiki.ecohub.core.command.knownPlayer

private val slotCompletions = listOf("1", "2", "5", "10")

private const val AMOUNT_ARGS = 3

internal fun CommandBuilder<CommandSender>.bagSlotsCommand(services: CommandServices) = subcommand(
    name = "bagslots",
    permission = "talismans.command.bagslots"
) {
    executes {
        val action = args.getOrNull(0)?.let { BagSlotAction.fromArg(it) } ?: fail("needs-action")
        val target = knownPlayer(1, "needs-player")

        val amount = args.getOrNull(2)?.toIntOrNull()?.takeIf { it >= 0 } ?: fail("invalid-amount")

        val slots = action.apply(current = services.bag.boughtSlots(target), amount = amount)
        services.bag.setBoughtSlots(target, slots)

        reply("bagslots-success", "player" to (target.name ?: args[1]), "slots" to slots)
    }

    completes {
        when (args.size) {
            1 -> BagSlotAction.entries.map { it.name.lowercase() }
            2 -> playerNames()
            AMOUNT_ARGS -> slotCompletions
            else -> emptyList()
        }
    }
}
