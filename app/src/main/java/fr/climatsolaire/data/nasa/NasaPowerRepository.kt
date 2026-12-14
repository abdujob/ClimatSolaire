
package fr.climatsolaire.data.nasa

/**
 * Regroupe les données historiques NASA POWER.
 */
data class HistoricalSolarData(
    val monthlyData: List<MonthlyWeather>,
    val annualData: List<AnnualWeather>
)

/**
 * Centralise l'accès aux données NASA POWER
 * et leur traitement pour l'application.
 */
class NasaPowerRepository(
    private val service: NasaPowerService = NasaPowerService()
) {

    /**
     * Récupère les données historiques mensuelles
     * et les transforme en données mensuelles et annuelles.
     */
    suspend fun getHistoricalData(
        latitude: Double,
        longitude: Double,
        start: Int,
        end: Int
    ): HistoricalSolarData {

        require(start <= end) {
            "L'année de début doit être inférieure ou égale à l'année de fin."
        }

        val response = service.getMonthlyData(
            latitude = latitude,
            longitude = longitude,
            start = start,
            end = end
        )

        val monthlyData = response.toMonthlyWeather()
        val annualData = response.toAnnualWeather()

        return HistoricalSolarData(
            monthlyData = monthlyData,
            annualData = annualData
        )
    }

    /**
     * Récupère les données climatologiques.
     */
    suspend fun getClimatology(
        latitude: Double,
        longitude: Double
    ): Climatology {

        val response = service.getClimatologyData(
            latitude = latitude,
            longitude = longitude
        )

        return response.toClimatology()
    }

    /**
     * Estime la production photovoltaïque
     * pour une année précise.
     */
    suspend fun getSolarProduction(
        latitude: Double,
        longitude: Double,
        year: Int,
        installedPowerKwp: Double,
        performanceRatio: Double = 0.80
    ): AnnualSolarProduction {

        require(year > 0) {
            "Année invalide."
        }

        val response = service.getMonthlyData(
            latitude = latitude,
            longitude = longitude,
            start = year,
            end = year
        )

        val monthlyWeather = response.toMonthlyWeather()

        require(monthlyWeather.isNotEmpty()) {
            "Aucune donnée solaire disponible pour cette année."
        }

        return SolarCalculator.calculateAnnualProduction(
            weatherData = monthlyWeather,
            installedPowerKwp = installedPowerKwp,
            performanceRatio = performanceRatio
        )
    }
}
