package com.example.sour_jonathan.util

// Cada botella Our Sour lleva un QR con el texto "OURSOUR-P-<id del producto>"
object CodigoQr {

    const val PREFIJO = "OURSOUR-P-"

    // Texto que debe tener el QR de un producto
    fun textoParaProducto(productoId: Int): String = PREFIJO + productoId

    // "OURSOUR-P-3" -> 3. Si el QR no es de Our Sour devuelve null
    fun extraerIdProducto(texto: String): Int? {
        val limpio = texto.trim().uppercase()
        if (!limpio.startsWith(PREFIJO)) return null
        return limpio.removePrefix(PREFIJO).toIntOrNull()
    }
}
