
package fr.climatsolaire.data.nasa

import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class FirmsPeriodService(
    private val firmsService: FirmsService = FirmsService()
) {

    /**
     * Récupère les détections de feux sur une période complète.
     *
     * NASA FIRMS limite chaque requête à 5 jours.
     * La période est donc découpée en blocs de 5 jours maximum.
     */
    suspend fun getFireHotspotsForPeriod(

        west: Double,
        south: Double,
        east: Double,
        north: Double,
        startDate: LocalDate,
        endDate: LocalDate,
        source: String = "VIIRS_SNPP_SP"
    ): List<FireHotspot> = coroutineScope {

        require(!startDate.isAfter(endDate)) {
            "La date de début doit précéder la date de fin."
        }

        // Limite à 3 requêtes simultanées.
        val semaphore = Semaphore(3)

        // Construction des intervalles de 5 jours maximum.
        val periods = mutableListOf<Pair<LocalDate, Int>>()

        var currentDate = startDate

        while (!currentDate.isAfter(endDate)) {

            val remainingDays =
                ChronoUnit.DAYS.between(currentDate, endDate) + 1

            val dayRange = minOf(5L, remainingDays).toInt()

            periods.add(currentDate to dayRange)

            currentDate = currentDate.plusDays(dayRange.toLong())
        }

        // Exécution des requêtes en parallèle.
        val results = periods.map { (date, dayRange) ->

            async {
                semaphore.withPermit {
                    firmsService.getFireHotspots(
                        west = west,
                        south = south,
                        east = east,
                        north = north,
                        dayRange = dayRange,
                        date = date,
                        source = source
                    )
                }
            }
        }.awaitAll()

        // Regroupement et classement chronologique.
        results.flatten()
            .sortedWith(
                compareBy<FireHotspot> { it.acquisitionDate }
                    .thenBy { it.acquisitionTime }
            )
    }
}
