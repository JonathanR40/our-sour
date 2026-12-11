package com.example.sour_jonathan.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import com.example.sour_jonathan.ui.components.BarraInferior

// Funciones de ayuda para navegar (responsabilidad del package navigation)

// Cambia de pestaña sin ir acumulando pantallas en el historial
fun irA(navController: NavController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(navController.graph.id)
        launchSingleTop = true
    }
}

// Borra todo el historial y abre la ruta (al iniciar o cerrar sesión).
// Así el botón "atrás" no vuelve al login.
fun irYLimpiar(navController: NavController, ruta: String) {
    navController.navigate(ruta) {
        popUpTo(navController.graph.id) { inclusive = true }
    }
}

// Barra inferior de Registro / Ingresar
@Composable
fun BarraAcceso(navController: NavController, seleccionada: String) {
    BarraInferior(
        opciones = listOf("Registro", "Ingresar"),
        seleccionada = seleccionada,
        alPresionar = { opcion ->
            if (opcion == "Registro") irA(navController, Routes.Registro)
            else irA(navController, Routes.Login)
        }
    )
}

// Barra inferior del cliente: Recetas / Ingredientes / Carrito / Perfil
@Composable
fun BarraCliente(navController: NavController, seleccionada: String) {
    BarraInferior(
        opciones = listOf("Recetas", "Ingredientes", "Carrito", "Perfil"),
        seleccionada = seleccionada,
        alPresionar = { opcion ->
            when (opcion) {
                "Recetas" -> irA(navController, Routes.Recetas)
                "Ingredientes" -> irA(navController, Routes.Ingredientes)
                "Carrito" -> irA(navController, Routes.Carrito)
                "Perfil" -> irA(navController, Routes.Perfil)
            }
        }
    )
}

// Barra inferior del administrador: Catálogo / Cerrar sesión
@Composable
fun BarraAdmin(navController: NavController, onCerrarSesion: () -> Unit) {
    BarraInferior(
        opciones = listOf("Catálogo", "Cerrar sesión"),
        seleccionada = "Catálogo",
        alPresionar = { opcion ->
            if (opcion == "Catálogo") irA(navController, Routes.Catalogo)
            else onCerrarSesion()
        }
    )
}
