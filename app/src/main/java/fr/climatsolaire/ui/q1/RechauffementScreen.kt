package fr.climatsolaire.ui.q1

import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold

@Composable
fun RechauffementScreen(
    lieu: Lieu,
    onRetour: () -> Unit,
    vm: RechauffementViewModel = viewModel(),
) {
    // Lance le chargement à l'ouverture de l'écran (et si le lieu change)
    LaunchedEffect(lieu) { vm.charger(lieu) }

    QuestionScaffold(titre = "Réchauffement depuis 1981", onRetour = onRetour) {
        Text(lieu.nom, style = MaterialTheme.typography.titleMedium)

        when (val e = vm.etat) {
            EtatQ1.Chargement -> CircularProgressIndicator()

            is EtatQ1.Erreur -> Text("Erreur : ${e.message}", color = MaterialTheme.colorScheme.error)

            is EtatQ1.Succes -> {
                val r = e.resultat
                Text(
                    "%+.2f °C".format(r.rechauffementTotal),
                    style = MaterialTheme.typography.displayMedium,
                )
                Text("entre ${r.anneeDebut} et ${r.anneeFin}")
                Text("soit %+.2f °C par décennie".format(r.pente * 10))
            }
        }
    }
}
