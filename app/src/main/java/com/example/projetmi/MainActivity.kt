
package com.example.projetmi

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.projetmi.navigation.AppNavigation
import dagger.hilt.android.AndroidEntryPoint

// Point d'entrée principal de l'application Android.
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    // Initialise l'interface lorsque l'activité est créée.
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            MaterialTheme {
                Surface {
                    AppNavigation()
                }
            }
        }
    }
}
