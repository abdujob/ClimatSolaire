package fr.climatsolaire.data.repository

import android.content.Context
import fr.climatsolaire.domain.Lieu
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Sauvegarde la liste des favoris sur le téléphone (elle survit à la fermeture de l'app).
 * On range la liste en JSON dans les SharedPreferences : simple et suffisant pour quelques lieux.
 */
class FavorisRepository(context: Context) {

    private val prefs = context.getSharedPreferences("favoris", Context.MODE_PRIVATE)

    fun lire(): List<Lieu> {
        val texte = prefs.getString(CLE, null) ?: return emptyList()
        return try {
            Json.decodeFromString<List<Lieu>>(texte)
        } catch (e: Exception) {
            emptyList() // données abîmées : on repart d'une liste vide
        }
    }

    fun ecrire(favoris: List<Lieu>) {
        prefs.edit().putString(CLE, Json.encodeToString(favoris)).apply()
    }

    private companion object {
        const val CLE = "liste_favoris"
    }
}
