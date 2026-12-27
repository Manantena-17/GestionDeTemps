package com.example.projetmi.navigation

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.projetmi.ui.theme.home.HomeScreen
import com.example.projetmi.ui.theme.planning.PlanningScreen
import com.example.projetmi.ui.theme.subjects.SubjectsScreen
import com.example.projetmi.ui.theme.tasks.TasksScreen

// Configure les écrans et la barre de navigation de l'application.
@Composable
fun AppNavigation() {
    // Gère les déplacements entre les écrans.
    val navController = rememberNavController()

    // Route de l'écran affiché, pour sélectionner le bon onglet.
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    Scaffold(
        bottomBar = {
            BottomNavigationBar(
                currentRoute = currentRoute,
                onNavigate = { route ->
                    navController.navigate(route) {
                        // Évite d'empiler les écrans et garde leur état.
                        popUpTo(navController.graph.findStartDestination().id) {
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
            composable(Screen.Home.route) { HomeScreen() }
            composable(Screen.Subjects.route) { SubjectsScreen() }
            composable(Screen.Tasks.route) { TasksScreen() }
            composable(Screen.Planning.route) { PlanningScreen() }
        }
    }
}