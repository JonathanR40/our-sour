package com.example.sour_jonathan.dao

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import com.example.sour_jonathan.model.Carro
import kotlinx.coroutines.flow.Flow

@Dao
interface CarroDao {

    @Insert
    suspend fun carroAlmacenar(carro: Carro)

    @Update
    suspend fun carroActualizar(carro: Carro)

    @Delete
    suspend fun carroEliminar(carro: Carro)

    // Carrito del usuario que inició sesión
    @Query("SELECT * FROM carro WHERE usuarioId = :usuarioId ORDER BY id")
    fun carroListar(usuarioId: Int): Flow<List<Carro>>

    // ¿El producto ya está en el carrito? (para sumar cantidad en vez de repetirlo)
    @Query(
        """
        SELECT * FROM carro
        WHERE usuarioId = :usuarioId AND productoId = :productoId
        LIMIT 1
        """
    )
    suspend fun carroBuscar(usuarioId: Int, productoId: Int): Carro?

    // Vacía el carrito después de confirmar el pedido
    @Query("DELETE FROM carro WHERE usuarioId = :usuarioId")
    suspend fun carroVaciar(usuarioId: Int)

    // Si el admin elimina un producto, también se quita de los carritos
    @Query("DELETE FROM carro WHERE productoId = :productoId")
    suspend fun carroEliminarProducto(productoId: Int)
}
