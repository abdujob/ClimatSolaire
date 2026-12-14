package fr.climatsolaire.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

/** Couleurs de la maquette, utilisées en plus du thème Material. */
object CouleursApp {
    val Bleu = Color(0xFF1D4ED8)        // actions, courbe des températures
    val BleuClair = Color(0xFFDBEAFE)   // onglet actif
    val Chaleur = Color(0xFFC2410C)     // réchauffement, feux, coût
    val Gain = Color(0xFF15803D)        // rentabilité
    val Soleil = Color(0xFFEAB308)      // production solaire
    val Fond = Color(0xFFF6F7F9)
    val Bordure = Color(0xFFE5E7EB)
    val Texte = Color(0xFF111827)
    val TexteSecondaire = Color(0xFF4B5563) // contraste suffisant sur blanc et sur le fond gris
}

private val couleurs = lightColorScheme(
    primary = CouleursApp.Bleu,
    onPrimary = Color.White,
    primaryContainer = CouleursApp.BleuClair,
    onPrimaryContainer = Color(0xFF1E3A8A),
    secondaryContainer = CouleursApp.BleuClair,
    onSecondaryContainer = Color(0xFF1E3A8A),
    tertiary = CouleursApp.Gain,
    background = CouleursApp.Fond,
    onBackground = CouleursApp.Texte,
    surface = Color.White,
    onSurface = CouleursApp.Texte,
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = CouleursApp.TexteSecondaire,
    surfaceContainer = Color.White,
    outline = Color(0xFFD1D5DB),
    outlineVariant = CouleursApp.Bordure,
    error = Color(0xFFB91C1C),
)

// Titres et grands chiffres en gras, comme sur la maquette
private val base = Typography()
private val typographie = base.copy(
    displayMedium = base.displayMedium.copy(fontWeight = FontWeight.Bold),
    displaySmall = base.displaySmall.copy(fontWeight = FontWeight.Bold),
    headlineSmall = base.headlineSmall.copy(fontWeight = FontWeight.Bold),
    titleMedium = base.titleMedium.copy(fontWeight = FontWeight.SemiBold),
)

private val formes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(18.dp),
)

/** Thème clair de la maquette (fond gris clair, cartes blanches, bleu pour les actions). */
@Composable
fun ClimatSolaireTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = couleurs,
        typography = typographie,
        shapes = formes,
        content = content,
    )
}
