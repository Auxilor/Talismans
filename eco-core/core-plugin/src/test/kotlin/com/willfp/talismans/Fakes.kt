package com.willfp.talismans

import com.willfp.talismans.core.registry.ConfigDrivenRegistry
import com.willfp.talismans.talismans.service.Talisman
import com.willfp.talismans.talismans.service.TalismanEffects
import com.willfp.talismans.talismans.service.TalismanItem
import com.willfp.talismans.talismans.service.TalismanService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf

/** Lets `TalismanKeys` build keys without a running eco. */
fun offlineKeys() {
    mockkStatic("wiki.ecohub.core.platform.NamespacedKeyUtilsExtensions")
    every { namespacedKeyOf(any<String>(), any<String>()) } answers {
        NamespacedKey(firstArg<String>(), secondArg<String>())
    }
}

/** A talisman that is a higher level of [higherLevelOf]. */
fun talisman(
    id: String = "archery_1",
    higherLevelOf: String? = null,
    item: ItemStack = mockk(relaxed = true)
): Talisman {
    offlineKeys()

    return Talisman(
        id = id,
        name = "&a${id.uppercase()}",
        description = listOf("&7Deal more damage"),
        higherLevelOf = higherLevelOf,
        item = TalismanItem(item, recipe = null),
        effects = TalismanEffects(mockk(), mockk())
    )
}

fun talismanServiceOf(vararg talismans: Talisman): TalismanService = TalismanService(
    mockk<ConfigDrivenRegistry<Talisman>> {
        every { all() } returns talismans.toList()
        every { find(any()) } answers { talismans.firstOrNull { talisman -> talisman.id == firstArg<String?>() } }
    }
)
