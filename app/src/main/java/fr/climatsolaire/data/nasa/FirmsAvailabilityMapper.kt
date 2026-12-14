
package fr.climatsolaire.data.nasa

import java.time.LocalDate

object FirmsAvailabilityMapper {

    fun map(csv: String): List<FirmsAvailability> {

        val lines = csv.trim().lines()

        if (lines.size <= 1) return emptyList()

        val headers = lines.first()
            .split(",")
            .map { it.trim() }

        return lines.drop(1).mapNotNull { line ->

            val values = line.split(",")
                .map { it.trim() }

            if (values.size != headers.size) {
                return@mapNotNull null
            }

            val data = headers.zip(values).toMap()

            val source = data["data_id"]
                ?: return@mapNotNull null

            val minDate = data["min_date"]
                ?.let {
                    runCatching { LocalDate.parse(it) }.getOrNull()
                } ?: return@mapNotNull null

            val maxDate = data["max_date"]
                ?.let {
                    runCatching { LocalDate.parse(it) }.getOrNull()
                } ?: return@mapNotNull null

            if (minDate.isAfter(maxDate)) {
                return@mapNotNull null
            }

            FirmsAvailability(
                source = source,
                minDate = minDate,
                maxDate = maxDate
            )
        }
    }
}
