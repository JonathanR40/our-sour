package com.example.sour_jonathan.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Tema de la app armado SOLO con los colores de Color.kt (+ blanco de fondo)
// Corrección: antes el fondo era casi negro, el "error" era verde oscuro
// y había texto blanco sobre lima (no se leía).
private val Sour_JonathanColorScheme: ColorScheme
    get() = lightColorScheme(
        primary = Green40,
        onPrimary = Color.White,

        secondary = GreenGrey40,
        onSecondary = Color.White,

        background = Color.White,
        onBackground = GreenGrey40,

        surface = Color.White,
        onSurface = GreenGrey40,

        error = GoldAccent,
        onError = GreenGrey40,

        tertiary = Lime40,
        onTertiary = GreenGrey40,

        primaryContainer = Green80,
        onPrimaryContainer = GreenGrey40,

        secondaryContainer = GreenGrey80,
        onSecondaryContainer = Green40,

        outline = Green80
    )

@Composable
fun Sour_JonathanTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = Sour_JonathanColorScheme,
        typography = Typography,
        content = content
    )
}
