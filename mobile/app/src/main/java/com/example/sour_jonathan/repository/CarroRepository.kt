package com.example.sour_jonathan.repository

import com.example.sour_jonathan.dao.CarroDao
import com.example.sour_jonathan.model.Carro
import kotlinx.coroutines.flow.Flow

class CarroRepository(private val carroDao: CarroDao) {

    fun carroListar(usuarioId: Int): Flow<List<Carro>> {
        return carroDao.carroListar(usuarioId)
    }

    suspend fun carroBuscar(usuarioId: Int, productoId: Int): Carro? {
        return carroDao.carroBuscar(usuarioId, productoId)
    }

    suspend fun carroAlmacenar(carro: Carro) {
        carroDao.carroAlmacenar(carro)
    }

    suspend fun carroActualizar(carro: Carro) {
        carroDao.carroActualizar(carro)
    }

    suspend fun carroEliminar(carro: Carro) {
        carroDao.carroEliminar(carro)
    }

    suspend fun carroVaciar(usuarioId: Int) {
        carroDao.carroVaciar(usuarioId)
    }

    suspend fun carroEliminarProducto(productoId: Int) {
        carroDao.carroEliminarProducto(productoId)
    }
}
