package fr.climatsolaire.ui.q4

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.climatsolaire.data.repository.FeuxRepository
import fr.climatsolaire.domain.CalculFeux
import fr.climatsolaire.domain.Detection
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.domain.StatistiquesFeux
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.temporal.ChronoUnit

// Les 4 états possibles de l'écran
sealed interface EtatQ4 {
    data object Attente : EtatQ4 // rien demandé pour l'instant
    data object Chargement : EtatQ4
    data class Succes(val detections: List<Detection>, val stats: StatistiquesFeux) : EtatQ4
    data class Erreur(val message: String) : EtatQ4
}

class FeuxViewModel : ViewModel() {

    private val _etat = MutableStateFlow<EtatQ4>(EtatQ4.Attente)
    val etat: StateFlow<EtatQ4> = _etat

    /** Les champs arrivent en texte depuis l'écran : on les vérifie ici, pas dans la vue. */
    fun rechercher(lieu: Lieu, rayonTexte: String, debutTexte: String, finTexte: String) {
        viewModelScope.launch {
            _etat.value = EtatQ4.Chargement
            _etat.value = try {
                val rayon = rayonTexte.replace(',', '.').toDoubleOrNull()
                    ?: error("Rayon invalide")
                require(rayon in 1.0..500.0) { "Le rayon doit être entre 1 et 500 km" }

                val debut = lireDate(debutTexte)
                val fin = lireDate(finTexte)
                require(!fin.isBefore(debut)) { "La date de fin doit être après la date de début" }
                require(ChronoUnit.DAYS.between(debut, fin) < FeuxRepository.JOURS_MAX) {
                    "Période limitée à ${FeuxRepository.JOURS_MAX} jours"
                }

                val periodes = CalculFeux.decouperPeriode(debut, fin)
                val detections = FeuxRepository.detections(lieu, rayon, periodes)
                EtatQ4.Succes(detections, CalculFeux.statistiques(detections))
            } catch (e: Exception) {
                EtatQ4.Erreur(e.message ?: "Erreur inconnue")
            }
        }
    }

    private fun lireDate(texte: String): LocalDate = try {
        LocalDate.parse(texte.trim()) // format AAAA-MM-JJ
    } catch (e: Exception) {
        error("Date invalide : « $texte » (format attendu AAAA-MM-JJ)")
    }
}
