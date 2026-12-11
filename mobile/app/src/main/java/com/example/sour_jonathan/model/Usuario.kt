package com.example.sour_jonathan.model

// Usuario de la app. Ya NO es una tabla de Room: los usuarios viven en MySQL (backend).
// La app recibe estos datos desde la API (remote/ApiDto.kt -> UsuarioDto).
// La contraseña nunca llega a la app: se valida en el backend con BCrypt.
data class Usuario(
    val id: Int = 0,
    val rut: String,
    val nombre: String,
    val mail: String,
    val rol: String // "cliente" o "admin"
)
