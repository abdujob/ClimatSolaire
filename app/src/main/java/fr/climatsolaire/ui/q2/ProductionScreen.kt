package fr.climatsolaire.ui.q2

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.climatsolaire.data.nasa.AnnualSolarProduction
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold
import java.time.LocalDate

@Composable
fun ProductionScreen(
    lieu: Lieu,
    vm: ProductionViewModel = viewModel(),
) {
    val etat by vm.etat.collectAsState()

    var puissance by remember { mutableStateOf("3") }
    var surface by remember { mutableStateOf("") }
    var pr by remember { mutableStateOf("0.80") }
    var annee by remember { mutableStateOf((LocalDate.now().year - 1).toString()) }

    val nombre = KeyboardOptions(keyboardType = KeyboardType.Decimal)
    val lancer = { vm.calculer(lieu, puissance, surface, pr, annee) }

    QuestionScaffold(titre = "Production solaire") {
        Text(lieu.nom, style = MaterialTheme.typography.titleMedium)

        OutlinedTextField(puissance, { puissance = it }, label = { Text("Puissance crête (kWc)") },
            keyboardOptions = nombre, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(surface, { surface = it }, label = { Text("ou surface de panneaux (m²), si puissance vide") },
            keyboardOptions = nombre, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(pr, { pr = it }, label = { Text("Ratio de performance (pertes), ex. 0.80") },
            keyboardOptions = nombre, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(annee, { annee = it }, label = { Text("Année des données") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.fillMaxWidth())

        Button(onClick = lancer, enabled = etat !is EtatQ2.Chargement, modifier = Modifier.fillMaxWidth()) {
            Text("Calculer la production")
        }

        when (val e = etat) {
            EtatQ2.Attente -> Text("Décrivez votre installation puis lancez le calcul.")
            EtatQ2.Chargement -> CircularProgressIndicator()
            is EtatQ2.Erreur -> {
                Text("Erreur : ${e.message}", color = MaterialTheme.colorScheme.error)
                Button(onClick = lancer) { Text("Réessayer") }
            }
            is EtatQ2.Succes -> Resultat(e.production, e.puissanceKwc)
        }

        Text(
            "Modèle : production (kWh) = ensoleillement du mois (kWh/m²) × puissance (kWc) × ratio de performance. " +
                "L'ensoleillement est le rayonnement réel (ciel nuageux compris) reçu sur une surface horizontale.",
            style = MaterialTheme.typography.bodySmall,
        )
        Text(
            "Source : NASA POWER, paramètre ALLSKY_SFC_SW_DWN (moyenne mensuelle en kWh/m²/jour)",
            style = MaterialTheme.typography.labelSmall,
        )
    }
}

@Composable
private fun Resultat(p: AnnualSolarProduction, puissanceKwc: Double) {
    Text("%.0f kWh/an".format(p.totalProductionKwh), style = MaterialTheme.typography.displaySmall)
    Text("pour %.1f kWc · ensoleillement : %.0f kWh/m²/an".format(puissanceKwc, p.totalSolarIrradiation))
    Text("Production par mois :", style = MaterialTheme.typography.titleSmall)
    GraphiqueMois(p)
}

/** Une barre par mois : la hauteur est proportionnelle aux kWh produits. */
@Composable
private fun GraphiqueMois(p: AnnualSolarProduction) {
    val couleur = MaterialTheme.colorScheme.primary
    val valeurs = p.months.map { it.productionKwh }
    val maxi = valeurs.maxOrNull()?.takeIf { it > 0 } ?: 1.0

    Text("max %.0f kWh".format(maxi), style = MaterialTheme.typography.labelSmall)
    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
        val largeurBarre = size.width / valeurs.size
        valeurs.forEachIndexed { i, kwh ->
            val hauteur = (kwh / maxi).toFloat() * size.height
            drawRect(
                color = couleur,
                topLeft = Offset(i * largeurBarre + largeurBarre * 0.15f, size.height - hauteur),
                size = Size(largeurBarre * 0.7f, hauteur),
            )
        }
    }
    // Initiales des mois sous les barres
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
        p.months.forEach { mois ->
            val numero = mois.period.substring(4, 6).toInt()
            Text("JFMAMJJASOND"[numero - 1].toString(), style = MaterialTheme.typography.labelSmall)
        }
    }
}
