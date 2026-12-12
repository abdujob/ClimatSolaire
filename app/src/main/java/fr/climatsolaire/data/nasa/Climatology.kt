package fr.climatsolaire.data.nasa


data class MonthlyClimate(
    val month: String,
    val temperature: Double,
    val solarRadiation: Double
)

data class AnnualClimate(
    val temperature: Double,
    val solarRadiation: Double
)

data class Climatology(
    val months: List<MonthlyClimate>,
    val annual: AnnualClimate?
)
