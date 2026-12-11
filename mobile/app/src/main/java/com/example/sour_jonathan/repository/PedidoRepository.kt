package com.example.sour_jonathan.repository

import com.example.sour_jonathan.model.Carro
import com.example.sour_jonathan.remote.ItemPedido
import com.example.sour_jonathan.remote.OurSourApi
import com.example.sour_jonathan.remote.PedidoDto
import com.example.sour_jonathan.remote.PedidoRequest
import com.example.sour_jonathan.remote.RetrofitClient

// Pedidos: viven en MySQL. El backend revisa el stock, calcula el total y lo descuenta.
class PedidoRepository(private val api: OurSourApi = RetrofitClient.api) {

    // Envía el carrito de Room al backend: POST api/pedidos (con token de CLIENTE)
    suspend fun pedidoAlmacenar(items: List<Carro>): PedidoDto {
        val request = PedidoRequest(items.map { ItemPedido(it.productoId, it.cantidad) })
        return api.crearPedido(request)
    }

    // Historial del usuario del token, del más nuevo al más antiguo
    suspend fun pedidoListar(): List<PedidoDto> {
        return api.misPedidos()
    }

    // Último pedido del usuario (pantalla "Pedido confirmado")
    suspend fun pedidoUltimo(): PedidoDto? {
        return api.misPedidos().firstOrNull()
    }
}
