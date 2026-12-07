package fr.climatsolaire.ui.q4

import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold

// TODO (Abdou) : appel API + calcul + affichage
@Composable
fun FeuxScreen(lieu: Lieu, onRetour: () -> Unit) {
    QuestionScaffold(titre = "Départs de feux", onRetour = onRetour) {
        Text("${lieu.nom} (${lieu.latitude}, ${lieu.longitude})")
        Text("À implémenter")
    }
}
