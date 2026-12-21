
package com.example.projetmi.navigation

import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Book
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange

// Représente les informations nécessaires pour chaque onglet.
data class BottomNavItem(
    val screen: Screen,
    val label: String,
    val icon: ImageVector
)

// Affiche la barre de navigation inférieure.
@Composable
fun BottomNavigationBar(
    currentRoute: String?,
    onNavigate: (String) -> Unit
) {

    // Définit les quatre onglets de l'application.
    val items = listOf(
        BottomNavItem(Screen.Home, "Accueil", Icons.Default.Home),
        BottomNavItem(Screen.Subjects, "Matières", Icons.Default.Book),
        BottomNavItem(Screen.Tasks, "Tâches", Icons.Default.CheckCircle),
        BottomNavItem(Screen.Planning, "Planning", Icons.Default.DateRange)
    )

    // Affiche les destinations dans la barre inférieure.
    NavigationBar {

        items.forEach { item ->

            // Vérifie si l'onglet correspond à l'écran actuel.
            val selected = currentRoute == item.screen.route

            NavigationBarItem(
                selected = selected,
                onClick = {
                    onNavigate(item.screen.route)
                },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label
                    )
                },
                label = {
                    Text(item.label)
                }
            )
        }
    }
}
