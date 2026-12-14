package fr.climatsolaire.ui

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.Build
import android.os.Looper
import androidx.core.content.ContextCompat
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
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume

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

    // Message à afficher si la position de l'appareil n'a pas pu être utilisée
    private val _messagePosition = MutableStateFlow<String?>(null)
    val messagePosition: StateFlow<String?> = _messagePosition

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

    /**
     * Choisit la position de l'appareil (LocationManager, sans Google Play Services).
     * À appeler seulement après que l'utilisateur a accepté la permission de localisation.
     *  1. on prend la dernière position connue si Android en a une ;
     *  2. sinon on demande une position fraîche (15 s maximum).
     */
    @SuppressLint("MissingPermission") // la permission est demandée par l'écran juste avant
    fun utiliserMaPosition(onTrouve: () -> Unit) {
        viewModelScope.launch {
            val gestionnaire = getApplication<Application>()
                .getSystemService(Context.LOCATION_SERVICE) as LocationManager

            if (!gestionnaire.isProviderEnabled(LocationManager.NETWORK_PROVIDER) &&
                !gestionnaire.isProviderEnabled(LocationManager.GPS_PROVIDER)
            ) {
                _messagePosition.value = "La localisation est désactivée : activez-la dans les paramètres de l'appareil."
                return@launch
            }

            _messagePosition.value = "Recherche de votre position…"

            // 1. Dernière position connue (la plus récente parmi les fournisseurs : réseau, GPS…)
            val derniere = gestionnaire.getProviders(true)
                .mapNotNull { fournisseur -> runCatching { gestionnaire.getLastKnownLocation(fournisseur) }.getOrNull() }
                .maxByOrNull { it.time }

            // 2. Sinon, une position fraîche
            val position = derniere ?: positionFraiche(gestionnaire)

            if (position == null) {
                _messagePosition.value = "Position introuvable : réessayez près d'une fenêtre ou avec le Wi-Fi activé."
                return@launch
            }
            _messagePosition.value = null
            choisir(Lieu("Ma position", position.latitude, position.longitude))
            onTrouve()
        }
    }

    /** Demande une nouvelle position à Android et attend la réponse (null si rien au bout de 15 s). */
    @SuppressLint("MissingPermission")
    private suspend fun positionFraiche(gestionnaire: LocationManager): Location? {
        val fournisseur =
            if (gestionnaire.isProviderEnabled(LocationManager.NETWORK_PROVIDER)) LocationManager.NETWORK_PROVIDER
            else LocationManager.GPS_PROVIDER

        return withTimeoutOrNull(15_000) {
            suspendCancellableCoroutine<Location?> { suite ->
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                    // Android 11 et plus
                    gestionnaire.getCurrentLocation(
                        fournisseur, null, ContextCompat.getMainExecutor(getApplication<Application>()),
                    ) { position -> if (suite.isActive) suite.resume(position) }
                } else {
                    // Android 8 à 10
                    @Suppress("DEPRECATION")
                    gestionnaire.requestSingleUpdate(
                        fournisseur,
                        { position -> if (suite.isActive) suite.resume(position) },
                        Looper.getMainLooper(),
                    )
                }
            }
        }
    }

    fun permissionRefusee() {
        _messagePosition.value = "Localisation refusée : choisissez un lieu par la recherche ou sur la carte."
    }
}
