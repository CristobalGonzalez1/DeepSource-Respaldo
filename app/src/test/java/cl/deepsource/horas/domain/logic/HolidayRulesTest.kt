package cl.deepsource.horas.domain.logic

import org.junit.Assert.*
import org.junit.Test

class HolidayRulesTest {
    @Test fun selectedHolidayIsDisplayed() {
        val rows = listOf("2026-09-18" to "Independencia Nacional", "2026-12-25" to "Navidad")
        assertEquals("Feriado en Chile: Independencia Nacional", HolidayRules.message("2026-09-18", rows))
        assertEquals("No se encontraron feriados para esta fecha", HolidayRules.message("2026-09-20", rows))
        assertNull(HolidayRules.matchingTitle("2026-09-18", emptyList()))
    }
}
