package com.example.sour_jonathan.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sour_jonathan.view.CarritoScreen
import com.example.sour_jonathan.view.CatalogoScreen
import com.example.sour_jonathan.view.EditarProductoScreen
import com.example.sour_jonathan.view.IngredientesScreen
import com.example.sour_jonathan.view.LoginScreen
import com.example.sour_jonathan.view.PedidoScreen
import com.example.sour_jonathan.view.PerfilScreen
import com.example.sour_jonathan.view.RecetasScreen
import com.example.sour_jonathan.view.RegistroScreen

@Composable
fun AppNavigation() {
    // rememberNavController: recuerda la navegación (de dónde vengo y a dónde voy)
    val navController = rememberNavController()

    // NavHost: une cada ruta con su pantalla. Parte en el login;
    // si existe la marquita de sesión, el login navega solo al home.
    NavHost(
        navController = navController,
        startDestination = Routes.Login
    ) {
        // Acceso
        composable(Routes.Login) { LoginScreen(navController) }
        composable(Routes.Registro) { RegistroScreen(navController) }

        // Cliente
        composable(Routes.Ingredientes) { IngredientesScreen(navController) }
        composable(Routes.Recetas) { RecetasScreen(navController) }
        composable(Routes.Carrito) { CarritoScreen(navController) }
        composable(Routes.Pedido) { PedidoScreen(navController) }
        composable(Routes.Perfil) { PerfilScreen(navController) }

        // Administrador
        composable(Routes.Catalogo) { CatalogoScreen(navController) }
        composable(
            route = Routes.EditarProducto,
            arguments = listOf(navArgument("productoId") { type = NavType.IntType })
        ) { backStackEntry ->
            // Leemos el parámetro {productoId} de la ruta
            val productoId = backStackEntry.arguments?.getInt("productoId") ?: 0
            EditarProductoScreen(navController, productoId)
        }
    }
}
