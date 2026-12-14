package fr.climatsolaire.data.remote

import retrofit2.http.GET

/**
 * Jeu de données de la CRE : « Historique des tarifs réglementés de vente d'électricité
 * pour les consommateurs résidentiels », fichier Option Base (CSV).
 */
interface CreApi {
    @GET("fileadmin/Documents/Open_data/Marches_de_detail/Option_Base.csv")
    suspend fun optionBase(): String

    companion object {
        val instance: CreApi = RetrofitFactory
            .create("https://www.cre.fr/")
            .create(CreApi::class.java)
    }
}
