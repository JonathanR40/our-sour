package com.example.sour_jonathan.remote

import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

// Igual que el ejemplo del profesor: un único objeto que crea Retrofit UNA sola vez (by lazy).
object RetrofitClient {

    // ================== ÚNICO LUGAR PARA CAMBIAR LA DIRECCIÓN DEL BACKEND ==================
    // EMULADOR:        10.0.2.2 es el computador visto desde el emulador (el "localhost" del PC).
    // CELULAR FÍSICO:  la IP de tu PC en el Wi-Fi (cmd > ipconfig > "Dirección IPv4").
    //                  El celular y el PC deben estar en la MISMA red Wi-Fi.
    //                  Esa IP también va en res/xml/network_security_config.xml
    private const val IP_EMULADOR = "10.0.2.2"
    private const val IP_CELULAR = "192.168.1.100"
    private const val USAR_CELULAR = false        // true = celular físico, false = emulador
    private const val PUERTO = 8080

    val BASE_URL = "http://${if (USAR_CELULAR) IP_CELULAR else IP_EMULADOR}:$PUERTO/"
    // ========================================================================================

    // Token JWT de la sesión. Se llena al iniciar sesión o al leer la tabla "sesion" de Room.
    var token: String = ""

    // OkHttp es el "cartero" que usa Retrofit.
    // El interceptor agrega a cada petición el header:  Authorization: Bearer <token>
    private val cliente by lazy {
        OkHttpClient.Builder()
            .addInterceptor { chain ->
                val peticion = chain.request().newBuilder()
                if (token.isNotEmpty()) {
                    peticion.addHeader("Authorization", "Bearer $token")
                }
                chain.proceed(peticion.build())
            }
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .build()
    }

    // by lazy: se crea la primera vez que alguien usa RetrofitClient.api
    val api: OurSourApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(cliente)
            .addConverterFactory(GsonConverterFactory.create())   // JSON <-> data class
            .build()
            .create(OurSourApi::class.java)
    }
}
