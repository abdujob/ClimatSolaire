package fr.climatsolaire.domain

import java.time.LocalDate
import java.time.temporal.ChronoUnit
import java.util.Locale
import kotlin.math.cos

/**
 * Une détection FIRMS = un pixel "chaud" vu par un satellite.
 * Ce n'est pas un incendie : un même feu peut donner des dizaines de détections.
 */
data class Detection(
    val latitude: Double,
    val longitude: Double,
    val date: LocalDate,
    val frp: Double, // puissance radiative du feu, en mégawatts (intensité)
)

/** Rectangle géographique, dans l'ordre attendu par FIRMS : ouest, sud, est, nord. */
data class Rectangle(val ouest: Double, val sud: Double, val est: Double, val nord: Double) {
    fun pourFirms(): String = "%.4f,%.4f,%.4f,%.4f".format(Locale.US, ouest, sud, est, nord)
}

/** Un morceau de période : une date de début + un nombre de jours. */
data class Periode(val debut: LocalDate, val nbJours: Int)

data class StatistiquesFeux(
    val nombre: Int,
    val jourLePlusActif: LocalDate?,
    val detectionsCeJour: Int,
    val frpMax: Double?,
)

object CalculFeux {

    /** Un degré de latitude mesure environ 111,32 km partout sur Terre. */
    const val KM_PAR_DEGRE = 111.32

    /** FIRMS accepte au plus quelques jours par requête : on découpe par 5 jours. */
    const val JOURS_MAX_PAR_REQUETE = 5

    /**
     * Rectangle de [rayonKm] autour d'un point.
     * Un degré de longitude rétrécit quand on s'éloigne de l'équateur : il vaut 111,32 × cos(latitude) km.
     * Exemple : à Orléans (47,9°), 1° de longitude ≈ 74,6 km, contre 111,32 km à l'équateur.
     */
    fun rectangleAutour(latitude: Double, longitude: Double, rayonKm: Double): Rectangle {
        val deltaLat = rayonKm / KM_PAR_DEGRE
        val deltaLon = rayonKm / (KM_PAR_DEGRE * cos(Math.toRadians(latitude)))
        return Rectangle(
            ouest = (longitude - deltaLon).coerceAtLeast(-180.0),
            sud = (latitude - deltaLat).coerceAtLeast(-90.0),
            est = (longitude + deltaLon).coerceAtMost(180.0),
            nord = (latitude + deltaLat).coerceAtMost(90.0),
        )
    }

    /**
     * Découpe une période en morceaux d'au plus [maxJours] jours.
     * Exemple : du 1er au 12 juillet -> [1 juil., 5 j], [6 juil., 5 j], [11 juil., 2 j]
     */
    fun decouperPeriode(
        debut: LocalDate,
        fin: LocalDate,
        maxJours: Int = JOURS_MAX_PAR_REQUETE,
    ): List<Periode> {
        require(!fin.isBefore(debut)) { "La date de fin doit être après la date de début" }
        val morceaux = mutableListOf<Periode>()
        var jour = debut
        while (!jour.isAfter(fin)) {
            val joursRestants = ChronoUnit.DAYS.between(jour, fin).toInt() + 1
            val n = minOf(maxJours, joursRestants)
            morceaux.add(Periode(jour, n))
            jour = jour.plusDays(n.toLong())
        }
        return morceaux
    }

    /** Nombre de détections, jour avec le plus de détections, intensité maximale. */
    fun statistiques(detections: List<Detection>): StatistiquesFeux {
        val nombreParJour = detections.groupingBy { it.date }.eachCount()
        val jourMax = nombreParJour.maxByOrNull { it.value }
        return StatistiquesFeux(
            nombre = detections.size,
            jourLePlusActif = jourMax?.key,
            detectionsCeJour = jourMax?.value ?: 0,
            frpMax = detections.maxOfOrNull { it.frp },
        )
    }
}
