package fr.climatsolaire.data.remote

import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Query

// Forme du JSON renvoyé par NASA :
// { "properties": { "parameter": { "T2M": { "198101": 3.2, ..., "198113": 11.4 } } } }
@Serializable
data class PowerResponse(val properties: PowerProperties)

@Serializable
data class PowerProperties(val parameter: Map<String, Map<String, Double>>)

interface NasaPowerApi {
    @GET("api/temporal/monthly/point")
    suspend fun getMensuel(
        @Query("parameters") parametres: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("start") anneeDebut: Int,
        @Query("end") anneeFin: Int,
        @Query("community") community: String = "RE",
        @Query("format") format: String = "JSON",
    ): PowerResponse

    companion object {
        val instance: NasaPowerApi = RetrofitFactory
            .create("https://power.larc.nasa.gov/")
            .create(NasaPowerApi::class.java)
    }
}
