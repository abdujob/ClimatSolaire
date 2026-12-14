
package fr.climatsolaire.data.nasa

import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min

/**
 * Représente un rectangle géographique.
 */
data class FireArea(
    val west: Double,
    val south: Double,
    val east: Double,
    val north: Double
)

/**
 * Calcule une zone rectangulaire autour d'un point.
 */
object FireAreaCalculator {

    private const val KM_PER_DEGREE = 111.32

    fun calculate(
        latitude: Double,
        longitude: Double,
        radiusKm: Double
    ): FireArea {

        require(latitude in -90.0..90.0) {
            "Latitude invalide."
        }

        require(longitude in -180.0..180.0) {
            "Longitude invalide."
        }

        require(radiusKm > 0.0) {
            "Le rayon doit être supérieur à zéro."
        }

        // Conversion de la latitude en radians
        val latitudeRadians = Math.toRadians(latitude)

        // Calcul de la variation de latitude
        val latitudeDelta = radiusKm / KM_PER_DEGREE

        // Calcul de la distance d'un degré de longitude
        val longitudeKmPerDegree =
            KM_PER_DEGREE * cos(latitudeRadians)

        require(longitudeKmPerDegree > 0.0) {
            "Impossible de calculer la longitude aux pôles."
        }

        // Calcul de la variation de longitude
        val longitudeDelta =
            radiusKm / longitudeKmPerDegree

        // Calcul des quatre limites du rectangle
        val south = max(-90.0, latitude - latitudeDelta)
        val north = min(90.0, latitude + latitudeDelta)

        val west = longitude - longitudeDelta
        val east = longitude + longitudeDelta

        require(west >= -180.0 && east <= 180.0) {
            "La zone dépasse les limites de longitude."
        }

        return FireArea(
            west = west,
            south = south,
            east = east,
            north = north
        )
    }
}
