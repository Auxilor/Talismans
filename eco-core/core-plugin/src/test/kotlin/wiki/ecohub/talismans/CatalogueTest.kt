package wiki.ecohub.talismans

import wiki.ecohub.talismans.api.talisman.TalismansManager
import wiki.ecohub.talismans.talismans.service.TalismanCatalogueService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertSame
import org.junit.jupiter.api.Test

class CatalogueTest {
    private val first = talisman("archery_1")
    private val second = talisman("archery_2", higherLevelOf = "archery_1")
    private val catalogue: TalismansManager = TalismanCatalogueService(talismanServiceOf(first, second))

    @Test
    fun `talismans by id`() {
        assertEquals(listOf(first, second), catalogue.getTalismans())
        assertSame(second, catalogue.getTalisman("archery_2"))
        assertNull(catalogue.getTalisman("gone"))
    }

    @Test
    fun `lower level resolves`() {
        assertSame(first, catalogue.getLowerLevel(second))
        assertNull(catalogue.getLowerLevel(first))
    }

    @Test
    fun `talisman reads its config`() {
        assertEquals("&aARCHERY_2", second.name)
        assertEquals(listOf("&7Deal more damage"), second.description)
        assertEquals("archery_1", second.higherLevelOf)
        assertEquals("talismans:archery_2", second.holder.id.toString())
    }
}
