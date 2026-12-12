package fr.climatsolaire.data.nasa


data class AnnualWeather(
    val year: String,
    val temperature: Double,
    val averageDailySolarRadiation: Double,
    val totalSolarRadiation: Double
)
