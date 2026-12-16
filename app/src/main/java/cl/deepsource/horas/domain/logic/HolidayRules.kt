package cl.deepsource.horas.domain.logic

/** Interpreta el resultado obtenido de Roison. No modifica ni bloquea registros de horas. */
object HolidayRules {
    fun matchingTitle(selectedDate: String, holidays: List<Pair<String?, String?>>): String? =
        holidays.firstOrNull { it.first == selectedDate }?.second?.takeIf { it.isNotBlank() }

    fun message(selectedDate: String, holidays: List<Pair<String?, String?>>): String =
        matchingTitle(selectedDate, holidays)?.let { "Feriado en Chile: $it" }
            ?: "No se encontraron feriados para esta fecha"
}
