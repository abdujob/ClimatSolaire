package fr.climatsolaire.data.nasa


data class DailyWeather(
    val date: String,
    val temperature: Double,
    val solarRadiation: Double
)
