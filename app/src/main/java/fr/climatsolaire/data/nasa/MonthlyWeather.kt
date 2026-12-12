package fr.climatsolaire.data.nasa


data class MonthlyWeather(
    val period: String,
    val temperature: Double,
    val solarRadiation: Double
)
