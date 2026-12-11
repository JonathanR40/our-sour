package com.example.sour_jonathan.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Ingredientes que cada usuario tiene en su casa ("Mis ingredientes")
@Entity(tableName = "usuario_ingrediente")
data class UsuarioIngrediente(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val usuarioId: Int,
    val ingredienteId: Int
)
