package com.example.sour_jonathan.repository

import com.example.sour_jonathan.model.Usuario
import com.example.sour_jonathan.remote.AuthResponse
import com.example.sour_jonathan.remote.LoginRequest
import com.example.sour_jonathan.remote.OurSourApi
import com.example.sour_jonathan.remote.RegistroRequest
import com.example.sour_jonathan.remote.RetrofitClient

// Repository: intermediario entre el ViewModel y la fuente de datos.
// Igual que el ejemplo del profesor: recibe la API en el constructor (por defecto RetrofitClient.api).
// Los usuarios viven en MySQL: aquí no hay DAO, todo va al backend.
class UsuarioRepository(private val api: OurSourApi = RetrofitClient.api) {

    // POST api/auth/login -> token + usuario. Si la clave es incorrecta, el backend responde 401
    suspend fun usuarioLogin(mail: String, pass: String): AuthResponse {
        return api.login(LoginRequest(mail, pass))
    }

    // POST api/auth/registro -> 201 + token + usuario. Correo repetido: 409
    suspend fun usuarioAlmacenar(rut: String, nombre: String, mail: String, pass: String): AuthResponse {
        return api.registro(RegistroRequest(rut, nombre, mail, pass))
    }

    // GET api/usuarios/me (con token)
    suspend fun usuarioObtenerInfo(): Usuario {
        return api.perfil().aModelo()
    }
}
