package fr.climatsolaire.data.repository

import fr.climatsolaire.data.remote.NasaPowerApi
import fr.climatsolaire.domain.Lieu
import java.util.Locale

/**
 * Données mensuelles NASA POWER pour la Q1 (températures), avec un petit cache en mémoire :
 * si on redemande exactement la même chose, on ne refait pas l'appel réseau.
 * (La Q2 utilise data/nasa/NasaPowerRepository, écrit par le binôme.)
 */
object TemperatureRepository {

    // clé = "paramètre|latitude|longitude|début|fin"  ->  valeurs mensuelles
    private val cache = mutableMapOf<String, Map<String, Double>>()

    /** Renvoie les valeurs mensuelles d'un paramètre + true si elles viennent du cache. */
    suspend fun mensuel(
        parametre: String,
        lieu: Lieu,
        anneeDebut: Int,
        anneeFin: Int,
    ): Pair<Map<String, Double>, Boolean> {
        val cle = "%s|%.3f|%.3f|%d|%d".format(
            Locale.US, parametre, lieu.latitude, lieu.longitude, anneeDebut, anneeFin
        )
        cache[cle]?.let { return it to true }

        val reponse = NasaPowerApi.instance.getMensuel(
            parametres = parametre,
            latitude = lieu.latitude,
            longitude = lieu.longitude,
            anneeDebut = anneeDebut,
            anneeFin = anneeFin,
        )
        val valeurs = reponse.properties.parameter[parametre]
            ?: error("NASA POWER n'a pas renvoyé le paramètre $parametre")
        cache[cle] = valeurs
        return valeurs to false
    }
}
