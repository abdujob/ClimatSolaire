package fr.climatsolaire.ui

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteScaffold
import androidx.compose.material3.adaptive.navigationsuite.NavigationSuiteType
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import fr.climatsolaire.ui.favoris.FavorisScreen
import fr.climatsolaire.ui.lieu.ChoixLieuScreen
import fr.climatsolaire.ui.q1.RechauffementScreen
import fr.climatsolaire.ui.q2.ProductionScreen
import fr.climatsolaire.ui.q3.AmortissementScreen
import fr.climatsolaire.ui.q4.FeuxScreen
import fr.climatsolaire.ui.theme.CouleursApp
import kotlinx.coroutines.launch

/** Les 4 onglets de la barre de navigation du bas. */
private data class Onglet(val route: String, val titre: String, val icone: ImageVector)

private val ONGLETS = listOf(
    Onglet("q1", "Climat", Icons.Filled.DateRange),
    Onglet("q2", "Solaire", Icons.Filled.Star),
    Onglet("q3", "Rentabilité", Icons.Filled.ShoppingCart),
    Onglet("q4", "Feux", Icons.Filled.Warning),
)

/**
 * Structure de l'application :
 *  - un menu latéral (hamburger) : choisir un lieu, gérer les favoris, accès rapide aux favoris ;
 *  - une barre du haut : le lieu choisi + bouton favori + bouton recherche ;
 *  - une barre de navigation en bas vers les 4 questions, sur téléphone comme sur tablette.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val vmLieu: LieuViewModel = viewModel() // partagé par tous les écrans

    val lieu by vmLieu.lieu.collectAsState()
    val favoris by vmLieu.favoris.collectAsState()

    val tiroir = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val entree by nav.currentBackStackEntryAsState()
    val routeActuelle = entree?.destination?.route

    fun aller(route: String) {
        scope.launch { tiroir.close() }
        allerVers(nav, route)
    }

    ModalNavigationDrawer(
        drawerState = tiroir,
        drawerContent = {
            ModalDrawerSheet {
                Text("Climat & Solaire", Modifier.padding(16.dp), style = MaterialTheme.typography.titleLarge)
                NavigationDrawerItem(
                    label = { Text("Choisir un lieu") },
                    icon = { Icon(Icons.Filled.Search, contentDescription = null) },
                    selected = routeActuelle == "lieu",
                    onClick = { aller("lieu") },
                )
                NavigationDrawerItem(
                    label = { Text("Gérer mes favoris") },
                    icon = { Icon(Icons.Filled.Favorite, contentDescription = null) },
                    selected = routeActuelle == "favoris",
                    onClick = { aller("favoris") },
                )
                HorizontalDivider()
                Text("Favoris", Modifier.padding(16.dp), style = MaterialTheme.typography.titleSmall)
                favoris.forEach { favori ->
                    NavigationDrawerItem(
                        label = { Text(favori.nom) },
                        icon = { Icon(Icons.Filled.Place, contentDescription = null) },
                        selected = favori == lieu,
                        onClick = {
                            vmLieu.choisir(favori)
                            scope.launch { tiroir.close() }
                        },
                    )
                }
            }
        },
    ) {
        NavigationSuiteScaffold(
            // Toujours la barre en bas (même sur tablette), comme demandé dans le sujet et sur la maquette
            layoutType = NavigationSuiteType.NavigationBar,
            navigationSuiteItems = {
                ONGLETS.forEach { onglet ->
                    item(
                        selected = routeActuelle == onglet.route,
                        onClick = { allerVers(nav, onglet.route) },
                        icon = { Icon(onglet.icone, contentDescription = onglet.titre) },
                        label = { Text(onglet.titre) },
                    )
                }
            },
        ) {
            Scaffold(
                containerColor = MaterialTheme.colorScheme.background,
                topBar = {
                    TopAppBar(
                        title = {
                            // Deux lignes, comme la maquette : « Lieu choisi » puis le nom en gras
                            Column {
                                Text(
                                    "Lieu choisi",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                                Text(
                                    lieu?.nom ?: "Aucun lieu choisi",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                        navigationIcon = {
                            IconButton(onClick = { scope.launch { tiroir.open() } }) {
                                Icon(Icons.Filled.Menu, contentDescription = "Menu")
                            }
                        },
                        actions = {
                            val l = lieu
                            if (l != null) {
                                IconButton(onClick = { vmLieu.basculerFavori(l) }) {
                                    Icon(
                                        if (l in favoris) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                        contentDescription = "Favori",
                                        tint = CouleursApp.Chaleur,
                                    )
                                }
                            }
                            IconButton(onClick = { allerVers(nav, "lieu") }) {
                                Icon(Icons.Filled.Search, contentDescription = "Choisir un lieu")
                            }
                        },
                    )
                },
            ) { padding ->
                val choisirLieu = { allerVers(nav, "lieu") }
                val retourQuestions = { allerVers(nav, "q1") }

                NavHost(nav, startDestination = "q1", modifier = Modifier.padding(padding)) {
                    composable("q1") { AvecLieu(lieu, choisirLieu) { RechauffementScreen(it) } }
                    composable("q2") { AvecLieu(lieu, choisirLieu) { ProductionScreen(it) } }
                    composable("q3") { AvecLieu(lieu, choisirLieu) { AmortissementScreen(it) } }
                    composable("q4") { AvecLieu(lieu, choisirLieu) { FeuxScreen(it) } }
                    composable("lieu") { ChoixLieuScreen(vmLieu, onLieuChoisi = retourQuestions) }
                    composable("favoris") { FavorisScreen(vmLieu, onLieuChoisi = retourQuestions) }
                }
            }
        }
    }
}

/** Change d'écran sans empiler 50 fois le même écran (comportement classique d'une barre d'onglets). */
private fun allerVers(nav: NavHostController, route: String) {
    nav.navigate(route) {
        popUpTo(nav.graph.startDestinationId) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}
