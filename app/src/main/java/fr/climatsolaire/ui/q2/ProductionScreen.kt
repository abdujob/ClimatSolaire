
package fr.climatsolaire.ui.q2

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.climatsolaire.data.nasa.AnnualSolarProduction
import fr.climatsolaire.data.nasa.NasaPowerRepository
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import java.util.Locale

@Composable
fun ProductionScreen(
    lieu: Lieu,
    onRetour: () -> Unit
) {
    val repository = remember { NasaPowerRepository() }
    val scope = rememberCoroutineScope()

    var puissance by remember { mutableStateOf("3.0") }
    var rendement by remember { mutableStateOf("0.80") }
    var annee by remember { mutableStateOf("2025") }

    var resultat by remember { mutableStateOf<AnnualSolarProduction?>(null) }
    var chargement by remember { mutableStateOf(false) }
    var erreur by remember { mutableStateOf<String?>(null) }

    QuestionScaffold(
        titre = "Production solaire",
        onRetour = onRetour
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Estimation photovoltaïque",
                style = MaterialTheme.typography.headlineSmall
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Localisation",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Spacer(Modifier.height(8.dp))
                    Text(lieu.nom)
                    Text(
                        text = "Latitude : ${lieu.latitude}",
                        style = MaterialTheme.typography.bodySmall
                    )
                    Text(
                        text = "Longitude : ${lieu.longitude}",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            Text(
                text = "Paramètres de l'installation",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = puissance,
                onValueChange = { puissance = it },
                label = { Text("Puissance installée (kWc)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = rendement,
                onValueChange = { rendement = it },
                label = { Text("Ratio de performance (0 à 1)") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = annee,
                onValueChange = { annee = it },
                label = { Text("Année à étudier") },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number
                ),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Button(
                onClick = {
                    val puissanceValue =
                        puissance.replace(',', '.').toDoubleOrNull()
                    val rendementValue =
                        rendement.replace(',', '.').toDoubleOrNull()
                    val anneeValue = annee.toIntOrNull()

                    when {
                        puissanceValue == null || puissanceValue <= 0 -> {
                            erreur = "Saisis une puissance positive."
                        }

                        rendementValue == null ||
                                rendementValue <= 0 ||
                                rendementValue > 1 -> {
                            erreur = "Le rendement doit être compris entre 0 et 1."
                        }

                        anneeValue == null || anneeValue < 1981 -> {
                            erreur = "Année invalide."
                        }

                        else -> {
                            erreur = null
                            resultat = null
                            chargement = true

                            scope.launch {
                                try {
                                    resultat = repository.getSolarProduction(
                                        latitude = lieu.latitude,
                                        longitude = lieu.longitude,
                                        year = anneeValue,
                                        installedPowerKwp = puissanceValue,
                                        performanceRatio = rendementValue
                                    )
                                } catch (e: CancellationException) {
                                    throw e
                                } catch (e: Exception) {
                                    erreur = e.message
                                        ?: "Impossible de récupérer les données NASA."
                                } finally {
                                    chargement = false
                                }
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !chargement
            ) {
                Text("Calculer la production")
            }

            if (chargement) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
                Text(
                    text = "Récupération des données NASA POWER...",
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            erreur?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            resultat?.let { production ->
                Text(
                    text = "Résultats pour $annee",
                    style = MaterialTheme.typography.titleLarge
                )

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Production annuelle estimée")
                        Text(
                            text = "${format(production.totalProductionKwh)} kWh",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Spacer(Modifier.height(12.dp))

                        Text("Irradiation annuelle")
                        Text(
                            text = "${format(production.totalSolarIrradiation)} kWh/m²"
                        )
                    }
                }

                Text(
                    text = "Détail mensuel",
                    style = MaterialTheme.typography.titleLarge
                )

                production.months.forEach { mois ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = mois.period,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Text(
                                    text = "${format(mois.solarIrradiation)} kWh/m²",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }

                            Text(
                                text = "${format(mois.productionKwh)} kWh",
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun format(value: Double): String {
    return String.format(Locale.FRANCE, "%.2f", value)
}
