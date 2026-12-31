package wiki.ecohub.talismans.effectssystem

import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.holder.slot.SlotTypes
import wiki.ecohub.talismans.talismans.service.ActiveTalismanService

/** Every effects system node Talismans adds. */
class EffectsSystemRegistrations(
    private val active: ActiveTalismanService
) {
    /** On load, so configs compiled during the first reload can use them. */
    fun registerConditions() {
        Conditions.register(ConditionHasTalisman(active))
    }

    fun registerSlotTypes() {
        SlotTypes.register(SlotTypeTalisman(active))
    }
}
