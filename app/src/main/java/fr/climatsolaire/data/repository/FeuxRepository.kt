package fr.climatsolaire.data.repository

import fr.climatsolaire.BuildConfig
import fr.climatsolaire.data.remote.FirmsApi
import fr.climatsolaire.data.remote.FirmsCsv
import fr.climatsolaire.domain.CalculFeux
import fr.climatsolaire.domain.Detection
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.domain.Periode
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import java.time.LocalDate

/** Récupère les détections de feux FIRMS autour d'un lieu, sur une période. */
object FeuxRepository {

    // Capteur VIIRS (satellite Suomi NPP, pixels de 375 m)
    private const val SOURCE_ARCHIVE = "VIIRS_SNPP_SP"    // données définitives (archive)
    private const val SOURCE_RECENTE = "VIIRS_SNPP_NRT"   // quasi temps réel (derniers mois)

    const val JOURS_MAX = 120 // on limite la période pour respecter les quotas

    suspend fun detections(lieu: Lieu, rayonKm: Double, periodes: List<Periode>): List<Detection> {
        val cle = BuildConfig.FIRMS_MAP_KEY
        require(cle.isNotBlank()) { "Clé FIRMS manquante : ajoutez FIRMS_MAP_KEY dans local.properties" }

        val zone = CalculFeux.rectangleAutour(lieu.latitude, lieu.longitude, rayonKm).pourFirms()

        // Jusqu'à quelle date l'archive (SP) est-elle disponible ? (API data_availability)
        val finArchive = try {
            FirmsCsv.derniereDate(FirmsApi.instance.disponibilite(cle, SOURCE_ARCHIVE), SOURCE_ARCHIVE)
        } catch (e: Exception) {
            null
        }

        // On lance toutes les requêtes en parallèle (async), puis on attend toutes les réponses (awaitAll)
        return coroutineScope {
            periodes
                .map { periode -> async { detectionsPeriode(cle, zone, periode, finArchive) } }
                .awaitAll()
                .flatten()
        }
    }

    /**
     * Pour un morceau de période :
     *  - si data_availability dit que l'archive (SP) couvre tout le morceau -> archive ;
     *  - si le morceau dépasse la fin de l'archive -> quasi temps réel (NRT) ;
     *  - si on ne sait pas (data_availability indisponible) : archive d'abord, NRT si elle est vide.
     */
    private suspend fun detectionsPeriode(
        cle: String,
        zone: String,
        p: Periode,
        finArchive: LocalDate?,
    ): List<Detection> {
        if (finArchive != null) {
            val finMorceau = p.debut.plusDays(p.nbJours - 1L)
            val source = if (!finMorceau.isAfter(finArchive)) SOURCE_ARCHIVE else SOURCE_RECENTE
            return FirmsCsv.lire(FirmsApi.instance.zone(cle, source, zone, p.nbJours, p.debut.toString()))
        }

        val archive = try {
            FirmsCsv.lire(FirmsApi.instance.zone(cle, SOURCE_ARCHIVE, zone, p.nbJours, p.debut.toString()))
        } catch (e: Exception) {
            emptyList()
        }
        if (archive.isNotEmpty()) return archive

        return FirmsCsv.lire(FirmsApi.instance.zone(cle, SOURCE_RECENTE, zone, p.nbJours, p.debut.toString()))
    }
}
