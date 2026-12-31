package wiki.ecohub.talismans.effectssystem

import org.bukkit.entity.Player
import wiki.ecohub.config.ArgType
import wiki.ecohub.config.Config
import wiki.ecohub.config.arguments
import wiki.ecohub.core.registry.NoCompileData
import wiki.ecohub.rules.condition.Condition
import wiki.ecohub.rules.holder.Dispatcher
import wiki.ecohub.rules.holder.ProvidedHolder
import wiki.ecohub.rules.holder.get
import wiki.ecohub.talismans.talismans.service.ActiveTalismanService
import wiki.ecohub.talismans.talismans.service.TalismanHolder
import wiki.ecohub.ui.text.containsIgnoreCase

class ConditionHasTalisman(
    private val active: ActiveTalismanService
) : Condition<NoCompileData>("has_talisman") {
    override val description = "Passes when the player has the specified talisman."

    override val categories = setOf("inventory")

    override val arguments = arguments {
        require(
            name = "talisman",
            message = "You must specify the talisman!",
            description = "The id of the talisman to check for.",
            type = ArgType.STRING,
            example = "experience_1"
        )
    }

    override fun isMet(
        dispatcher: Dispatcher<*>,
        config: Config,
        holder: ProvidedHolder,
        compileData: NoCompileData
    ): Boolean {
        val player = dispatcher.get<Player>() ?: return false

        return active.holdersOn(player)
            .mapNotNull { (it.holder as? TalismanHolder)?.run { talisman.id } }
            .containsIgnoreCase(config.getString("talisman"))
    }
}
