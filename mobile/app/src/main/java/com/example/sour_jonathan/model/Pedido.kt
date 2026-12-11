package com.example.sour_jonathan.model

// Pedido. Se crea en el backend (POST /api/pedidos) y se guarda en MySQL.
data class Pedido(
    val id: Int = 0,
    val usuarioId: Int,
    val total: Int,
    val estado: String, // "Solicitado", "En preparación", "Entregado"
    val fecha: Long     // fecha y hora en milisegundos
)
