
package fr.climatsolaire.data.nasa

private const val TEMPERATURE = "T2M"
private const val SOLAR_RADIATION = "ALLSKY_SFC_SW_DWN"

private val MONTH_ORDER = listOf(
    "JAN", "FEB", "MAR", "APR", "MAY", "JUN",
    "JUL", "AUG", "SEP", "OCT", "NOV", "DEC"
)

// Récupération d'un paramètre en excluant les valeurs manquantes.
private fun NasaPowerResponse.getParameterValues(
    parameter: String
): Map<String, Double> {
    return properties.parameter[parameter]
        .orEmpty()
        .filterValues {
            it != header.fillValue && it.isFinite()
        }
}

// Vérifie le format d'une période mensuelle YYYYMM.
private fun isValidMonthlyPeriod(period: String): Boolean {
    if (!period.matches(Regex("\\d{6}"))) {
        return false
    }

    val year = period.substring(0, 4).toIntOrNull() ?: return false
    val month = period.substring(4, 6).toIntOrNull() ?: return false

    return year > 0 && month in 1..12
}

// Nombre de jours dans un mois.
private fun getDaysInMonth(year: Int, month: Int): Int {
    return when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30

        2 -> if (
            year % 400 == 0 ||
            (year % 4 == 0 && year % 100 != 0)
        ) {
            29
        } else {
            28
        }

        else -> throw IllegalArgumentException("Mois invalide : $month")
    }
}

// 1. DAILY : données quotidiennes.
fun NasaPowerResponse.toDailyWeather(): List<DailyWeather> {

    val temperatures = getParameterValues(TEMPERATURE)
    val radiations = getParameterValues(SOLAR_RADIATION)

    return temperatures.keys
        .filter {
            it in radiations && it.matches(Regex("\\d{8}"))
        }
        .sorted()
        .map { date ->
            DailyWeather(
                date = date,
                temperature = temperatures.getValue(date),
                solarRadiation = radiations.getValue(date)
            )
        }
}

// 2. MONTHLY : données mensuelles.
fun NasaPowerResponse.toMonthlyWeather(): List<MonthlyWeather> {

    val temperatures = getParameterValues(TEMPERATURE)
    val radiations = getParameterValues(SOLAR_RADIATION)

    return temperatures.keys
        .filter { period ->
            period in radiations && isValidMonthlyPeriod(period)
        }
        .sorted()
        .map { period ->
            MonthlyWeather(
                period = period,
                temperature = temperatures.getValue(period),
                solarRadiation = radiations.getValue(period)
            )
        }
}

// 3. ANNUAL : données annuelles.
// Calcul des moyennes annuelles à partir des données mensuelles.
// Les valeurs sont pondérées selon le nombre de jours de chaque mois.
fun NasaPowerResponse.toAnnualWeather(): List<AnnualWeather> {

    val temperatures = getParameterValues(TEMPERATURE)
    val radiations = getParameterValues(SOLAR_RADIATION)

    val monthlyKeys = temperatures.keys
        .filter { period ->
            period in radiations && isValidMonthlyPeriod(period)
        }

    val years = monthlyKeys
        .map { it.substring(0, 4) }
        .distinct()
        .sorted()

    return years.mapNotNull { year ->

        val months = monthlyKeys
            .filter { it.startsWith(year) }
            .sorted()

        if (months.isEmpty()) {
            return@mapNotNull null
        }

        var totalDays = 0
        var temperatureSum = 0.0
        var radiationSum = 0.0

        months.forEach { period ->

            val currentYear = period.substring(0, 4).toInt()
            val currentMonth = period.substring(4, 6).toInt()

            val days = getDaysInMonth(currentYear, currentMonth)

            totalDays += days

            // Température pondérée par le nombre de jours.
            temperatureSum += temperatures.getValue(period) * days

            // Irradiation journalière moyenne pondérée.
            val dailyRadiation = radiations.getValue(period)

            radiationSum += dailyRadiation * days
        }

        if (totalDays == 0) {
            return@mapNotNull null
        }

        AnnualWeather(
            year = year,
            temperature = temperatureSum / totalDays,
            averageDailySolarRadiation = radiationSum / totalDays,
            totalSolarRadiation = radiationSum
        )
    }
}

// 4. CLIMATOLOGY : 12 mois + moyenne annuelle.
fun NasaPowerResponse.toClimatology(): Climatology {

    val temperatures = getParameterValues(TEMPERATURE)
    val radiations = getParameterValues(SOLAR_RADIATION)

    // Récupération des 12 mois dans l'ordre chronologique.
    val months = MONTH_ORDER
        .filter {
            it in temperatures && it in radiations
        }
        .map { month ->
            MonthlyClimate(
                month = month,
                temperature = temperatures.getValue(month),
                solarRadiation = radiations.getValue(month)
            )
        }

    // Récupération de la moyenne annuelle ANN.
    val annual = if (
        "ANN" in temperatures && "ANN" in radiations
    ) {
        AnnualClimate(
            temperature = temperatures.getValue("ANN"),
            solarRadiation = radiations.getValue("ANN")
        )
    } else {
        null
    }

    return Climatology(
        months = months,
        annual = annual
    )
}
