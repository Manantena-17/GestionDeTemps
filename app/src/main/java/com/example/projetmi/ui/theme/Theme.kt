package com.example.projetmi.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = Bleu,
    primaryContainer = BleuClair,
    secondary = BleuGris,
    secondaryContainer = BleuGrisClair,
    tertiary = Vert,
    background = Fond,
    surface = Fond,
    surfaceContainer = Barre,
    surfaceContainerHigh = Barre,
    surfaceContainerHighest = Carte
)

private val DarkColorScheme = darkColorScheme(
    primary = BleuNuit,
    primaryContainer = BleuFonce,
    secondary = GrisNuit,
    secondaryContainer = GrisFonce,
    tertiary = VertNuit,
    background = FondNuit,
    surface = FondNuit,
    surfaceContainer = BarreNuit,
    surfaceContainerHigh = BarreNuit,
    surfaceContainerHighest = CarteNuit
)

@Composable
fun ProjetMiTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Désactivé : l'application garde ses propres couleurs.
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}