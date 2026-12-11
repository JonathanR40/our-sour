package com.example.sour_jonathan.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sour_jonathan.navigation.BarraAdmin
import com.example.sour_jonathan.navigation.Routes
import com.example.sour_jonathan.navigation.irYLimpiar
import com.example.sour_jonathan.ui.components.BotonPrimario
import com.example.sour_jonathan.ui.components.BotonSecundario
import com.example.sour_jonathan.ui.components.Cabecera
import com.example.sour_jonathan.ui.components.CampoTexto
import com.example.sour_jonathan.ui.components.MensajeAviso
import com.example.sour_jonathan.ui.theme.Green40
import com.example.sour_jonathan.ui.theme.GreenGrey40
import com.example.sour_jonathan.util.CodigoQr
import com.example.sour_jonathan.viewmodel.EditarProductoViewModel

// Administrador: crear / editar / eliminar producto
@Composable
fun EditarProductoScreen(
    navController: NavController,
    productoId: Int,
    editarViewModel: EditarProductoViewModel = viewModel()
) {
    val terminado by editarViewModel.terminado.collectAsState()
    val sesionCerrada by editarViewModel.sesionCerrada.collectAsState()

    // Variable solo de la pantalla: muestra la ventana "¿Eliminar?"
    var confirmarEliminar by remember { mutableStateOf(false) }

    // Al abrir la pantalla cargamos el producto (si productoId es 0, es uno nuevo)
    LaunchedEffect(productoId) {
        editarViewModel.cargarProducto(productoId)
    }

    // Guardado o eliminado -> volvemos al catálogo
    LaunchedEffect(terminado) {
        if (terminado) navController.popBackStack()
    }

    LaunchedEffect(sesionCerrada) {
        if (sesionCerrada) irYLimpiar(navController, Routes.Login)
    }

    Scaffold(
        topBar = {
            Cabecera(
                titulo = if (editarViewModel.esNuevo) "Nuevo producto" else "Editar producto",
                subtitulo = "OUR SOUR · ADMIN"
            )
        },
        bottomBar = { BarraAdmin(navController, onCerrarSesion = { editarViewModel.cerrarSesion() }) },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(14.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            CampoTexto(
                etiqueta = "Nombre comercial",
                valor = editarViewModel.nombre,
                onValueChange = { editarViewModel.cambiarNombre(it) }
            )
            CampoTexto(
                etiqueta = "Descripción",
                valor = editarViewModel.descripcion,
                onValueChange = { editarViewModel.cambiarDescripcion(it) }
            )
            CampoTexto(
                etiqueta = "Precio unitario ($)",
                valor = editarViewModel.precio,
                onValueChange = { editarViewModel.cambiarPrecio(it) },
                soloNumeros = true
            )
            CampoTexto(
                etiqueta = "Stock",
                valor = editarViewModel.stock,
                onValueChange = { editarViewModel.cambiarStock(it) },
                soloNumeros = true
            )

            // Texto que debe llevar el QR de la botella (para el lector QR del cliente)
            if (!editarViewModel.esNuevo) {
                Text(
                    text = "Código QR de la botella: " + CodigoQr.textoParaProducto(productoId),
                    color = Green40
                )
            }

            if (editarViewModel.cargando) {
                Text(text = "Guardando en el servidor…", color = Green40)
            }
            if (editarViewModel.mensajeError != "") {
                MensajeAviso(editarViewModel.mensajeError)
            }

            Spacer(modifier = Modifier.height(4.dp))
            BotonPrimario(
                texto = if (editarViewModel.esNuevo) "Crear producto" else "Guardar cambios",
                onClick = { editarViewModel.guardar() }
            )
            if (!editarViewModel.esNuevo) {
                BotonSecundario(texto = "Eliminar producto", onClick = { confirmarEliminar = true })
            }
        }
    }

    if (confirmarEliminar) {
        AlertDialog(
            onDismissRequest = { confirmarEliminar = false },
            containerColor = Color.White,
            title = { Text(text = "Eliminar producto", color = GreenGrey40) },
            text = { Text(text = "¿Seguro que quieres eliminar ${editarViewModel.nombre}?") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarEliminar = false
                    editarViewModel.eliminar()
                }) {
                    Text(text = "Eliminar", color = Green40, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmarEliminar = false }) {
                    Text(text = "Cancelar", color = Green40)
                }
            }
        )
    }
}
