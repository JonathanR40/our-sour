package com.example.sour_jonathan.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.sour_jonathan.database.AppDatabase
import com.example.sour_jonathan.remote.ErrorApi
import com.example.sour_jonathan.model.Ingrediente
import com.example.sour_jonathan.repository.IngredienteRepository
import com.example.sour_jonathan.repository.SesionRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class IngredientesViewModel(application: Application) : AndroidViewModel(application) {

    private val repository: IngredienteRepository
    private val sesionRepository: SesionRepository
    private var usuarioId = 0

    // Todos los ingredientes (vienen del backend: GET api/ingredientes)
    private val _ingredientes = MutableStateFlow<List<Ingrediente>>(emptyList())
    val ingredientes: StateFlow<List<Ingrediente>> = _ingredientes.asStateFlow()

    // Ids de los ingredientes marcados por el usuario (se guardan en Room)
    var seleccionados by mutableStateOf(listOf<Int>())
    var mensajeError by mutableStateOf("")
    var cargando by mutableStateOf(false)

    private val _guardado = MutableStateFlow(false)
    val guardado: StateFlow<Boolean> = _guardado.asStateFlow()

    init {
        val db = AppDatabase.getDatabase(application)
        repository = IngredienteRepository(db.usuarioIngredienteDao())
        sesionRepository = SesionRepository(db.sesionDao())

        // Carga lo que el usuario ya tenía guardado en Room
        viewModelScope.launch {
            try {
                val sesion = sesionRepository.sesionObtener()
                usuarioId = sesion?.usuarioId ?: 0
                seleccionados = repository.misIngredientes(usuarioId)
            } catch (e: Exception) {
                println("JR: error al cargar mis ingredientes ${e.message}")
            }
        }

        // Pide el catálogo de ingredientes al backend
        cargando = true
        viewModelScope.launch {
            try {
                _ingredientes.value = repository.ingredienteListar()
            } catch (e: Exception) {
                mensajeError = ErrorApi.mensaje(e)
                println("JR: error al cargar ingredientes ${e.message}")
            } finally {
                cargando = false
            }
        }
    }

    // Marca o desmarca un ingrediente
    fun alternar(id: Int) {
        seleccionados = if (id in seleccionados) seleccionados - id else seleccionados + id
        mensajeError = ""
    }

    fun guardar() {
        if (seleccionados.isEmpty()) {
            mensajeError = "Elige al menos un ingrediente"
            return
        }
        viewModelScope.launch {
            try {
                repository.guardarMisIngredientes(usuarioId, seleccionados)
                _guardado.value = true
            } catch (e: Exception) {
                mensajeError = "No se pudieron guardar los ingredientes"
            }
        }
    }
}
