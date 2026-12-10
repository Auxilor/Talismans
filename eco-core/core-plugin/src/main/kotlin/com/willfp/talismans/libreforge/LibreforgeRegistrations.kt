package com.willfp.talismans.libreforge

import com.willfp.talismans.talismans.service.ActiveTalismanService
import wiki.ecohub.rules.condition.Conditions
import wiki.ecohub.rules.holder.slot.SlotTypes

/** Every libreforge node Talismans adds. */
class LibreforgeRegistrations(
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
