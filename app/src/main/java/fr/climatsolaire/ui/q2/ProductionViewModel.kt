package fr.climatsolaire.ui.q2

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.climatsolaire.data.nasa.AnnualSolarProduction
import fr.climatsolaire.data.nasa.NasaPowerRepository
import fr.climatsolaire.domain.ConversionSolaire
import fr.climatsolaire.domain.Lieu
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed interface EtatQ2 {
    data object Attente : EtatQ2
    data object Chargement : EtatQ2
    data class Succes(val production: AnnualSolarProduction, val puissanceKwc: Double) : EtatQ2
    data class Erreur(val message: String) : EtatQ2
}

/** MVVM : c'est le ViewModel (et non l'écran) qui appelle NASA POWER et lance le calcul. */
class ProductionViewModel : ViewModel() {

    private val _etat = MutableStateFlow<EtatQ2>(EtatQ2.Attente)
    val etat: StateFlow<EtatQ2> = _etat

    private val repository = NasaPowerRepository() // service + calculs écrits par le binôme

    fun calculer(lieu: Lieu, puissanceTexte: String, surfaceTexte: String, prTexte: String, anneeTexte: String) {
        viewModelScope.launch {
            _etat.value = EtatQ2.Chargement
            _etat.value = try {
                // L'utilisateur donne la puissance (kWc) OU la surface (m²)
                val puissance = lireNombre(puissanceTexte)
                    ?: lireNombre(surfaceTexte)?.let { ConversionSolaire.puissanceDepuisSurface(it) }
                    ?: error("Indiquez une puissance (kWc) ou une surface (m²)")
                val pr = lireNombre(prTexte) ?: error("Ratio de performance invalide")
                val annee = anneeTexte.trim().toIntOrNull() ?: error("Année invalide")

                val production = repository.getSolarProduction(
                    latitude = lieu.latitude,
                    longitude = lieu.longitude,
                    year = annee,
                    installedPowerKwp = puissance,
                    performanceRatio = pr,
                )
                EtatQ2.Succes(production, puissance)
            } catch (e: Exception) {
                EtatQ2.Erreur(e.message ?: "Erreur inconnue")
            }
        }
    }

    private fun lireNombre(texte: String): Double? = texte.trim().replace(',', '.').toDoubleOrNull()
}
