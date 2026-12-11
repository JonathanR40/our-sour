package com.example.sour_jonathan.util

import com.example.sour_jonathan.model.Receta

// Resultado de comparar una receta con los ingredientes del usuario
data class RecetaCompatible(
    val receta: Receta,
    val coinciden: Int, // cuántos ingredientes de la receta tiene el usuario
    val total: Int      // cuántos ingredientes necesita la receta
) {
    fun esCompleta(): Boolean = coinciden == total
}

object Compatibilidad {

    // Devuelve solo las recetas donde el usuario tiene al menos un ingrediente.
    // Primero las 100% compatibles.
    fun calcular(recetas: List<Receta>, misIngredientes: List<Int>): List<RecetaCompatible> {
        val resultado = mutableListOf<RecetaCompatible>()
        for (receta in recetas) {
            val necesarios = receta.listaIngredientes()
            val coinciden = necesarios.count { it in misIngredientes }
            if (coinciden > 0) {
                resultado.add(RecetaCompatible(receta, coinciden, necesarios.size))
            }
        }
        return resultado.sortedByDescending { it.esCompleta() }
    }
}
