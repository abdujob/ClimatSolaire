package fr.climatsolaire.data.remote

import retrofit2.http.GET
import retrofit2.http.Path

/**
 * API "area" de NASA FIRMS. Elle renvoie du CSV (texte brut).
 * URL : /api/area/csv/[MAP_KEY]/[SOURCE]/[ouest,sud,est,nord]/[NB_JOURS]/[DATE]
 * -> détections du jour DATE au jour DATE + NB_JOURS - 1
 */
interface FirmsApi {
    @GET("api/area/csv/{cle}/{source}/{zone}/{nbJours}/{date}")
    suspend fun zone(
        @Path("cle") cle: String,
        @Path("source") source: String,
        @Path("zone") zone: String,
        @Path("nbJours") nbJours: Int,
        @Path("date") date: String, // format AAAA-MM-JJ
    ): String

    /**
     * Dates couvertes par chaque source. Réponse CSV, par exemple :
     *   data_id,min_date,max_date
     *   VIIRS_SNPP_SP,2012-01-20,2026-08-31
     */
    @GET("api/data_availability/csv/{cle}/{source}")
    suspend fun disponibilite(
        @Path("cle") cle: String,
        @Path("source") source: String,
    ): String

    companion object {
        val instance: FirmsApi = RetrofitFactory
            .create("https://firms.modaps.eosdis.nasa.gov/")
            .create(FirmsApi::class.java)
    }
}
