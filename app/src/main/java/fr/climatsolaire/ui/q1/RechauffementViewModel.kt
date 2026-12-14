package fr.climatsolaire.ui.q1

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.climatsolaire.data.repository.TemperatureRepository
import fr.climatsolaire.domain.CalculRechauffement
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.domain.ResultatRechauffement
import java.time.LocalDate
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

// Les 3 états possibles de l'écran
sealed interface EtatQ1 {
    data object Chargement : EtatQ1
    data class Succes(val resultat: ResultatRechauffement, val depuisCache: Boolean) : EtatQ1
    data class Erreur(val message: String) : EtatQ1
}

class RechauffementViewModel : ViewModel() {

    // L'écran observe ce StateFlow ; seul le ViewModel peut le modifier
    private val _etat = MutableStateFlow<EtatQ1>(EtatQ1.Chargement)
    val etat: StateFlow<EtatQ1> = _etat

    fun charger(lieu: Lieu) {
        viewModelScope.launch {
            _etat.value = EtatQ1.Chargement
            _etat.value = try {
                val (t2m, depuisCache) = TemperatureRepository.mensuel(
                    parametre = "T2M",
                    lieu = lieu,
                    anneeDebut = 1981,
                    anneeFin = LocalDate.now().year - 1, // dernière année complète
                )
                EtatQ1.Succes(CalculRechauffement.calculer(t2m), depuisCache)
            } catch (e: Exception) {
                EtatQ1.Erreur(e.message ?: "Erreur inconnue")
            }
        }
    }
}
