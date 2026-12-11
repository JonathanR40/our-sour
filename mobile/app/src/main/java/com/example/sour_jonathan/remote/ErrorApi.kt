package com.example.sour_jonathan.remote

import com.google.gson.Gson
import retrofit2.HttpException
import java.io.IOException

// Convierte cualquier error de una llamada al backend en un texto para mostrar en pantalla.
// Mismo criterio del ejemplo del profesor:
//   HttpException = el servidor SÍ respondió, pero con un código de error (400, 401, 404, 409...)
//   IOException   = no hubo respuesta: backend apagado, IP equivocada o sin red
object ErrorApi {

    const val SIN_CONEXION = "No se pudo conectar con el servidor"

    fun mensaje(e: Exception): String = when (e) {
        is HttpException -> leerMensaje(e) ?: when (e.code()) {
            400 -> "Datos inválidos"
            401 -> "Tu sesión expiró, vuelve a iniciar sesión"
            403 -> "No tienes permiso para esta acción"
            404 -> "No se encontró lo que buscas"
            409 -> "No se pudo guardar"
            else -> "Error del servidor (${e.code()})"
        }
        is IOException -> SIN_CONEXION
        else -> e.message ?: "Ocurrió un error inesperado"
    }

    // ¿El error es "no encontrado"? (lo usa el lector QR)
    fun esNoEncontrado(e: Exception): Boolean = e is HttpException && e.code() == 404

    // El backend envía {"estado":409,"mensaje":"Stock insuficiente de ..."}: si viene, se muestra ese texto
    private fun leerMensaje(e: HttpException): String? {
        return try {
            val cuerpo = e.response()?.errorBody()?.string() ?: return null
            val error = Gson().fromJson(cuerpo, ErrorResponse::class.java)
            error?.campos?.values?.firstOrNull() ?: error?.mensaje
        } catch (ex: Exception) {
            null
        }
    }
}
