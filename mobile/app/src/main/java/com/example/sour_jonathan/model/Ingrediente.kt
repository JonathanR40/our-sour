package com.example.sour_jonathan.model

// Ingrediente del catálogo. Viene de MySQL a través de la API (GET /api/ingredientes).
data class Ingrediente(
    val id: Int = 0,
    val nombre: String,
    val categoria: String // "Destilados", "Licores", "Frutas / Jugos" u "Otros"
)
