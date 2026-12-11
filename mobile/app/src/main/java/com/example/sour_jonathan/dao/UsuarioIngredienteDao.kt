package com.example.sour_jonathan.dao

import androidx.room3.Dao
import androidx.room3.Insert
import androidx.room3.Query
import com.example.sour_jonathan.model.UsuarioIngrediente

@Dao
interface UsuarioIngredienteDao {

    @Insert
    suspend fun usuarioIngredienteAlmacenar(usuarioIngrediente: UsuarioIngrediente)

    // Devuelve solo los ids de los ingredientes que eligió el usuario
    @Query("SELECT ingredienteId FROM usuario_ingrediente WHERE usuarioId = :usuarioId")
    suspend fun usuarioIngredienteListarIds(usuarioId: Int): List<Int>

    // Borra la selección anterior antes de guardar la nueva
    @Query("DELETE FROM usuario_ingrediente WHERE usuarioId = :usuarioId")
    suspend fun usuarioIngredienteBorrar(usuarioId: Int)
}
