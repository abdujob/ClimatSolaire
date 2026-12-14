
package fr.climatsolaire.data.nasa

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.time.LocalDate

class FirmsService {

    private val client = OkHttpClient()

    private val baseHost = "firms.modaps.eosdis.nasa.gov"

    /**
     * Récupère les détections de feux autour d'une zone.
     *
     * @param mapKey Clé API NASA FIRMS.
     * @param west Longitude ouest.
     * @param south Latitude sud.
     * @param east Longitude est.
     * @param north Latitude nord.
     * @param dayRange Nombre de jours à récupérer (1 à 5).
     * @param date Date de début facultative pour les données historiques.
     * @param source Source satellite et traitement NASA.
     */
    suspend fun getFireHotspots(
        west: Double,
        south: Double,
        east: Double,
        north: Double,
        dayRange: Int = 5,
        date: LocalDate? = null,
        source: String = "VIIRS_SNPP_NRT"
    ): List<FireHotspot> {

        require(west in -180.0..180.0 &&
                east in -180.0..180.0) {
            "Longitudes invalides."
        }

        require(south in -90.0..90.0 &&
                north in -90.0..90.0 &&
                south < north) {
            "Latitudes invalides."
        }

        require(west < east) {
            "La longitude ouest doit être inférieure à la longitude est."
        }

        require(dayRange in 1..5) {
            "La période doit être comprise entre 1 et 5 jours."
        }

        val urlBuilder = HttpUrl.Builder()
            .scheme("https")
            .host(baseHost)
            .addPathSegments("api/area/csv")
            .addPathSegment("ed15d6fe7b2482271088a988c2fd85d8")
            .addPathSegment(source)
            .addPathSegment("$west,$south,$east,$north")
            .addPathSegment(dayRange.toString())

        // Si une date est fournie, on demande des données historiques.
        if (date != null) {
            urlBuilder.addPathSegment(date.toString())
        }

        val url = urlBuilder.build()

        val request = Request.Builder()
            .url(url)
            .get()
            .build()

        val csv = withContext(Dispatchers.IO) {
            client.newCall(request).execute().use { response ->

                if (!response.isSuccessful) {
                    throw IOException(
                        "Erreur NASA FIRMS : HTTP ${response.code}"
                    )
                }

                response.body?.string()
                    ?: throw IOException(
                        "Réponse vide de NASA FIRMS."
                    )
            }
        }

        return try {
            FirmsMapper.map(csv)
        } catch (exception: Exception) {
            throw IOException(
                "Impossible de lire les données NASA FIRMS.",
                exception
            )
        }
    }
}
