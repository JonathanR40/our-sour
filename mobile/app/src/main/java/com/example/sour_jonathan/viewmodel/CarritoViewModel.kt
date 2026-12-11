package com.example.sour_jonathan.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sour_jonathan.database.AppDatabase
import com.example.sour_jonathan.remote.ErrorApi
import com.example.sour_jonathan.model.Carro
import com.example.sour_jonathan.repository.CarroRepository
import com.example.sour_jonathan.repository.PedidoRepository
import com.example.sour_jonathan.repository.ProductoRepository
import com.example.sour_jonathan.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CarritoViewModel(application: Application) : AndroidViewModel(application) {

    private val carroRepository: CarroRepository
    private val productoRepository: ProductoRepository
    private val pedidoRepository: PedidoRepository
    private val sesionRepository: SesionRepository
    private var usuarioId = 0

    // El carrito sale de Room como Flow: la lista se actualiza sola al sumar o restar
    private val _items = MutableStateFlow<List<Carro>>(emptyList())
    val items: StateFlow<List<Carro>> = _items.asStateFlow()

    private val _pedidoConfirmado = MutableStateFlow(false)
    val pedidoConfirmado: StateFlow<Boolean> = _pedidoConfirmado.asStateFlow()

    var mensajeError by mutableStateOf("")
    var cargando by mutableStateOf(false)

    init {
        val db = AppDatabase.getDatabase(application)
        carroRepository = CarroRepository(db.carroDao())     // Room
        productoRepository = ProductoRepository()            // API
        pedidoRepository = PedidoRepository()                // API
        sesionRepository = SesionRepository(db.sesionDao())  // Room

        viewModelScope.launch {
            try {
                val sesion = sesionRepository.sesionObtener()
                usuarioId = sesion?.usuarioId ?: 0
                carroRepository.carroListar(usuarioId).collect { lista ->
                    _items.value = lista
                }
            } catch (e: Exception) {
                println("JR: error al cargar carrito ${e.message}")
            }
        }
    }

    // Suma de precio x cantidad de todos los productos
    fun total(): Int {
        return _items.value.sumOf { it.precio * it.cantidad }
    }

    // Antes de sumar, se pregunta al backend el stock actual del producto
    fun sumar(item: Carro) {
        viewModelScope.launch {
            try {
                val producto = productoRepository.productoObtener(item.productoId)
                if (item.cantidad < producto.stock) {
                    carroRepository.carroActualizar(item.copy(cantidad = item.cantidad + 1))
                    mensajeError = ""
                } else {
                    mensajeError = "No hay más stock de ${item.nombre}"
                }
            } catch (e: Exception) {
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }

    fun restar(item: Carro) {
        viewModelScope.launch {
            if (item.cantidad > 1) {
                carroRepository.carroActualizar(item.copy(cantidad = item.cantidad - 1))
            } else {
                carroRepository.carroEliminar(item)
            }
            mensajeError = ""
        }
    }

    fun confirmarPedido() {
        val lista = _items.value
        if (lista.isEmpty()) {
            mensajeError = "Tu carrito está vacío"
            return
        }
        if (cargando) return
        cargando = true

        viewModelScope.launch {
            try {
                sesionRepository.sesionObtener()     // el token viaja en la petición
                // 1. Se envía el carrito al backend. El backend revisa el stock, guarda el pedido
                //    y su detalle en MySQL y descuenta el stock (todo o nada: @Transactional)
                val pedido = pedidoRepository.pedidoAlmacenar(lista)

                // 2. Si el backend respondió OK, se vacía el carrito local (Room)
                carroRepository.carroVaciar(usuarioId)
                _pedidoConfirmado.value = true
                println("JR: pedido ${pedido.id} confirmado")
            } catch (e: Exception) {
                // 409 -> "Stock insuficiente de ..." | sin backend -> "No se pudo conectar..."
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error pedido ${e.message}")
            } finally {
                cargando = false
            }
        }
    }
}
