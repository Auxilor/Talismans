package wiki.ecohub.talismans

import wiki.ecohub.talismans.core.event.EventDispatcher
import wiki.ecohub.talismans.core.registry.ConfigDrivenRegistry
import wiki.ecohub.talismans.talismans.service.Talisman
import wiki.ecohub.talismans.talismans.service.TalismanEffects
import wiki.ecohub.talismans.talismans.service.TalismanItem
import wiki.ecohub.talismans.talismans.service.TalismanService
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.NamespacedKey
import org.bukkit.event.Cancellable
import org.bukkit.event.Event
import org.bukkit.inventory.ItemStack
import wiki.ecohub.core.platform.namespacedKeyOf
import java.util.concurrent.CopyOnWriteArrayList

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
        item = TalismanItem(item, lookup = "emerald", recipe = null, craftingRecipe = null),
        effects = TalismanEffects(mockk(), mockk())
    )
}

fun talismanServiceOf(vararg talismans: Talisman): TalismanService = TalismanService(
    mockk<ConfigDrivenRegistry<Talisman>> {
        every { all() } returns talismans.toList()
        every { find(any()) } answers { talismans.firstOrNull { talisman -> talisman.id == firstArg<String?>() } }
    }
)

/** Records every event fired, cancelling those [cancel] picks. */
class RecordingEvents(private val cancel: (Event) -> Boolean = { false }) : EventDispatcher {
    val fired = CopyOnWriteArrayList<Event>()

    override fun dispatch(event: Event): Boolean {
        fired += event

        if (cancel(event) && event is Cancellable) {
            event.isCancelled = true
        }

        return event !is Cancellable || !event.isCancelled
    }
}
