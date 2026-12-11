package com.example.sour_jonathan.database

import android.content.Context
import androidx.room3.Database
import androidx.room3.Room
import androidx.room3.RoomDatabase
import com.example.sour_jonathan.dao.CarroDao
import com.example.sour_jonathan.dao.SesionDao
import com.example.sour_jonathan.dao.UsuarioIngredienteDao
import com.example.sour_jonathan.model.Carro
import com.example.sour_jonathan.model.Sesion
import com.example.sour_jonathan.model.UsuarioIngrediente

// BASE DE DATOS LOCAL (Room): solo lo que es personal de ESTE teléfono.
//   sesion              -> la marquita de sesión + el token JWT
//   carro               -> el carrito mientras el cliente compra
//   usuario_ingrediente -> "Mis ingredientes"
// Lo compartido (usuarios, catálogo, ingredientes, recetas y pedidos) vive en MySQL
// y se pide al backend con Retrofit (package remote).
//
// Se llama "db_our_sour_local" para no confundirla con la base MySQL "db_our_sour" del backend.
// Si cambias una tabla durante el desarrollo: desinstala la app y vuelve a ejecutarla.
@Database(
    entities = [
        Sesion::class,
        Carro::class,
        UsuarioIngrediente::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    // Un DAO por cada tabla: son los "controladores" de cada tabla
    abstract fun sesionDao(): SesionDao
    abstract fun carroDao(): CarroDao
    abstract fun usuarioIngredienteDao(): UsuarioIngredienteDao

    companion object {
        // @Volatile: todos los hilos de la app usan la MISMA instancia de la base de datos
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            // Si la instancia ya existe la devuelve; si no, la crea una sola vez (Singleton)
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "db_our_sour_local"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
