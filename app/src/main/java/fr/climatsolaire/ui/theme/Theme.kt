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

/** Palette « Arctique » de la maquette (n° 7), utilisée en plus du thème Material. */
object CouleursApp {
    val Bleu = Color(0xFF0369A1)        // bleu glacier : actions, barre du haut, courbe
    val BleuClair = Color(0xFFE0F2FE)   // onglet actif
    val Chaleur = Color(0xFFC2410C)     // réchauffement, feux, coût
    val Gain = Color(0xFF0F766E)        // rentabilité
    val Soleil = Color(0xFFCA8A04)      // production solaire
    val Fond = Color(0xFFF0F9FF)
    val Bordure = Color(0xFFD6EAF5)
    val Texte = Color(0xFF0C1F2E)
    val TexteSecondaire = Color(0xFF46606F) // contraste suffisant sur blanc et sur le fond gris
}

private val couleurs = lightColorScheme(
    primary = CouleursApp.Bleu,
    onPrimary = Color.White,
    primaryContainer = CouleursApp.BleuClair,
    onPrimaryContainer = Color(0xFF075985),
    secondaryContainer = CouleursApp.BleuClair,
    onSecondaryContainer = Color(0xFF075985),
    tertiary = CouleursApp.Gain,
    background = CouleursApp.Fond,
    onBackground = CouleursApp.Texte,
    surface = Color.White,
    onSurface = CouleursApp.Texte,
    surfaceVariant = Color(0xFFE0F2FE),
    onSurfaceVariant = CouleursApp.TexteSecondaire,
    surfaceContainer = Color.White,
    outline = Color(0xFFB9D6E8),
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
    medium = RoundedCornerShape(20.dp), // cartes arrondies de la palette Arctique
    large = RoundedCornerShape(18.dp),
)

/** Thème « Arctique » : fond bleu très clair, cartes blanches bordées, barre du haut bleu glacier. */
@Composable
fun ClimatSolaireTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = couleurs,
        typography = typographie,
        shapes = formes,
        content = content,
    )
}
