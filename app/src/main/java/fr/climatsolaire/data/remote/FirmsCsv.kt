package fr.climatsolaire.data.remote

import fr.climatsolaire.domain.Detection
import java.time.LocalDate

/**
 * Lecture du CSV renvoyé par FIRMS. Exemple :
 *
 *   latitude,longitude,bright_ti4,scan,track,acq_date,acq_time,...,frp,daynight
 *   47.91,1.87,330.5,0.4,0.37,2026-07-14,1312,...,5.2,D
 *
 * On repère les colonnes par leur nom (pas par leur position), c'est plus sûr.
 */
object FirmsCsv {

    fun lire(csv: String): List<Detection> {
        val lignes = csv.lines().filter { it.isNotBlank() }
        if (lignes.isEmpty()) return emptyList()

        val entete = lignes.first().split(",").map { it.trim() }
        val iLat = entete.indexOf("latitude")
        val iLon = entete.indexOf("longitude")
        val iDate = entete.indexOf("acq_date")
        val iFrp = entete.indexOf("frp")

        // Si la clé est invalide, FIRMS renvoie un message d'erreur au lieu du CSV
        if (iLat < 0 || iLon < 0 || iDate < 0) {
            throw IllegalStateException("Réponse FIRMS inattendue : ${lignes.first().take(100)}")
        }

        return lignes.drop(1).mapNotNull { ligne ->
            val colonnes = ligne.split(",")
            try {
                Detection(
                    latitude = colonnes[iLat].toDouble(),
                    longitude = colonnes[iLon].toDouble(),
                    date = LocalDate.parse(colonnes[iDate]),
                    frp = colonnes.getOrNull(iFrp)?.toDoubleOrNull() ?: 0.0,
                )
            } catch (e: Exception) {
                null // ligne mal formée : on l'ignore
            }
        }
    }

    /** Dernière date couverte par une source, lue dans la réponse de data_availability (null si absente). */
    fun derniereDate(csv: String, source: String): LocalDate? {
        val lignes = csv.lines().filter { it.isNotBlank() }
        if (lignes.isEmpty()) return null
        val entete = lignes.first().split(",").map { it.trim() }
        val iId = entete.indexOf("data_id")
        val iMax = entete.indexOf("max_date")
        if (iId < 0 || iMax < 0) return null
        return lignes.drop(1)
            .map { it.split(",") }
            .firstOrNull { it.getOrNull(iId)?.trim() == source }
            ?.getOrNull(iMax)
            ?.let { runCatching { LocalDate.parse(it.trim()) }.getOrNull() }
    }
}
