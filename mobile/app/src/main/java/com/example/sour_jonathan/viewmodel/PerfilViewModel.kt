package com.example.sour_jonathan.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sour_jonathan.database.AppDatabase
import com.example.sour_jonathan.remote.ErrorApi
import com.example.sour_jonathan.model.Pedido
import com.example.sour_jonathan.model.Usuario
import com.example.sour_jonathan.repository.PedidoRepository
import com.example.sour_jonathan.repository.SesionRepository
import com.example.sour_jonathan.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PerfilViewModel(application: Application) : AndroidViewModel(application) {

    private val usuarioRepository: UsuarioRepository
    private val pedidoRepository: PedidoRepository
    private val sesionRepository: SesionRepository

    var usuario by mutableStateOf<Usuario?>(null)
    var mensajeError by mutableStateOf("")

    private val _pedidos = MutableStateFlow<List<Pedido>>(emptyList())
    val pedidos: StateFlow<List<Pedido>> = _pedidos.asStateFlow()

    private val _sesionCerrada = MutableStateFlow(false)
    val sesionCerrada: StateFlow<Boolean> = _sesionCerrada.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        usuarioRepository = UsuarioRepository()
        pedidoRepository = PedidoRepository()
        sesionRepository = SesionRepository(db.sesionDao())

        viewModelScope.launch {
            try {
                sesionRepository.sesionObtener()
                // El backend sabe quién es por el token: no hace falta enviar el id
                usuario = usuarioRepository.usuarioObtenerInfo()                 // GET api/usuarios/me
                _pedidos.value = pedidoRepository.pedidoListar().map { it.aModelo() }  // GET api/pedidos/mis-pedidos
            } catch (e: Exception) {
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error al cargar perfil ${e.message}")
            }
        }
    }

    // Cerrar sesión = borrar la marquita (y el token) de Room
    fun cerrarSesion() {
        viewModelScope.launch {
            sesionRepository.sesionCerrar()
            _sesionCerrada.value = true
        }
    }
}
