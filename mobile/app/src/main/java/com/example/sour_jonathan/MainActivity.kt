package com.example.sour_jonathan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.sour_jonathan.navigation.AppNavigation
import com.example.sour_jonathan.ui.theme.Sour_JonathanTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Íconos de la barra de estado en blanco, porque la cabecera es verde oscuro
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        setContent {
            Sour_JonathanTheme {
                // Toda la app (todas las pantallas) está dentro de AppNavigation
                AppNavigation()
            }
        }
    }
}
