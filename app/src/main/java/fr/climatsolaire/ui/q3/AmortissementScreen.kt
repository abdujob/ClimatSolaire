package fr.climatsolaire.ui.q3

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold

// TODO (binôme) : appel API + calcul + affichage
@Composable
fun AmortissementScreen(lieu: Lieu, onRetour: () -> Unit) {
    QuestionScaffold(titre = "Amortissement", onRetour = onRetour) {
        Text("${lieu.nom} (${lieu.latitude}, ${lieu.longitude})")
        Text("À implémenter")
    }
}
