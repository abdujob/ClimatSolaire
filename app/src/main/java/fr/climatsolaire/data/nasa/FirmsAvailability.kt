
package fr.climatsolaire.data.nasa

import java.time.LocalDate

data class FirmsAvailability(
    val source: String,
    val minDate: LocalDate,
    val maxDate: LocalDate
) {
    /**
     * Vérifie si une période complète est disponible.
     */
    fun covers(
        startDate: LocalDate,
        endDate: LocalDate
    ): Boolean {
        return !startDate.isBefore(minDate) &&
                !endDate.isAfter(maxDate)
    }
}
