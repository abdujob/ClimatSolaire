
package fr.climatsolaire.data.nasa

data class FirmsStatistics(
    val totalDetections: Int,
    val busiestDay: String?,
    val busiestDayDetections: Int,
    val strongestDetection: FireHotspot?
)

object FirmsStatisticsCalculator {

    fun calculate(
        hotspots: List<FireHotspot>
    ): FirmsStatistics {

        if (hotspots.isEmpty()) {
            return FirmsStatistics(
                totalDetections = 0,
                busiestDay = null,
                busiestDayDetections = 0,
                strongestDetection = null
            )
        }

        val busiestDayEntry = hotspots
            .groupingBy { it.acquisitionDate }
            .eachCount()
            .maxByOrNull { it.value }

        val strongestDetection = hotspots
            .maxByOrNull { it.frp }

        return FirmsStatistics(
            totalDetections = hotspots.size,
            busiestDay = busiestDayEntry?.key,
            busiestDayDetections = busiestDayEntry?.value ?: 0,
            strongestDetection = strongestDetection
        )
    }
}
