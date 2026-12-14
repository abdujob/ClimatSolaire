package fr.climatsolaire.data.nasa

data class FireHotspot(
    val latitude: Double,
    val longitude: Double,
    val brightness: Double,
    val acquisitionDate: String,
    val acquisitionTime: String,
    val satellite: String,
    val confidence: String,
    val frp: Double
)