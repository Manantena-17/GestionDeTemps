
package com.example.projetmi.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.projetmi.ui.theme.home.HomeScreen
import com.example.projetmi.ui.theme.subjects.SubjectsScreen
import com.example.projetmi.ui.theme.tasks.TasksScreen
import com.example.projetmi.ui.theme.planning.PlanningScreen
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

                    // Évite d'empiler plusieurs fois la même destination.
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

            // Écran réel du tableau de bord.
            composable(Screen.Home.route) {
                HomeScreen()
            }

            // Écran réel de gestion des matières.
            composable(Screen.Subjects.route) {
                SubjectsScreen()
            }

            // Écran temporaire de gestion des tâches.
            composable(Screen.Tasks.route) {
                TasksScreen()

            }

            // Écran temporaire du planning.
            composable(Screen.Planning.route) {
                PlanningScreen()
            }
        }
    }
}

// Affiche temporairement le titre des écrans non encore développés.
@Composable
private fun PlaceholderScreen(title: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = title)
    }
}
