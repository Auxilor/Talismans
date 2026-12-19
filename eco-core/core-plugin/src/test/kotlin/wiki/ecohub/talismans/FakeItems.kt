package wiki.ecohub.talismans

import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import org.bukkit.Material
import org.bukkit.NamespacedKey
import org.bukkit.inventory.ItemStack
import org.bukkit.persistence.PersistentDataContainer
import org.bukkit.persistence.PersistentDataType
import wiki.ecohub.game.item.FastItemStack
import wiki.ecohub.game.item.fast
import java.util.Collections
import java.util.IdentityHashMap
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicBoolean

/** A persistent data container that keeps values in memory, with the type each was written as. */
fun fakeContainer(): PersistentDataContainer {
    val values = ConcurrentHashMap<NamespacedKey, Pair<PersistentDataType<*, *>, Any>>()

    return mockk {
        every { get(any(), any<PersistentDataType<Any, Any>>()) } answers {
            values[firstArg()]?.takeIf { entry -> entry.first == secondArg() }?.second
        }
        every { set(any(), any<PersistentDataType<Any, Any>>(), any()) } answers {
            values[firstArg()] = secondArg<PersistentDataType<*, *>>() to thirdArg()
        }
        every { remove(any()) } answers { values.remove(firstArg<NamespacedKey>()) }
        every { has(any(), any<PersistentDataType<Any, Any>>()) } answers {
            values[firstArg()]?.first == secondArg()
        }
        every { keys } answers { values.keys.toSet() }
    }
}

private val fastItems: MutableMap<ItemStack, FastItemStack> = Collections.synchronizedMap(IdentityHashMap())

private val fastStubbed = AtomicBoolean(false)

/** An item of [material] whose `fast()` container keeps values in memory. */
fun fakeItem(material: Material = Material.EMERALD): ItemStack {
    offlineKeys()

    if (fastStubbed.compareAndSet(false, true)) {
        mockkStatic("wiki.ecohub.game.item.ItemStacksKt")
        every { any<ItemStack>().fast() } answers { fastItems.getValue(firstArg()) }
    }

    val container = fakeContainer()
    val item = mockk<ItemStack>(relaxed = true) { every { type } returns material }
    fastItems[item] = mockk { every { persistentDataContainer } returns container }

    return item
}
