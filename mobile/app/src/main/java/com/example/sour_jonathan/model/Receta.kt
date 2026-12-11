package com.example.sour_jonathan.model

// Receta. Viene de MySQL a través de la API (GET /api/recetas).
data class Receta(
    val id: Int = 0,
    val titulo: String,
    val descripcion: String,     // "Pisco · Limón · Jarabe Our Sour"
    val pasos: String,           // un paso por línea
    val productoId: Int,         // producto Our Sour que usa la receta
    val ingredienteIds: String   // ids separados por coma, ej: "1,4"
) {
    // Convierte "60 ml Pisco\n30 ml limón" en una lista de pasos
    fun listaPasos(): List<String> = pasos.split("\n")

    // Convierte "1,4" en la lista [1, 4] (ignora espacios o comas sobrantes)
    fun listaIngredientes(): List<Int> = ingredienteIds.split(",").mapNotNull { it.trim().toIntOrNull() }
}
