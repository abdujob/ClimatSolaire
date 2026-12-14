package fr.climatsolaire.data.nasa
import kotlin.math.round

/**
 * Résultat de production photovoltaïque pour un mois.
 */
data class MonthlySolarProduction(
    val period: String,
    val solarIrradiation: Double,
    val productionKwh: Double
)

/**
 * Résultat de production photovoltaïque sur une année.
 */
data class AnnualSolarProduction(
    val months: List<MonthlySolarProduction>,
    val totalSolarIrradiation: Double,
    val totalProductionKwh: Double
)

/**
 * Calculs de production photovoltaïque.
 *
 * Cette classe ne réalise aucun appel réseau et ne dépend
 * d'aucun composant Android.
 */
object SolarCalculator {

    /**
     * Calcule la production photovoltaïque mensuelle.
     *
     * @param weatherData Données mensuelles NASA POWER.
     * @param installedPowerKwp Puissance de l'installation en kWc.
     * @param performanceRatio Rendement global de l'installation.
     */
    fun calculateMonthlyProduction(
        weatherData: List<MonthlyWeather>,
        installedPowerKwp: Double,
        performanceRatio: Double = 0.80
    ): List<MonthlySolarProduction> {

        require(installedPowerKwp > 0 && installedPowerKwp.isFinite()) {
            "La puissance installée doit être positive."
        }

        require(performanceRatio > 0 && performanceRatio <= 1) {
            "Le ratio de performance doit être compris entre 0 et 1."
        }

        return weatherData.map { weather ->

            require(weather.solarRadiation >= 0 &&
                    weather.solarRadiation.isFinite()) {
                "Irradiation solaire invalide pour ${weather.period}."
            }

            val year = weather.period.substring(0, 4).toInt()
            val month = weather.period.substring(4, 6).toInt()

            require(month in 1..12) {
                "Mois invalide : ${weather.period}"
            }

            val days = getDaysInMonth(year, month)

            // Irradiation mensuelle en kWh/m².
            // NASA POWER fournit une moyenne journalière en kWh/m²/jour.
            val monthlyIrradiation =
                weather.solarRadiation * days

            // Estimation de la production électrique en kWh.
            val production =
                monthlyIrradiation *
                        installedPowerKwp *
                        performanceRatio

            MonthlySolarProduction(
                period = weather.period,
                solarIrradiation = roundToTwoDecimals(monthlyIrradiation),
                productionKwh = roundToTwoDecimals(production)
            )
        }
    }

    /**
     * Calcule la production totale sur l'année.
     */
    fun calculateAnnualProduction(
        weatherData: List<MonthlyWeather>,
        installedPowerKwp: Double,
        performanceRatio: Double = 0.80
    ): AnnualSolarProduction {

        require(weatherData.isNotEmpty()) {
            "Aucune donnée météorologique disponible."
        }

        val monthlyResults = calculateMonthlyProduction(
            weatherData = weatherData,
            installedPowerKwp = installedPowerKwp,
            performanceRatio = performanceRatio
        )

        val totalIrradiation = monthlyResults.sumOf {
            it.solarIrradiation
        }

        val totalProduction = monthlyResults.sumOf {
            it.productionKwh
        }

        return AnnualSolarProduction(
            months = monthlyResults,
            totalSolarIrradiation = roundToTwoDecimals(totalIrradiation),
            totalProductionKwh = roundToTwoDecimals(totalProduction)
        )
    }

    /**
     * Retourne le nombre de jours d'un mois.
     * Compatible avec Android API 24.
     */
    private fun getDaysInMonth(year: Int, month: Int): Int {

        return when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30

            2 -> if (isLeapYear(year)) 29 else 28

            else -> throw IllegalArgumentException("Mois invalide.")
        }
    }

    /**
     * Vérifie si une année est bissextile.
     */
    private fun isLeapYear(year: Int): Boolean {
        return year % 4 == 0 &&
                (year % 100 != 0 || year % 400 == 0)
    }

    /**
     * Arrondit une valeur à deux décimales.
     */
    private fun roundToTwoDecimals(value: Double): Double {
        return round(value * 100) / 100
    }
}
