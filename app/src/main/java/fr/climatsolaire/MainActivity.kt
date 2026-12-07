package fr.climatsolaire

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import fr.climatsolaire.ui.AppNavigation
import fr.climatsolaire.ui.theme.ClimatSolaireTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ClimatSolaireTheme {
                AppNavigation()
            }
        }
    }
}
