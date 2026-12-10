package fr.climatsolaire.ui.q1

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import fr.climatsolaire.data.remote.NasaPowerApi
import fr.climatsolaire.domain.CalculRechauffement
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.domain.ResultatRechauffement
import kotlinx.coroutines.launch
import java.time.LocalDate

// Les 3 états possibles de l'écran
sealed interface EtatQ1 {
    data object Chargement : EtatQ1
    data class Succes(val resultat: ResultatRechauffement) : EtatQ1
    data class Erreur(val message: String) : EtatQ1
}

class RechauffementViewModel : ViewModel() {

    var etat by mutableStateOf<EtatQ1>(EtatQ1.Chargement)
        private set

    fun charger(lieu: Lieu) {
        viewModelScope.launch {
            etat = EtatQ1.Chargement
            etat = try {
                val reponse = NasaPowerApi.instance.getMensuel(
                    parametres = "T2M",
                    latitude = lieu.latitude,
                    longitude = lieu.longitude,
                    anneeDebut = 1981,
                    anneeFin = LocalDate.now().year - 1, // dernière année complète
                )
                val t2m = reponse.properties.parameter["T2M"] ?: error("Pas de données T2M")
                EtatQ1.Succes(CalculRechauffement.calculer(t2m))
            } catch (e: Exception) {
                EtatQ1.Erreur(e.message ?: "Erreur inconnue")
            }
        }
    }
}
