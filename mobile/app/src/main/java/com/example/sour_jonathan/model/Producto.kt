package com.example.sour_jonathan.model

// Producto del catálogo. Viene de MySQL a través de la API (GET /api/productos).
data class Producto(
    val id: Int = 0,
    val nombre: String,
    val descripcion: String,
    val precio: Int, // pesos chilenos, sin decimales
    val stock: Int
)
