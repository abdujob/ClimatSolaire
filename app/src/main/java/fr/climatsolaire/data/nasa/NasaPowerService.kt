
package fr.climatsolaire.data.nasa

import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request

class NasaPowerService {

    private val client = OkHttpClient()

    private val json = Json {
        ignoreUnknownKeys = true
    }

    private val baseHost = "power.larc.nasa.gov"

    /**
     * Récupère les données mensuelles NASA POWER.
     *
     * Les données sont récupérées pour chaque mois
     * compris entre les années start et end.
     *
     * Paramètres :
     * T2M : température moyenne à 2 mètres.
     * ALLSKY_SFC_SW_DWN : irradiation solaire.
     */
    suspend fun getMonthlyData(
        latitude: Double,
        longitude: Double,
        start: Int,
        end: Int
    ): NasaPowerResponse {

        require(start <= end) {
            "L'année de début doit être inférieure ou égale à l'année de fin."
        }

        return executeRequest(
            temporal = "monthly",
            latitude = latitude,
            longitude = longitude,
            start = start.toString(),
            end = end.toString()
        )
    }

    /**
     * Récupère les données climatologiques NASA POWER.
     *
     * Fournit une moyenne historique pour chaque mois
     * de janvier à décembre, ainsi qu'une moyenne annuelle.
     */
    suspend fun getClimatologyData(
        latitude: Double,
        longitude: Double
    ): NasaPowerResponse {

        return executeRequest(
            temporal = "climatology",
            latitude = latitude,
            longitude = longitude
        )
    }

    /**
     * Récupère les données journalières NASA POWER.
     *
     * start et end doivent être au format YYYYMMDD.
     * Exemple : 20250101 et 20250131.
     */
    suspend fun getDailyData(
        latitude: Double,
        longitude: Double,
        start: String,
        end: String
    ): NasaPowerResponse {

        require(start.length == 8 && end.length == 8) {
            "Les dates doivent être au format YYYYMMDD."
        }

        require(start <= end) {
            "La date de début doit être antérieure ou égale à la date de fin."
        }

        return executeRequest(
            temporal = "daily",
            latitude = latitude,
            longitude = longitude,
            start = start,
            end = end
        )
    }

    /**
     * Construit et exécute une requête NASA POWER.
     *
     * Cette méthode privée évite de répéter le même code
     * dans les trois méthodes publiques.
     */
    private suspend fun executeRequest(
        temporal: String,
        latitude: Double,
        longitude: Double,
        start: String? = null,
        end: String? = null
    ): NasaPowerResponse {

        require(latitude in -90.0..90.0) {
            "Latitude invalide."
        }

        require(longitude in -180.0..180.0) {
            "Longitude invalide."
        }

        val urlBuilder = HttpUrl.Builder()
            .scheme("https")
            .host(baseHost)
            .addPathSegments("api/temporal/$temporal/point")
            .addQueryParameter(
                "parameters",
                "T2M,ALLSKY_SFC_SW_DWN"
            )
            .addQueryParameter("community", "RE")
            .addQueryParameter("longitude", longitude.toString())
            .addQueryParameter("latitude", latitude.toString())
            .addQueryParameter("format", "JSON")

        if (start != null && end != null) {
            urlBuilder
                .addQueryParameter("start", start)
                .addQueryParameter("end", end)
        }

        val request = Request.Builder()
            .url(urlBuilder.build())
            .get()
            .build()

        return withContext(Dispatchers.IO) {

            client.newCall(request).execute().use { response ->

                if (!response.isSuccessful) {
                    throw IOException(
                        "Erreur NASA POWER : HTTP ${response.code}"
                    )
                }

                val responseBody = response.body?.string()
                    ?: throw IOException(
                        "Réponse vide de NASA POWER."
                    )

                try {
                    json.decodeFromString<NasaPowerResponse>(
                        responseBody
                    )
                } catch (exception: Exception) {
                    throw IOException(
                        "Impossible de lire la réponse NASA POWER.",
                        exception
                    )
                }
            }
        }
    }
}
