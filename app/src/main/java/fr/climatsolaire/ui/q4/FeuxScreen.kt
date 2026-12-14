package fr.climatsolaire.ui.q4

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold
import java.time.LocalDate

@Composable
fun FeuxScreen(
    lieu: Lieu,
    onRetour: () -> Unit,
    vm: FeuxViewModel = viewModel(),
) {
    val etat by vm.etat.collectAsState()

    // Valeurs par défaut : les 30 derniers jours, 50 km autour du lieu
    var rayon by remember { mutableStateOf("50") }
    var debut by remember { mutableStateOf(LocalDate.now().minusDays(30).toString()) }
    var fin by remember { mutableStateOf(LocalDate.now().minusDays(1).toString()) }

    QuestionScaffold(titre = "Départs de feux", onRetour = onRetour) {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text(lieu.nom, style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(rayon, { rayon = it }, label = { Text("Rayon (km)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(debut, { debut = it }, label = { Text("Début (AAAA-MM-JJ)") },
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(fin, { fin = it }, label = { Text("Fin (AAAA-MM-JJ)") },
                modifier = Modifier.fillMaxWidth())

            Button(
                onClick = { vm.rechercher(lieu, rayon, debut, fin) },
                enabled = etat !is EtatQ4.Chargement,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Rechercher les feux") }

            when (val e = etat) {
                EtatQ4.Attente -> Text("Choisissez une période puis lancez la recherche.")

                EtatQ4.Chargement -> CircularProgressIndicator()

                is EtatQ4.Erreur -> {
                    Text("Erreur : ${e.message}", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { vm.rechercher(lieu, rayon, debut, fin) }) { Text("Réessayer") }
                }

                is EtatQ4.Succes -> {
                    val s = e.stats
                    Text("${s.nombre} détections", style = MaterialTheme.typography.displaySmall)
                    if (s.jourLePlusActif != null) {
                        Text("Jour le plus actif : ${s.jourLePlusActif} (${s.detectionsCeJour} détections)")
                    }
                    if (s.frpMax != null) {
                        Text("Feu le plus intense : %.1f MW (puissance radiative, FRP)".format(s.frpMax))
                    }
                    Text(
                        "Attention : une détection est un pixel chaud vu par le satellite, pas un incendie. " +
                            "Un même feu peut produire des dizaines de détections.",
                        style = MaterialTheme.typography.bodySmall,
                    )

                    CarteFeux(
                        lieu = lieu,
                        detections = e.detections,
                        modifier = Modifier.fillMaxWidth().height(320.dp).clipToBounds(),
                    )
                    Text("© OpenStreetMap contributors", style = MaterialTheme.typography.labelSmall)
                }
            }

            Text(
                "Source : NASA FIRMS (capteur VIIRS S-NPP, archive SP ou quasi temps réel NRT)",
                style = MaterialTheme.typography.labelSmall,
            )
        }
    }
}
