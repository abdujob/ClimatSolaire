package fr.climatsolaire.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import fr.climatsolaire.data.remote.NominatimApi
import fr.climatsolaire.data.remote.versLieu
import fr.climatsolaire.data.repository.FavorisRepository
import fr.climatsolaire.domain.Lieu
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface EtatRecherche {
    data object Attente : EtatRecherche
    data object Chargement : EtatRecherche
    data class Resultats(val lieux: List<Lieu>) : EtatRecherche
    data class Erreur(val message: String) : EtatRecherche
}

/**
 * ViewModel partagé par toute l'application (créé au niveau de l'activité) :
 * il garde le lieu choisi, pour que les 4 écrans utilisent le même sans le ressaisir,
 * ainsi que la liste des favoris et la recherche de lieu.
 */
class LieuViewModel(application: Application) : AndroidViewModel(application) {

    private val favorisRepository = FavorisRepository(application)

    private val _lieu = MutableStateFlow<Lieu?>(null) // null = aucun lieu choisi
    val lieu: StateFlow<Lieu?> = _lieu

    private val _favoris = MutableStateFlow(favorisRepository.lire())
    val favoris: StateFlow<List<Lieu>> = _favoris

    private val _recherche = MutableStateFlow<EtatRecherche>(EtatRecherche.Attente)
    val recherche: StateFlow<EtatRecherche> = _recherche

    private var heureDerniereRecherche = 0L

    fun choisir(lieu: Lieu) {
        _lieu.value = lieu
    }

    /** Recherche lancée seulement par le bouton (pas à chaque lettre), 1 requête par seconde max. */
    fun rechercher(texte: String) {
        if (texte.isBlank()) return
        viewModelScope.launch {
            _recherche.value = EtatRecherche.Chargement
            val attente = 1000 - (System.currentTimeMillis() - heureDerniereRecherche)
            if (attente > 0) delay(attente)
            heureDerniereRecherche = System.currentTimeMillis()

            _recherche.value = try {
                val lieux = NominatimApi.instance.rechercher(texte.trim()).map { it.versLieu() }
                EtatRecherche.Resultats(lieux)
            } catch (e: Exception) {
                EtatRecherche.Erreur(e.message ?: "Erreur réseau")
            }
        }
    }

    fun ajouterFavori(lieu: Lieu) {
        if (lieu in _favoris.value) return
        _favoris.value = _favoris.value + lieu
        favorisRepository.ecrire(_favoris.value)
    }

    fun supprimerFavori(lieu: Lieu) {
        _favoris.value = _favoris.value - lieu
        favorisRepository.ecrire(_favoris.value)
    }

    fun basculerFavori(lieu: Lieu) {
        if (lieu in _favoris.value) supprimerFavori(lieu) else ajouterFavori(lieu)
    }
}
