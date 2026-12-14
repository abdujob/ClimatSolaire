package fr.climatsolaire.ui.q1

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.domain.ResultatRechauffement
import fr.climatsolaire.ui.QuestionScaffold
import kotlinx.coroutines.delay

@Composable
fun RechauffementScreen(
    lieu: Lieu,
    onRetour: () -> Unit,
    vm: RechauffementViewModel = viewModel(),
) {
    // Lance le chargement à l'ouverture de l'écran (et si le lieu change)
    LaunchedEffect(lieu) { vm.charger(lieu) }
    val etat by vm.etat.collectAsState()

    QuestionScaffold(titre = "Réchauffement depuis 1981", onRetour = onRetour) {
        Text(lieu.nom, style = MaterialTheme.typography.titleMedium)

        when (val e = etat) {
            EtatQ1.Chargement -> CircularProgressIndicator()

            is EtatQ1.Erreur -> {
                Text("Erreur : ${e.message}", color = MaterialTheme.colorScheme.error)
                Button(onClick = { vm.charger(lieu) }) { Text("Réessayer") }
            }

            is EtatQ1.Succes -> {
                if (e.depuisCache) MessageCache()
                Resultat(lieu, e.resultat)
            }
        }

        Text(
            "Source : NASA POWER (température à 2 m, T2M, moyennes annuelles)",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

/** Petit message affiché 2 secondes quand les données viennent du cache. */
@Composable
private fun MessageCache() {
    var visible by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(2000)
        visible = false
    }
    if (visible) {
        Text("Données chargées depuis le cache", color = MaterialTheme.colorScheme.tertiary)
    }
}

@Composable
private fun Resultat(lieu: Lieu, r: ResultatRechauffement) {
    var vueGraphique by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        // La réponse en une phrase
        Text("%+.2f °C".format(r.rechauffementTotal), style = MaterialTheme.typography.displayMedium)
        Text(
            "${lieu.nom} s'est réchauffé d'environ %.1f °C entre ${r.anneeDebut} et ${r.anneeFin} (%+.2f °C par décennie)."
                .format(r.rechauffementTotal, r.pente * 10)
        )
        Text(
            "Mesure : pente de la droite de tendance (régression linéaire) sur toutes les années, " +
                "moins sensible à une année exceptionnelle qu'une simple différence.",
            style = MaterialTheme.typography.bodySmall,
        )

        // Bouton pour passer du graphique aux cartes
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            FilterChip(selected = vueGraphique, onClick = { vueGraphique = true }, label = { Text("Graphique") })
            FilterChip(selected = !vueGraphique, onClick = { vueGraphique = false }, label = { Text("Cartes") })
        }

        if (vueGraphique) {
            GraphiqueTemperatures(r)
        } else {
            CartesAnnees(r)
        }
    }
}

/** Une carte par année ; le nombre de colonnes s'adapte à la largeur de l'écran. */
@Composable
private fun CartesAnnees(r: ResultatRechauffement) {
    LazyVerticalGrid(
        columns = GridCells.Adaptive(minSize = 100.dp),
        modifier = Modifier.fillMaxWidth(),
    ) {
        items(r.temperatures.entries.toList()) { (annee, temperature) ->
            Card(Modifier.padding(4.dp)) {
                Column(Modifier.padding(8.dp)) {
                    Text("$annee", fontWeight = FontWeight.Bold)
                    Text("%.1f °C".format(temperature))
                }
            }
        }
    }
}
