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
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// AndroidViewModel: necesita "application" para abrir la base de datos local (Room)
class LoginViewmodel(application: Application) : AndroidViewModel(application) {

    private val repository: UsuarioRepository
    private val sesionRepository: SesionRepository

    var mail by mutableStateOf("")
    var pass by mutableStateOf("")
    var mensajeError by mutableStateOf("")
    var cargando by mutableStateOf(false)

    // _loginCorrecto (privada): solo el ViewModel la modifica
    // loginCorrecto (pública): la pantalla la observa para saber si debe navegar
    private val _loginCorrecto = MutableStateFlow(false)
    val loginCorrecto: StateFlow<Boolean> = _loginCorrecto.asStateFlow()

    // true si quien entró es administrador (va al Catálogo en vez de Recetas)
    private val _esAdmin = MutableStateFlow(false)
    val esAdmin: StateFlow<Boolean> = _esAdmin.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = UsuarioRepository()                       // usa RetrofitClient.api (backend)
        sesionRepository = SesionRepository(db.sesionDao())    // usa Room

        viewModelScope.launch {
            try {
                // ¿Existe la marquita de sesión en Room? Si existe, entramos directo (con su token)
                val sesion = sesionRepository.sesionObtener()
                if (sesion != null) {
                    _esAdmin.value = sesion.rol == "admin"
                    _loginCorrecto.value = true
                }
            } catch (e: Exception) {
                println("JR: error al iniciar ${e.message}")
            }
        }
    }

    fun cambiarMail(nuevoMail: String) {
        mail = nuevoMail
    }

    fun cambiarPass(nuevaPass: String) {
        pass = nuevaPass
    }

    fun login() {
        if (mail.isBlank() || pass.isBlank()) {
            mensajeError = "Ingresa tu correo y contraseña"
            return
        }
        mensajeError = ""
        cargando = true
        // viewModelScope.launch: corrutina. La petición HTTP se hace sin congelar la pantalla
        viewModelScope.launch {
            try {
                // 1. El backend revisa la clave con BCrypt y entrega el token JWT
                val respuesta = repository.usuarioLogin(mail.trim().lowercase(), pass)
                // 2. Guardamos la marquita + token en Room para no pedir login la próxima vez
                sesionRepository.sesionGuardar(respuesta.usuario.id, respuesta.usuario.rol, respuesta.token)
                _esAdmin.value = respuesta.usuario.rol == "admin"
                _loginCorrecto.value = true
                println("JR: login OK")
            } catch (e: Exception) {
                // 401 -> "Correo o contraseña incorrectos" | sin backend -> "No se pudo conectar..."
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error login ${e.message}")
            } finally {
                cargando = false
            }
        }
    }
}
