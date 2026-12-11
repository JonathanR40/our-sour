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
import com.example.sour_jonathan.model.Producto
import com.example.sour_jonathan.model.Receta
import com.example.sour_jonathan.repository.CarroRepository
import com.example.sour_jonathan.repository.IngredienteRepository
import com.example.sour_jonathan.repository.ProductoRepository
import com.example.sour_jonathan.repository.RecetaRepository
import com.example.sour_jonathan.repository.SesionRepository
import com.example.sour_jonathan.util.Compatibilidad
import com.example.sour_jonathan.util.RecetaCompatible
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecetasViewModel(application: Application) : AndroidViewModel(application) {

    private val recetaRepository: RecetaRepository
    private val ingredienteRepository: IngredienteRepository
    private val productoRepository: ProductoRepository
    private val carroRepository: CarroRepository
    private val sesionRepository: SesionRepository

    private var usuarioId = 0

    private val _recetas = MutableStateFlow<List<RecetaCompatible>>(emptyList())
    val recetas: StateFlow<List<RecetaCompatible>> = _recetas.asStateFlow()

    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    // Receta que se muestra en el "DETALLE" (null = la primera de la lista)
    var recetaSeleccionadaId by mutableStateOf<Int?>(null)

    // Mensaje corto que aparece abajo (ej: "agregado al carro" o un error de conexión)
    var mensaje by mutableStateOf("")
    var cargando by mutableStateOf(false)

    // Lector QR: producto encontrado y texto leído
    var mostrarDialogoQr by mutableStateOf(false)
    var productoQr by mutableStateOf<Producto?>(null)
    var textoQr by mutableStateOf("")

    init {
        val db = AppDatabase.getDatabase(application)
        recetaRepository = RecetaRepository()                                     // API
        ingredienteRepository = IngredienteRepository(db.usuarioIngredienteDao()) // API + Room
        productoRepository = ProductoRepository()                                 // API
        carroRepository = CarroRepository(db.carroDao())                          // Room
        sesionRepository = SesionRepository(db.sesionDao())                       // Room
    }

    // La pantalla lo llama cada vez que aparece: así se ven el stock nuevo y "mis ingredientes" actualizados
    fun cargar() {
        cargando = true
        viewModelScope.launch {
            try {
                val sesion = sesionRepository.sesionObtener()
                usuarioId = sesion?.usuarioId ?: 0
                val misIngredientes = ingredienteRepository.misIngredientes(usuarioId)   // Room
                val todasLasRecetas = recetaRepository.recetaListar()                    // API
                _productos.value = productoRepository.productoListar()                   // API
                _recetas.value = Compatibilidad.calcular(todasLasRecetas, misIngredientes)
            } catch (e: Exception) {
                mensaje = ErrorApi.mensaje(e)
                println("JR: error al cargar recetas ${e.message}")
            } finally {
                cargando = false
            }
        }
    }

    fun seleccionarReceta(id: Int) {
        recetaSeleccionadaId = id
    }

    // Busca el producto Our Sour que usa una receta
    fun productoDeReceta(receta: Receta): Producto? {
        return _productos.value.find { it.id == receta.productoId }
    }

    // El carrito se guarda en Room (es personal del teléfono)
    fun agregarAlCarro(producto: Producto) {
        viewModelScope.launch {
            try {
                val existente = carroRepository.carroBuscar(usuarioId, producto.id)
                val cantidadActual = existente?.cantidad ?: 0

                if (cantidadActual + 1 > producto.stock) {
                    mensaje = "No queda más stock de ${producto.nombre}"
                    return@launch
                }

                if (existente == null) {
                    carroRepository.carroAlmacenar(
                        Carro(0, usuarioId, producto.id, producto.nombre, producto.precio, 1)
                    )
                } else {
                    carroRepository.carroActualizar(existente.copy(cantidad = existente.cantidad + 1))
                }
                mensaje = "${producto.nombre} agregado al carro"
            } catch (e: Exception) {
                mensaje = "No se pudo agregar al carro"
            }
        }
    }

    // Se llama cuando el lector QR (ZXing) devuelve un texto.
    // Se le pregunta al backend: GET api/productos/qr/{texto}
    fun procesarQr(texto: String) {
        textoQr = texto
        viewModelScope.launch {
            try {
                productoQr = productoRepository.productoPorQr(texto)
                mostrarDialogoQr = true
            } catch (e: Exception) {
                if (ErrorApi.esNoEncontrado(e)) {
                    // 404: el código no es de Our Sour (el diálogo muestra el texto leído)
                    productoQr = null
                    mostrarDialogoQr = true
                } else {
                    mensaje = ErrorApi.mensaje(e)
                }
            }
        }
    }

    fun cerrarDialogoQr() {
        mostrarDialogoQr = false
    }

    fun limpiarMensaje() {
        mensaje = ""
    }
}
