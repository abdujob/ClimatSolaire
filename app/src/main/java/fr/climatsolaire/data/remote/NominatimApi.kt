package fr.climatsolaire.data.remote

import fr.climatsolaire.domain.Lieu
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

/**
 * Un résultat de Nominatim (géocodage OpenStreetMap). Exemple de réponse :
 *   [{"display_name": "Orléans, Loiret, Centre-Val de Loire, France", "lat": "47.9027", "lon": "1.9086", ...}]
 * Attention : lat et lon arrivent sous forme de texte.
 */
@Serializable
data class ResultatNominatim(
    @SerialName("display_name") val nomComplet: String,
    val lat: String,
    val lon: String,
)

/** Transforme un résultat Nominatim en Lieu de l'application (nom court = avant la 1re virgule). */
fun ResultatNominatim.versLieu(): Lieu = Lieu(
    nom = nomComplet.substringBefore(",").trim(),
    latitude = lat.toDouble(),
    longitude = lon.toDouble(),
)

interface NominatimApi {
    // Exemple : https://nominatim.openstreetmap.org/search?q=Orléans&format=jsonv2&limit=5
    @GET("search")
    suspend fun rechercher(
        @Query("q") texte: String,
        @Query("format") format: String = "jsonv2",
        @Query("limit") limite: Int = 5,
    ): List<ResultatNominatim>

    companion object {
        val instance: NominatimApi = RetrofitFactory
            .create("https://nominatim.openstreetmap.org/")
            .create(NominatimApi::class.java)
    }
}
