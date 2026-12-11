package com.example.sour_jonathan.repository

import com.example.sour_jonathan.model.Receta
import com.example.sour_jonathan.remote.OurSourApi
import com.example.sour_jonathan.remote.RetrofitClient

class RecetaRepository(private val api: OurSourApi = RetrofitClient.api) {

    suspend fun recetaListar(): List<Receta> {
        return api.recetas().map { it.aModelo() }
    }
}
