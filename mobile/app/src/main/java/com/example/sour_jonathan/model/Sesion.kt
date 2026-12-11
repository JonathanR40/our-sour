package com.example.sour_jonathan.model

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// TABLA DE ROOM. La "marquita" de sesión: si existe un registro, el usuario sigue logueado.
// Siempre usamos id = 1 porque solo puede haber una sesión abierta.
// token: el JWT que entrega el backend al iniciar sesión. Se envía en cada petición.
@Entity(tableName = "sesion")
data class Sesion(
    @PrimaryKey
    val id: Int = 1,
    val usuarioId: Int,
    val rol: String,
    val token: String
)
