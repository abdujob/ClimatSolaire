package fr.climatsolaire.ui.q1

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold

// TODO (Abdou) : appel API + calcul + affichage
@Composable
fun RechauffementScreen(lieu: Lieu, onRetour: () -> Unit) {
    QuestionScaffold(titre = "Réchauffement depuis 1981", onRetour = onRetour) {
        Text("${lieu.nom} (${lieu.latitude}, ${lieu.longitude})")
        Text("À implémenter")
    }
}
