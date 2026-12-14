package fr.climatsolaire.ui.q3

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import fr.climatsolaire.domain.HypothesesSolaires
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.domain.ResultatAmortissement
import fr.climatsolaire.ui.CarteResultat
import fr.climatsolaire.ui.CaseStat
import fr.climatsolaire.ui.QuestionScaffold
import fr.climatsolaire.ui.TexteSource
import fr.climatsolaire.ui.theme.CouleursApp
import java.util.Locale

@Composable
fun AmortissementScreen(
    lieu: Lieu,
    vm: AmortissementViewModel = viewModel(),
) {
    val etat by vm.etat.collectAsState()
    val prixCre by vm.prixCre.collectAsState()

    var puissance by remember { mutableStateOf("3") }
    var cout by remember { mutableStateOf(vm.prixReference("3")) }
    var autoconso by remember { mutableStateOf("%.0f".format(HypothesesSolaires.TAUX_AUTOCONSOMMATION * 100)) }
    var prixKwh by remember { mutableStateOf(HypothesesSolaires.PRIX_KWH_BASE_TTC.toString()) }
    var rachat by remember { mutableStateOf(HypothesesSolaires.TARIF_RACHAT_SURPLUS.toString()) }
    var hausse by remember { mutableStateOf("%.0f".format(HypothesesSolaires.HAUSSE_PRIX_ANNUELLE * 100)) }

    // Dès que le prix de la CRE est chargé, on le met dans le champ (l'utilisateur peut le modifier)
    LaunchedEffect(prixCre) {
        prixCre?.let { prixKwh = "%.4f".format(Locale.US, it.valeur) }
    }

    val nombre = KeyboardOptions(keyboardType = KeyboardType.Decimal)

    QuestionScaffold(titre = "Amortissement") {
        Column(
            Modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            // Champs deux par deux, comme sur la maquette
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    puissance,
                    {
                        puissance = it
                        cout = vm.prixReference(it) // propose le prix de référence pour cette puissance
                    },
                    label = { Text("Puissance (kWc)") }, keyboardOptions = nombre, modifier = Modifier.weight(1f),
                )
                OutlinedTextField(cout, { cout = it }, label = { Text("Coût du devis (€)") },
                    keyboardOptions = nombre, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(autoconso, { autoconso = it }, label = { Text("Autoconso. (%)") },
                    keyboardOptions = nombre, modifier = Modifier.weight(1f))
                OutlinedTextField(prixKwh, { prixKwh = it }, label = { Text("Prix du kWh (€)") },
                    keyboardOptions = nombre, modifier = Modifier.weight(1f))
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(rachat, { rachat = it }, label = { Text("Rachat surplus (€)") },
                    keyboardOptions = nombre, modifier = Modifier.weight(1f))
                OutlinedTextField(hausse, { hausse = it }, label = { Text("Hausse prix (%/an)") },
                    keyboardOptions = nombre, modifier = Modifier.weight(1f))
            }
            prixCre?.let { TexteSource("Prix du kWh : ${it.origine}") }

            Button(
                onClick = { vm.calculer(lieu, puissance, cout, autoconso, prixKwh, rachat, hausse) },
                enabled = etat !is EtatQ3.Chargement,
                modifier = Modifier.fillMaxWidth(),
            ) { Text("Calculer") }

            when (val e = etat) {
                EtatQ3.Attente -> Text("Renseignez votre installation puis lancez le calcul.")
                EtatQ3.Chargement -> CircularProgressIndicator()
                is EtatQ3.Erreur -> {
                    Text("Erreur : ${e.message}", color = MaterialTheme.colorScheme.error)
                    Button(onClick = { vm.calculer(lieu, puissance, cout, autoconso, prixKwh, rachat, hausse) }) {
                        Text("Réessayer")
                    }
                }
                is EtatQ3.Succes -> Resultat(e.productionKwh, e.resultat)
            }

            TexteSource(
                "Sources : production NASA POWER (Q2) ; prix du kWh : CRE, historique des tarifs réglementés (option Base) ; " +
                    "rachat : arrêté tarifaire (photovoltaique.info). Valeurs modifiables."
            )
        }
    }
}

@Composable
private fun Resultat(productionKwh: Double, r: ResultatAmortissement) {
    CarteResultat {
        Text(
            if (r.anneesRetour != null) "Amorti en ${r.anneesRetour} ans" else "Non amorti en ${r.gainsCumules.size} ans",
            style = MaterialTheme.typography.displaySmall,
            color = if (r.anneesRetour != null) CouleursApp.Gain else CouleursApp.Chaleur,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            CaseStat("Gain 1re année", "%.0f €".format(r.gainPremiereAnnee), Modifier.weight(1f))
            CaseStat("Sur ${r.gainsCumules.size} ans", "%.0f €".format(r.gainsCumules.last()), Modifier.weight(1f))
        }
        Text(
            "Production estimée : %.0f kWh/an · coût : %.0f €".format(productionKwh, r.cout),
            style = MaterialTheme.typography.bodySmall,
            color = CouleursApp.TexteSecondaire,
        )
        GraphiqueGains(r)
    }
}

/** Gains cumulés année après année (vert) comparés au coût de l'installation (rouge). */
@Composable
private fun GraphiqueGains(r: ResultatAmortissement) {
    val couleurGains = CouleursApp.Gain
    val couleurCout = CouleursApp.Chaleur
    val maxi = maxOf(r.gainsCumules.last(), r.cout)

    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val n = r.gainsCumules.size
        fun x(annee: Int) = annee.toFloat() / n * size.width
        fun y(euros: Double) = size.height - (euros / maxi).toFloat() * size.height

        // Ligne horizontale du coût
        drawLine(couleurCout, Offset(0f, y(r.cout)), Offset(size.width, y(r.cout)), strokeWidth = 3f)

        // Courbe des gains cumulés (part de 0 € à l'année 0)
        var precedent = Offset(x(0), y(0.0))
        r.gainsCumules.forEachIndexed { i, gain ->
            val point = Offset(x(i + 1), y(gain))
            drawLine(couleurGains, precedent, point, strokeWidth = 4f)
            precedent = point
        }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text("année 0", style = MaterialTheme.typography.labelSmall)
        Text("— gains cumulés", color = couleurGains, style = MaterialTheme.typography.labelSmall)
        Text("— coût", color = couleurCout, style = MaterialTheme.typography.labelSmall)
        Text("année ${r.gainsCumules.size}", style = MaterialTheme.typography.labelSmall)
    }
}
