package fr.climatsolaire.ui.q3

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.climatsolaire.data.nasa.NasaPowerRepository
import fr.climatsolaire.data.repository.PrixKwh
import fr.climatsolaire.data.repository.TarifRepository
import fr.climatsolaire.domain.CalculAmortissement
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.domain.ResultatAmortissement
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.time.LocalDate

sealed interface EtatQ3 {
    data object Attente : EtatQ3
    data object Chargement : EtatQ3
    data class Succes(val productionKwh: Double, val resultat: ResultatAmortissement) : EtatQ3
    data class Erreur(val message: String) : EtatQ3
}

class AmortissementViewModel : ViewModel() {

    private val _etat = MutableStateFlow<EtatQ3>(EtatQ3.Attente)
    val etat: StateFlow<EtatQ3> = _etat

    // Production de la Q2 (calculée par le code du binôme), réutilisée ici
    private val repositorySolaire = NasaPowerRepository()

    // Prix du kWh lu dans le fichier de la CRE (null tant qu'il n'est pas chargé)
    private val _prixCre = MutableStateFlow<PrixKwh?>(null)
    val prixCre: StateFlow<PrixKwh?> = _prixCre

    init {
        viewModelScope.launch { _prixCre.value = TarifRepository.prixKwhActuel() }
    }

    /** Prix de référence proposé à l'utilisateur pour une puissance donnée. */
    fun prixReference(puissanceTexte: String): String {
        val p = lireNombre(puissanceTexte) ?: return ""
        return if (p > 0) "%.0f".format(CalculAmortissement.prixInstallation(p)) else ""
    }

    fun calculer(
        lieu: Lieu,
        puissanceTexte: String,
        coutTexte: String,
        autoconsoTexte: String,
        prixKwhTexte: String,
        rachatTexte: String,
        hausseTexte: String,
    ) {
        viewModelScope.launch {
            _etat.value = EtatQ3.Chargement
            _etat.value = try {
                val puissance = lireNombre(puissanceTexte) ?: error("Puissance invalide")
                val cout = lireNombre(coutTexte) ?: error("Coût invalide")
                val autoconso = (lireNombre(autoconsoTexte) ?: error("Taux d'autoconsommation invalide")) / 100
                val prixKwh = lireNombre(prixKwhTexte) ?: error("Prix du kWh invalide")
                val rachat = lireNombre(rachatTexte) ?: error("Tarif de rachat invalide")
                val hausse = (lireNombre(hausseTexte) ?: error("Hausse annuelle invalide")) / 100

                // 1. Production annuelle estimée (Q2) sur la dernière année complète
                val production = repositorySolaire.getSolarProduction(
                    latitude = lieu.latitude,
                    longitude = lieu.longitude,
                    year = LocalDate.now().year - 1,
                    installedPowerKwp = puissance,
                ).totalProductionKwh

                // 2. Calcul de l'amortissement (fonction pure)
                val resultat = CalculAmortissement.calculer(
                    productionAnnuelleKwh = production,
                    cout = cout,
                    tauxAutoconsommation = autoconso,
                    prixKwh = prixKwh,
                    tarifRachat = rachat,
                    hausseAnnuellePrix = hausse,
                )
                EtatQ3.Succes(production, resultat)
            } catch (e: Exception) {
                EtatQ3.Erreur(e.message ?: "Erreur inconnue")
            }
        }
    }

    /** Accepte "0,1952" comme "0.1952" (toDouble() échoue avec une virgule). */
    private fun lireNombre(texte: String): Double? = texte.trim().replace(',', '.').toDoubleOrNull()
}
