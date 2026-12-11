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
import com.example.sour_jonathan.repository.ProductoRepository
import com.example.sour_jonathan.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Administrador: listado del catálogo (viene de MySQL por la API)
class CatalogoViewModel(application: Application) : AndroidViewModel(application) {

    private val productoRepository: ProductoRepository
    private val sesionRepository: SesionRepository

    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    private val _sesionCerrada = MutableStateFlow(false)
    val sesionCerrada: StateFlow<Boolean> = _sesionCerrada.asStateFlow()

    var cargando by mutableStateOf(false)
    var mensajeError by mutableStateOf("")

    init {
        val db = AppDatabase.getDatabase(application)
        productoRepository = ProductoRepository()
        sesionRepository = SesionRepository(db.sesionDao())
    }

    // La pantalla lo llama cada vez que aparece (también al volver de "Editar producto")
    fun cargar() {
        cargando = true
        viewModelScope.launch {
            try {
                sesionRepository.sesionObtener()      // deja listo el token
                _productos.value = productoRepository.productoListar()
                mensajeError = ""
            } catch (e: Exception) {
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error al cargar catálogo ${e.message}")
            } finally {
                cargando = false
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
