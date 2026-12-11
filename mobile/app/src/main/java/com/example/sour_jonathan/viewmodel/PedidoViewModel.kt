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
import com.example.sour_jonathan.model.PedidoDetalle
import com.example.sour_jonathan.repository.PedidoRepository
import com.example.sour_jonathan.repository.SesionRepository
import kotlinx.coroutines.launch

// Muestra el último pedido del usuario (pantalla "Pedido confirmado"), traído del backend
class PedidoViewModel(application: Application) : AndroidViewModel(application) {

    private val pedidoRepository: PedidoRepository
    private val sesionRepository: SesionRepository

    var pedido by mutableStateOf<Pedido?>(null)
    var detalles by mutableStateOf(listOf<PedidoDetalle>())
    var mensajeError by mutableStateOf("")

    init {
        val db = AppDatabase.getDatabase(application)
        pedidoRepository = PedidoRepository()
        sesionRepository = SesionRepository(db.sesionDao())

        viewModelScope.launch {
            try {
                sesionRepository.sesionObtener()
                val ultimo = pedidoRepository.pedidoUltimo()     // GET api/pedidos/mis-pedidos
                pedido = ultimo?.aModelo()
                detalles = ultimo?.detallesModelo() ?: emptyList()
            } catch (e: Exception) {
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error al cargar pedido ${e.message}")
            }
        }
    }
}
