package com.example.sour_jonathan.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sour_jonathan.database.AppDatabase
import com.example.sour_jonathan.remote.ErrorApi
import com.example.sour_jonathan.model.Producto
import com.example.sour_jonathan.repository.CarroRepository
import com.example.sour_jonathan.repository.ProductoRepository
import com.example.sour_jonathan.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Administrador: crear (productoId = 0), editar o eliminar un producto en el backend
class EditarProductoViewModel(application: Application) : AndroidViewModel(application) {

    private val productoRepository: ProductoRepository
    private val carroRepository: CarroRepository
    private val sesionRepository: SesionRepository

    private var productoOriginal: Producto? = null
    private var cargado = false

    var nombre by mutableStateOf("")
    var descripcion by mutableStateOf("")
    var precio by mutableStateOf("")
    var stock by mutableStateOf("")
    var esNuevo by mutableStateOf(true)
    var mensajeError by mutableStateOf("")
    var cargando by mutableStateOf(false)

    // true cuando se guardó o eliminó: la pantalla vuelve al catálogo
    private val _terminado = MutableStateFlow(false)
    val terminado: StateFlow<Boolean> = _terminado.asStateFlow()

    private val _sesionCerrada = MutableStateFlow(false)
    val sesionCerrada: StateFlow<Boolean> = _sesionCerrada.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        productoRepository = ProductoRepository()
        carroRepository = CarroRepository(db.carroDao())
        sesionRepository = SesionRepository(db.sesionDao())
    }

    // Carga los datos del producto en las cajas de texto (solo la primera vez)
    fun cargarProducto(productoId: Int) {
        if (cargado) return
        cargado = true
        if (productoId == 0) return

        viewModelScope.launch {
            try {
                val producto = productoRepository.productoObtener(productoId)   // GET api/productos/{id}
                productoOriginal = producto
                esNuevo = false
                nombre = producto.nombre
                descripcion = producto.descripcion
                precio = producto.precio.toString()
                stock = producto.stock.toString()
            } catch (e: Exception) {
                mensajeError = ErrorApi.mensaje(e)
            }
        }
    }

    fun cambiarNombre(n: String) {
        nombre = n
    }

    fun cambiarDescripcion(d: String) {
        descripcion = d
    }

    // filter { it.isDigit() }: solo deja escribir números
    fun cambiarPrecio(p: String) {
        precio = p.filter { it.isDigit() }
    }

    fun cambiarStock(s: String) {
        stock = s.filter { it.isDigit() }
    }

    fun guardar() {
        val precioNumero = precio.toIntOrNull()
        val stockNumero = stock.toIntOrNull()

        mensajeError = when {
            nombre.isBlank() -> "Ingresa el nombre comercial"
            precioNumero == null || precioNumero <= 0 -> "Ingresa un precio válido"
            stockNumero == null -> "Ingresa el stock"
            else -> ""
        }
        if (mensajeError != "" || precioNumero == null || stockNumero == null) return
        if (cargando) return
        cargando = true

        viewModelScope.launch {
            try {
                sesionRepository.sesionObtener()       // el token de ADMIN viaja en la petición
                val original = productoOriginal
                if (original == null) {
                    // POST api/productos -> 201 Created
                    productoRepository.productoAlmacenar(
                        Producto(0, nombre.trim(), descripcion.trim(), precioNumero, stockNumero)
                    )
                } else {
                    // PUT api/productos/{id}
                    productoRepository.productoActualizar(
                        original.copy(
                            nombre = nombre.trim(),
                            descripcion = descripcion.trim(),
                            precio = precioNumero,
                            stock = stockNumero
                        )
                    )
                }
                _terminado.value = true
            } catch (e: Exception) {
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error al guardar producto ${e.message}")
            } finally {
                cargando = false
            }
        }
    }

    fun eliminar() {
        val original = productoOriginal ?: return
        viewModelScope.launch {
            try {
                sesionRepository.sesionObtener()
                // DELETE api/productos/{id} (409 si alguna receta lo usa)
                productoRepository.productoEliminar(original)
                // También se quita de los carritos guardados en este teléfono (Room)
                carroRepository.carroEliminarProducto(original.id)
                _terminado.value = true
            } catch (e: Exception) {
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error al eliminar producto ${e.message}")
            }
        }
    }

    fun cerrarSesion() {
        viewModelScope.launch {
            sesionRepository.sesionCerrar()
            _sesionCerrada.value = true
        }
    }
}
