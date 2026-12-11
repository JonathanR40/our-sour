package com.example.sour_jonathan.repository

import com.example.sour_jonathan.dao.SesionDao
import com.example.sour_jonathan.model.Sesion
import com.example.sour_jonathan.remote.RetrofitClient

// Sesión en ROOM: la marquita + el token JWT
class SesionRepository(private val sesionDao: SesionDao) {

    // Guarda la marquita (primero borra la anterior por si existía) y deja listo el token
    suspend fun sesionGuardar(usuarioId: Int, rol: String, token: String) {
        sesionDao.sesionBorrar()
        sesionDao.sesionGuardar(Sesion(1, usuarioId, rol, token))
        RetrofitClient.token = token
    }

    // Cada vez que se lee la sesión, el token pasa a Retrofit.
    // Así, aunque la app se cierre y se vuelva a abrir, las peticiones siguen llevando el token.
    suspend fun sesionObtener(): Sesion? {
        val sesion = sesionDao.sesionObtener()
        RetrofitClient.token = sesion?.token ?: ""
        return sesion
    }

    suspend fun sesionCerrar() {
        sesionDao.sesionBorrar()
        RetrofitClient.token = ""
    }
}
