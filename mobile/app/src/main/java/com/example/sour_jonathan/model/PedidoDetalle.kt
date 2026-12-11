package com.example.sour_jonathan.model

// Productos que se compraron en un pedido (vienen dentro del pedido desde la API)
data class PedidoDetalle(
    val id: Int = 0,
    val pedidoId: Int,
    val productoId: Int,
    val nombre: String,
    val cantidad: Int,
    val precio: Int
)
