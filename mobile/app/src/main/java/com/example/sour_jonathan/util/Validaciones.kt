package com.example.sour_jonathan.util

// Funciones de validación usadas en el registro (se prueban en ValidacionesTest)
object Validaciones {

    // Valida un RUT chileno con su dígito verificador (módulo 11). Ej: "19.345.221-3"
    fun rutValido(rut: String): Boolean {
        val limpio = rut.replace(".", "").replace("-", "").trim().uppercase()
        if (limpio.length < 2) return false

        val cuerpo = limpio.dropLast(1)
        val dv = limpio.last()
        if (!cuerpo.all { it.isDigit() }) return false

        return calcularDv(cuerpo) == dv
    }

    // Recorre los números de derecha a izquierda multiplicando por 2, 3, 4, 5, 6, 7, 2, 3...
    fun calcularDv(cuerpo: String): Char {
        var suma = 0
        var factor = 2
        for (numero in cuerpo.reversed()) {
            suma += numero.digitToInt() * factor
            factor = if (factor == 7) 2 else factor + 1
        }
        val resultado = 11 - (suma % 11)
        return when (resultado) {
            11 -> '0'
            10 -> 'K'
            else -> resultado.toString()[0]
        }
    }

    // "193452213" -> "19.345.221-3"
    fun formatearRut(rut: String): String {
        val limpio = rut.replace(".", "").replace("-", "").trim().uppercase()
        if (limpio.length < 2) return rut
        val cuerpo = limpio.dropLast(1)
        val dv = limpio.last()
        val conPuntos = cuerpo.reversed().chunked(3).joinToString(".").reversed()
        return "$conPuntos-$dv"
    }

    // Correo con formato texto@texto.dominio
    fun correoValido(correo: String): Boolean {
        val regex = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
        return regex.matches(correo.trim())
    }
}
