
package fr.climatsolaire.data.nasa

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException

class FirmsAvailabilityService {

    private val client = OkHttpClient()

    /**
     * Récupère les périodes disponibles pour les sources NASA FIRMS.
     *
     * @param mapKey Clé API NASA FIRMS.
     * @param sensor ALL ou identifiant d'une source.
     */
    suspend fun getAvailability(
        mapKey: String,
        sensor: String = "ALL"
    ): List<FirmsAvailability> {

        require(mapKey.isNotBlank()) {
            "La clé NASA FIRMS est obligatoire."
        }

        val url = HttpUrl.Builder()
            .scheme("https")
            .host("firms.modaps.eosdis.nasa.gov")
            .addPathSegments("api/data_availability/csv")
            .addPathSegment(mapKey)
            .addPathSegment(sensor)
            .build()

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
            FirmsAvailabilityMapper.map(csv)
        } catch (exception: Exception) {
            throw IOException(
                "Impossible de lire les disponibilités NASA FIRMS.",
                exception
            )
        }
    }
}
