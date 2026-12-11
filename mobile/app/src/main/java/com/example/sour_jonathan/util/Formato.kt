package com.example.sour_jonathan.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object Formato {

    // 4990 -> "$4.990"
    fun precio(valor: Int): String {
        val conComas = String.format(Locale.US, "%,d", valor)
        return "$" + conComas.replace(",", ".")
    }

    // milisegundos -> "26/10/2026 21:30"
    fun fecha(millis: Long): String {
        val formato = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
        return formato.format(Date(millis))
    }
}
