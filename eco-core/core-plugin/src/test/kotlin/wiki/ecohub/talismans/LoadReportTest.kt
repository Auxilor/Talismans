package wiki.ecohub.talismans

import wiki.ecohub.talismans.core.error.LoadReport
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test

class LoadReportTest {
    @Test
    fun `report counts and resets`() {
        val report = LoadReport()
        report.recordLoaded("talismans", 48)
        report.recordViolation()

        assertEquals("Loaded 48 talismans (1 violation - see above)", report.summary())
        report.reset()
        assertEquals("Loaded nothing", report.summary())
    }
}
