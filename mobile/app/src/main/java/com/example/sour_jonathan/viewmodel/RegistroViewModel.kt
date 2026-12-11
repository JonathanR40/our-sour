package com.example.sour_jonathan.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sour_jonathan.database.AppDatabase
import com.example.sour_jonathan.remote.ErrorApi
import com.example.sour_jonathan.repository.SesionRepository
import com.example.sour_jonathan.repository.UsuarioRepository
import com.example.sour_jonathan.util.Validaciones
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RegistroViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: UsuarioRepository
    private val sesionRepository: SesionRepository

    // Una variable por cada caja de texto
    var rut by mutableStateOf("")
    var nombre by mutableStateOf("")
    var mail by mutableStateOf("")
    var pass by mutableStateOf("")
    var mensajeError by mutableStateOf("")
    var cargando by mutableStateOf(false)

    private val _registroCorrecto = MutableStateFlow(false)
    val registroCorrecto: StateFlow<Boolean> = _registroCorrecto.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = UsuarioRepository()
        sesionRepository = SesionRepository(db.sesionDao())
    }

    fun cambiarRut(r: String) {
        rut = r
    }

    fun cambiarNombre(n: String) {
        nombre = n
    }

    fun cambiarMail(m: String) {
        mail = m
    }

    fun cambiarPass(p: String) {
        pass = p
    }

    // Revisa los datos ANTES de enviarlos (el backend los vuelve a validar con @Valid)
    private fun validar(): Boolean {
        mensajeError = when {
            !Validaciones.rutValido(rut) -> "RUT inválido (ej: 12.345.678-5)"
            nombre.trim().length < 3 -> "Ingresa tu nombre completo"
            !Validaciones.correoValido(mail) -> "Correo inválido"
            pass.length < 4 -> "La contraseña debe tener al menos 4 caracteres"
            else -> ""
        }
        return mensajeError == ""
    }

    fun usuarioAlmacenar() {
        if (!validar()) return
        cargando = true

        viewModelScope.launch {
            try {
                // POST api/auth/registro: el backend cifra la clave con BCrypt y la guarda en MySQL
                val respuesta = repository.usuarioAlmacenar(
                    Validaciones.formatearRut(rut), nombre.trim(), mail.trim().lowercase(), pass
                )
                println("JR: usuario almacenado")

                // Dejamos la sesión iniciada con el usuario recién creado (marquita + token)
                sesionRepository.sesionGuardar(respuesta.usuario.id, respuesta.usuario.rol, respuesta.token)
                _registroCorrecto.value = true
            } catch (e: Exception) {
                // 409 -> "Ya existe una cuenta con ese correo"
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error al almacenar usuario ${e.message}")
            } finally {
                cargando = false
            }
        }
    }
}
