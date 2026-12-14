
package fr.climatsolaire.ui.q4

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import fr.climatsolaire.data.nasa.FireAreaCalculator
import fr.climatsolaire.data.nasa.FireHotspot
import fr.climatsolaire.data.nasa.FirmsAvailabilityService
import fr.climatsolaire.data.nasa.FirmsPeriodService
import fr.climatsolaire.data.nasa.FirmsStatistics
import fr.climatsolaire.data.nasa.FirmsStatisticsCalculator
import fr.climatsolaire.domain.Lieu
import fr.climatsolaire.ui.QuestionScaffold
import java.time.LocalDate
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

// Remplace cette valeur par ta véritable clé NASA FIRMS.
private const val NASA_FIRMS_MAP_KEY = "REMPLACE_PAR_TA_CLE_NASA"

@Composable
fun FeuxScreen(
    lieu: Lieu,
    onRetour: () -> Unit
) {
    val scope = rememberCoroutineScope()

    val availabilityService = remember {
        FirmsAvailabilityService()
    }

    val periodService = remember {
        FirmsPeriodService()
    }

    var dateDebut by remember {
        mutableStateOf(LocalDate.now().minusDays(4).toString())
    }

    var dateFin by remember {
        mutableStateOf(LocalDate.now().toString())
    }

    var detections by remember {
        mutableStateOf<List<FireHotspot>>(emptyList())
    }

    var statistiques by remember {
        mutableStateOf<FirmsStatistics?>(null)
    }

    var sourceUtilisee by remember {
        mutableStateOf<String?>(null)
    }

    var chargement by remember {
        mutableStateOf(false)
    }

    var erreur by remember {
        mutableStateOf<String?>(null)
    }

    QuestionScaffold(
        titre = "Départs de feux",
        onRetour = onRetour
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            Text(
                text = "Surveillance des feux par satellite",
                style = MaterialTheme.typography.headlineSmall
            )

            // LOCALISATION
            Card(
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Zone surveillée",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(lieu.nom)
                    Text("Latitude : ${lieu.latitude}")
                    Text("Longitude : ${lieu.longitude}")

                    Text(
                        text = "Rayon de surveillance : 25 km",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            // PÉRIODE
            Text(
                text = "Période d'analyse",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = dateDebut,
                onValueChange = { dateDebut = it },
                label = { Text("Date de début (AAAA-MM-JJ)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            OutlinedTextField(
                value = dateFin,
                onValueChange = { dateFin = it },
                label = { Text("Date de fin (AAAA-MM-JJ)") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // RECHERCHE
            Button(
                onClick = {
                    scope.launch {
                        try {
                            erreur = null
                            detections = emptyList()
                            statistiques = null
                            sourceUtilisee = null
                            chargement = true

                            // Récupération de la clé
                            val mapKey = NASA_FIRMS_MAP_KEY

                            require(
                                mapKey.isNotBlank() &&
                                        mapKey != "REMPLACE_PAR_TA_CLE_NASA"
                            ) {
                                "La clé NASA FIRMS n'a pas été renseignée dans FeuxScreen.kt."
                            }

                            // Vérification des dates
                            val debut = LocalDate.parse(dateDebut.trim())
                            val fin = LocalDate.parse(dateFin.trim())

                            require(!debut.isAfter(fin)) {
                                "La date de début doit précéder ou être égale à la date de fin."
                            }

                            // Calcul de la zone autour du lieu
                            val zone = FireAreaCalculator.calculate(
                                latitude = lieu.latitude,
                                longitude = lieu.longitude,
                                radiusKm = 25.0
                            )

                            // Récupération des disponibilités NASA
                            val disponibilites =
                                availabilityService.getAvailability(mapKey)

                            // Priorité aux sources récentes,
                            // puis aux archives historiques.
                            val sourcesPrioritaires = listOf(
                                "VIIRS_NOAA21_NRT",
                                "VIIRS_NOAA20_NRT",
                                "VIIRS_SNPP_NRT",
                                "VIIRS_NOAA21_SP",
                                "VIIRS_NOAA20_SP",
                                "VIIRS_SNPP_SP",
                                "MODIS_NRT",
                                "MODIS_SP"
                            )

                            // Sélection d'une source couvrant toute la période
                            val source = sourcesPrioritaires
                                .firstNotNullOfOrNull { nom ->
                                    disponibilites.firstOrNull {
                                        it.source == nom &&
                                                it.covers(debut, fin)
                                    }?.source
                                }

                            requireNotNull(source) {
                                "Aucune source NASA FIRMS ne couvre toute cette période."
                            }

                            sourceUtilisee = source

                            // Récupération des détections
                            val resultat =
                                periodService.getFireHotspotsForPeriod(

                                    west = zone.west,
                                    south = zone.south,
                                    east = zone.east,
                                    north = zone.north,
                                    startDate = debut,
                                    endDate = fin,
                                    source = source
                                )

                            detections = resultat

                            // Calcul des statistiques
                            statistiques =
                                FirmsStatisticsCalculator.calculate(resultat)

                        } catch (e: CancellationException) {
                            throw e
                        } catch (e: Exception) {
                            erreur = e.message
                                ?: "Une erreur est survenue pendant la recherche."
                        } finally {
                            chargement = false
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                enabled = !chargement
            ) {
                Text("Rechercher les détections")
            }

            // CHARGEMENT
            if (chargement) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )

                Text(
                    text = "Interrogation des satellites NASA...",
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }

            // ERREUR
            erreur?.let { message ->
                Text(
                    text = message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            // RÉSULTATS
            statistiques?.let { stats ->

                Spacer(Modifier.height(8.dp))

                Text(
                    text = "Résultats de l'analyse",
                    style = MaterialTheme.typography.titleLarge
                )

                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text("Nombre total de détections")

                        Text(
                            text = stats.totalDetections.toString(),
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )

                        Text(
                            text = "Jour le plus actif : ${
                                stats.busiestDay ?: "Aucun"
                            }"
                        )

                        Text(
                            text = "Détections ce jour : ${stats.busiestDayDetections}"
                        )

                        Text(
                            text = "Source satellite : ${sourceUtilisee ?: "-"}"
                        )

                        stats.strongestDetection?.let { feu ->

                            Spacer(Modifier.height(8.dp))

                            Text(
                                text = "Détection la plus intense",
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("FRP : ${feu.frp} MW")
                            Text("Date : ${feu.acquisitionDate}")
                            Text("Satellite : ${feu.satellite}")
                        }
                    }
                }

                // LISTE DES DÉTECTIONS
                Text(
                    text = "Détail des détections",
                    style = MaterialTheme.typography.titleLarge
                )

                if (detections.isEmpty()) {
                    Text("Aucune détection de feu dans cette zone.")
                } else {
                    detections.forEachIndexed { index, feu ->

                        Card(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "Détection ${index + 1}",
                                    style = MaterialTheme.typography.titleMedium
                                )

                                Text(
                                    "Coordonnées : ${feu.latitude}, ${feu.longitude}"
                                )

                                Text("Date : ${feu.acquisitionDate}")
                                Text("Heure : ${feu.acquisitionTime}")
                                Text("Satellite : ${feu.satellite}")
                                Text("Confiance : ${feu.confidence}")
                                Text("Luminosité : ${feu.brightness}")
                                Text("FRP : ${feu.frp} MW")
                            }
                        }
                    }
                }
            }
        }
    }
}
