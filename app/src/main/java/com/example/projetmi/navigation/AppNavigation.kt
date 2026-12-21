
package com.example.projetmi.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
// Configure les écrans et la barre de navigation de l'application.
@Composable
fun AppNavigation() {

    // Crée le contrôleur qui gère les déplacements entre les écrans.
    val navController = rememberNavController()

    // Observe la destination actuellement affichée.
    val navBackStackEntry = navController.currentBackStackEntryAsState()

    // Récupère la route de l'écran actuel.
    val currentRoute = navBackStackEntry.value?.destination?.route

    // Organise le contenu principal et la barre de navigation.
    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { route ->

                    // Change d'écran sans empiler plusieurs fois la même destination.
                    navController.navigate(route) {
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            )
        }
    ) { innerPadding ->

        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {

            // Écran d'accueil.
            composable(Screen.Home.route) {
                PlaceholderScreen("Tableau de bord")
            }

            // Écran des matières.
            composable(Screen.Subjects.route) {
                PlaceholderScreen("Gestion des matières")
            }

            // Écran des tâches.
            composable(Screen.Tasks.route) {
                PlaceholderScreen("Gestion des tâches")
            }

            // Écran du planning.
            composable(Screen.Planning.route) {
                PlaceholderScreen("Planning des études")
            }
        }
    }
}

// Affiche temporairement le titre de chaque écran.
@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}
