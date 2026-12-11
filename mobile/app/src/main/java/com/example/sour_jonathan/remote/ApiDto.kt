package com.example.sour_jonathan.remote

import com.example.sour_jonathan.model.Ingrediente
import com.example.sour_jonathan.model.Pedido
import com.example.sour_jonathan.model.PedidoDetalle
import com.example.sour_jonathan.model.Producto
import com.example.sour_jonathan.model.Receta
import com.example.sour_jonathan.model.Usuario

// DTO = Data Transfer Object: la forma del JSON que se ENVÍA y se RECIBE del backend.
// Los nombres de los campos deben ser iguales a los del backend (Gson los une por nombre).
// Las funciones aModelo() convierten el DTO en la clase que usan las pantallas (package model).

// ---------- Usuarios ----------
data class LoginRequest(val mail: String, val pass: String)

data class RegistroRequest(val rut: String, val nombre: String, val mail: String, val pass: String)

data class UsuarioDto(val id: Int, val rut: String, val nombre: String, val mail: String, val rol: String) {
    fun aModelo() = Usuario(id, rut, nombre, mail, rol)
}

// Respuesta de login y registro: {"token":"eyJ...","usuario":{...}}
data class AuthResponse(val token: String, val usuario: UsuarioDto)

// Formato de los errores del backend: {"estado":409,"mensaje":"...","campos":{...}}
data class ErrorResponse(val estado: Int, val mensaje: String?, val campos: Map<String, String>?)

// ---------- Catálogo ----------
data class ProductoDto(val id: Int, val nombre: String, val descripcion: String?, val precio: Int, val stock: Int) {
    fun aModelo() = Producto(id, nombre, descripcion ?: "", precio, stock)
}

data class ProductoRequest(val nombre: String, val descripcion: String, val precio: Int, val stock: Int)

data class IngredienteDto(val id: Int, val nombre: String, val categoria: String) {
    fun aModelo() = Ingrediente(id, nombre, categoria)
}

data class RecetaDto(
    val id: Int,
    val titulo: String,
    val descripcion: String?,
    val pasos: String,
    val productoId: Int,
    val ingredienteIds: String
) {
    fun aModelo() = Receta(id, titulo, descripcion ?: "", pasos, productoId, ingredienteIds)
}

// ---------- Pedidos ----------
// Lo que se envía al confirmar: {"items":[{"productoId":1,"cantidad":2}]}
data class PedidoRequest(val items: List<ItemPedido>)

data class ItemPedido(val productoId: Int, val cantidad: Int)

data class DetalleDto(
    val id: Int,
    val pedidoId: Int,
    val productoId: Int,
    val nombre: String,
    val cantidad: Int,
    val precio: Int
) {
    fun aModelo() = PedidoDetalle(id, pedidoId, productoId, nombre, cantidad, precio)
}

data class PedidoDto(
    val id: Int,
    val usuarioId: Int,
    val total: Int,
    val estado: String,
    val fecha: Long,
    val detalles: List<DetalleDto>?
) {
    fun aModelo() = Pedido(id, usuarioId, total, estado, fecha)
    fun detallesModelo(): List<PedidoDetalle> = detalles?.map { it.aModelo() } ?: emptyList()
}
