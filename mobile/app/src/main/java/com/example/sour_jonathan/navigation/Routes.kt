package com.example.sour_jonathan.navigation

// Todas las rutas válidas de la app en un solo lugar
object Routes {
    // Acceso
    const val Login = "login"
    const val Registro = "registro"

    // Cliente
    const val Ingredientes = "ingredientes"
    const val Recetas = "recetas"
    const val Carrito = "carrito"
    const val Pedido = "pedido"
    const val Perfil = "perfil"

    // Administrador
    const val Catalogo = "catalogo"
    // {productoId} es un parámetro: 0 = producto nuevo
    const val EditarProducto = "editar_producto/{productoId}"

    fun editarProducto(productoId: Int): String = "editar_producto/$productoId"
}
