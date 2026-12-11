package com.example.sour_jonathan.repository

import com.example.sour_jonathan.dao.UsuarioIngredienteDao
import com.example.sour_jonathan.model.Ingrediente
import com.example.sour_jonathan.model.UsuarioIngrediente
import com.example.sour_jonathan.remote.OurSourApi
import com.example.sour_jonathan.remote.RetrofitClient

// Trabaja con DOS fuentes:
//   - la API: el catálogo de ingredientes (MySQL)
//   - Room:   "Mis ingredientes" del usuario (tabla usuario_ingrediente, en el teléfono)
class IngredienteRepository(
    private val usuarioIngredienteDao: UsuarioIngredienteDao,
    private val api: OurSourApi = RetrofitClient.api
) {

    suspend fun ingredienteListar(): List<Ingrediente> {
        return api.ingredientes().map { it.aModelo() }
    }

    suspend fun misIngredientes(usuarioId: Int): List<Int> {
        return usuarioIngredienteDao.usuarioIngredienteListarIds(usuarioId)
    }

    // Reemplaza la selección del usuario: borra la anterior y guarda la nueva
    suspend fun guardarMisIngredientes(usuarioId: Int, ids: List<Int>) {
        usuarioIngredienteDao.usuarioIngredienteBorrar(usuarioId)
        for (id in ids) {
            usuarioIngredienteDao.usuarioIngredienteAlmacenar(UsuarioIngrediente(0, usuarioId, id))
        }
    }
}
