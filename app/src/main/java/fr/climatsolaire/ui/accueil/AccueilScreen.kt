package fr.climatsolaire.ui.accueil

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import fr.climatsolaire.domain.Lieu

private val QUESTIONS = listOf(
    1 to "De combien ce lieu s'est-il réchauffé depuis 1981 ?",
    2 to "Combien produiraient des panneaux solaires sur un toit ?",
    3 to "En combien d'années l'installation serait-elle amortie ?",
    4 to "Combien de départs de feux détectés par satellite ?",
)

@Composable
fun AccueilScreen(
    lieu: Lieu,
    onLieuChange: (Lieu) -> Unit,
    onQuestion: (Int) -> Unit,
) {
    var nom by remember { mutableStateOf(lieu.nom) }
    var lat by remember { mutableStateOf(lieu.latitude.toString()) }
    var lon by remember { mutableStateOf(lieu.longitude.toString()) }

    val latitude = lat.replace(',', '.').toDoubleOrNull()
    val longitude = lon.replace(',', '.').toDoubleOrNull()
    val valide = latitude != null && latitude in -90.0..90.0 &&
        longitude != null && longitude in -180.0..180.0

    Scaffold { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Text("Climat & Solaire", style = MaterialTheme.typography.headlineMedium)
            Text("Choisissez un lieu", style = MaterialTheme.typography.titleMedium)

            OutlinedTextField(nom, { nom = it }, label = { Text("Nom du lieu") },
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(lat, { lat = it }, label = { Text("Latitude (-90 à 90)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth())
            OutlinedTextField(lon, { lon = it }, label = { Text("Longitude (-180 à 180)") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth())

            if (!valide) {
                Text("Coordonnées invalides", color = MaterialTheme.colorScheme.error)
            }

            QUESTIONS.forEach { (n, texte) ->
                Button(
                    onClick = {
                        onLieuChange(Lieu(nom.ifBlank { "Lieu" }, latitude!!, longitude!!))
                        onQuestion(n)
                    },
                    enabled = valide,
                    modifier = Modifier.fillMaxWidth(),
                ) { Text("Q$n. $texte") }
            }
        }
    }
}
