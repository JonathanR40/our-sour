package com.example.sour_jonathan.repository

import com.example.sour_jonathan.model.Producto
import com.example.sour_jonathan.remote.OurSourApi
import com.example.sour_jonathan.remote.ProductoRequest
import com.example.sour_jonathan.remote.RetrofitClient

// Catálogo: vive en MySQL. Leer es público; crear, editar y eliminar requieren token de ADMIN.
class ProductoRepository(private val api: OurSourApi = RetrofitClient.api) {

    suspend fun productoListar(): List<Producto> {
        return api.productos().map { it.aModelo() }
    }

    suspend fun productoObtener(id: Int): Producto {
        return api.producto(id).aModelo()
    }

    // El backend lee el texto del QR ("OURSOUR-P-1") y devuelve el producto (o 404)
    suspend fun productoPorQr(codigo: String): Producto {
        return api.productoPorQr(codigo.trim()).aModelo()
    }

    suspend fun productoAlmacenar(producto: Producto): Producto {
        return api.crearProducto(aRequest(producto)).aModelo()
    }

    suspend fun productoActualizar(producto: Producto): Producto {
        return api.actualizarProducto(producto.id, aRequest(producto)).aModelo()
    }

    suspend fun productoEliminar(producto: Producto) {
        api.eliminarProducto(producto.id)
    }

    private fun aRequest(p: Producto) = ProductoRequest(p.nombre, p.descripcion, p.precio, p.stock)
}
