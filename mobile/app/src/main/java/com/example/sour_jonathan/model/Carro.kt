package com.example.sour_jonathan.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Cada fila es un producto dentro del carrito de un usuario.
// Guardamos nombre y precio para mostrarlos sin volver a buscar el producto.
@Entity(tableName = "carro")
data class Carro(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val usuarioId: Int,
    val productoId: Int,
    val nombre: String,
    val precio: Int,
    val cantidad: Int
)
