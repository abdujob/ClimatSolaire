package fr.climatsolaire.ui.q2

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold

// TODO (binôme) : appel API + calcul + affichage
@Composable
fun ProductionScreen(lieu: Lieu, onRetour: () -> Unit) {
    QuestionScaffold(titre = "Production solaire", onRetour = onRetour) {
        Text("${lieu.nom} (${lieu.latitude}, ${lieu.longitude})")
        Text("À implémenter")
    }
}
