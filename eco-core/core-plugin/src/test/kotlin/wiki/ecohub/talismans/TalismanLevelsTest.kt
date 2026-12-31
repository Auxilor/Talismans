package wiki.ecohub.talismans

import wiki.ecohub.talismans.talismans.model.higherLevelCycle
import wiki.ecohub.talismans.talismans.model.limitedByKey
import wiki.ecohub.talismans.talismans.model.lowerLevels
import wiki.ecohub.talismans.talismans.model.topLevelOnly
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class TalismanLevelsTest {
    private val chain = mapOf("a_3" to "a_2", "a_2" to "a_1")

    private val cycle = mapOf("x" to "y", "y" to "x", "z" to "x")

    @Test
    fun `lower levels nearest first`() {
        assertEquals(listOf("a_2", "a_1"), lowerLevels("a_3", chain::get))
        assertEquals(emptyList<String>(), lowerLevels("a_1", chain::get))
    }

    @Test
    fun `lower levels stop at a cycle`() {
        assertEquals(listOf("y"), lowerLevels("x", cycle::get))
    }

    @Test
    fun `top level keeps highest`() {
        assertEquals(setOf("a_3", "b"), topLevelOnly(listOf("a_1", "a_3", "b"), chain::get))
    }

    @Test
    fun `top level drops whole cycle`() {
        assertEquals(emptySet<String>(), topLevelOnly(listOf("x", "y"), cycle::get))
    }

    @Test
    fun `cycle found from its start`() {
        assertEquals(listOf("x", "y"), higherLevelCycle("x", cycle::get))
        assertNull(higherLevelCycle("z", cycle::get))
        assertNull(higherLevelCycle("a_3", chain::get))
    }

    @Test
    fun `limit keeps first keys`() {
        val entries = sequenceOf("a" to 1, "b" to 2, "a" to 3, "c" to 4)

        assertEquals(mapOf("a" to 1, "b" to 2), limitedByKey(entries) { 2 })
        assertEquals(mapOf("a" to 3, "b" to 2, "c" to 4), limitedByKey(entries) { 3 })
    }

    @Test
    fun `limit read only when needed`() {
        var reads = 0
        limitedByKey(emptySequence<Pair<String, Int>>()) { reads++ }

        assertEquals(0, reads)
    }
}
