
package com.example.projetmi.navigation

// Définit les différents écrans accessibles dans l'application.
sealed class Screen(val route: String) {

    // Écran principal avec le tableau de bord.
    data object Home : Screen("home")

    // Écran de gestion des matières.
    data object Subjects : Screen("subjects")

    // Écran de gestion des tâches.
    data object Tasks : Screen("tasks")

    // Écran de planification des études.
    data object Planning : Screen("planning")
}
