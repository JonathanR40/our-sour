package com.example.sour_jonathan.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Todas las PETICIONES al backend Spring Boot.
// Retrofit escribe el código de cada función a partir de las anotaciones.
// "suspend" = la llamada se hace dentro de una corrutina, sin congelar la pantalla.
// Si el backend responde un error (400, 401, 403, 404, 409) Retrofit lanza HttpException.
// Si el backend está apagado o no hay red, se lanza IOException.
interface OurSourApi {

    // ---------- Usuarios ----------
    @POST("api/auth/login")
    suspend fun login(@Body datos: LoginRequest): AuthResponse

    @POST("api/auth/registro")
    suspend fun registro(@Body datos: RegistroRequest): AuthResponse

    @GET("api/usuarios/me")
    suspend fun perfil(): UsuarioDto

    // ---------- Catálogo ----------
    @GET("api/productos")
    suspend fun productos(): List<ProductoDto>

    @GET("api/productos/{id}")
    suspend fun producto(@Path("id") id: Int): ProductoDto

    // El lector QR pregunta al backend: GET api/productos/qr/OURSOUR-P-1
    @GET("api/productos/qr/{codigo}")
    suspend fun productoPorQr(@Path("codigo") codigo: String): ProductoDto

    @POST("api/productos")
    suspend fun crearProducto(@Body datos: ProductoRequest): ProductoDto

    @PUT("api/productos/{id}")
    suspend fun actualizarProducto(@Path("id") id: Int, @Body datos: ProductoRequest): ProductoDto

    @DELETE("api/productos/{id}")
    suspend fun eliminarProducto(@Path("id") id: Int)

    // ---------- Ingredientes y recetas ----------
    @GET("api/ingredientes")
    suspend fun ingredientes(): List<IngredienteDto>

    @GET("api/recetas")
    suspend fun recetas(): List<RecetaDto>

    // ---------- Pedidos ----------
    @POST("api/pedidos")
    suspend fun crearPedido(@Body datos: PedidoRequest): PedidoDto

    @GET("api/pedidos/mis-pedidos")
    suspend fun misPedidos(): List<PedidoDto>
}
