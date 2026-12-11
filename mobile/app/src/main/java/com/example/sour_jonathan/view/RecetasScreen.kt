package com.example.sour_jonathan.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sour_jonathan.navigation.BarraCliente
import com.example.sour_jonathan.navigation.Routes
import com.example.sour_jonathan.navigation.irA
import com.example.sour_jonathan.ui.components.BotonPrimario
import com.example.sour_jonathan.ui.components.BotonQr
import com.example.sour_jonathan.ui.components.Cabecera
import com.example.sour_jonathan.ui.components.Insignia
import com.example.sour_jonathan.ui.components.Tarjeta
import com.example.sour_jonathan.ui.components.TituloSeccion
import com.example.sour_jonathan.ui.theme.Green40
import com.example.sour_jonathan.ui.theme.GreenGrey40
import com.example.sour_jonathan.util.Formato
import com.example.sour_jonathan.viewmodel.RecetasViewModel
import com.journeyapps.barcodescanner.ScanContract
import com.journeyapps.barcodescanner.ScanOptions
import androidx.compose.runtime.LaunchedEffect

// Pantalla 3 del cliente: Recetas compatibles (+ lector QR)
@Composable
fun RecetasScreen(
    navController: NavController,
    recetasViewModel: RecetasViewModel = viewModel()
) {
    val recetas by recetasViewModel.recetas.collectAsState()
    val productos by recetasViewModel.productos.collectAsState()

    // Cada vez que la pantalla aparece: recetas y productos desde el backend + mis ingredientes desde Room
    LaunchedEffect(Unit) {
        recetasViewModel.cargar()
    }

    // Lector QR (ZXing): abre la cámara y cuando lee un código nos devuelve su texto
    val lectorQr = rememberLauncherForActivityResult(ScanContract()) { resultado ->
        if (resultado.contents != null) {
            recetasViewModel.procesarQr(resultado.contents)
        }
    }

    // Receta del detalle: la seleccionada o, si no hay, la primera
    val seleccionada = recetas.find { it.receta.id == recetasViewModel.recetaSeleccionadaId }
        ?: recetas.firstOrNull()

    Scaffold(
        topBar = { Cabecera(titulo = "Recetas compatibles") },
        bottomBar = { BarraCliente(navController, "Recetas") },
        floatingActionButton = {
            BotonQr(onClick = {
                val opciones = ScanOptions()
                opciones.setDesiredBarcodeFormats(ScanOptions.QR_CODE)
                opciones.setPrompt("Escanea el código QR de tu botella Our Sour")
                opciones.setBeepEnabled(false)
                opciones.setOrientationLocked(false)
                lectorQr.launch(opciones)
            })
        },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            if (recetasViewModel.cargando) {
                Text(text = "Cargando recetas…", color = Green40)
            } else if (recetas.isEmpty()) {
                Text(
                    text = "Aún no hay recetas para tus ingredientes. Elige lo que tienes en casa.",
                    color = Green40
                )
                BotonPrimario(texto = "Elegir ingredientes", onClick = { irA(navController, Routes.Ingredientes) })
            }

            // Una tarjeta por receta
            for (item in recetas) {
                Tarjeta(
                    seleccionada = item.receta.id == seleccionada?.receta?.id,
                    onClick = { recetasViewModel.seleccionarReceta(item.receta.id) }
                ) {
                    Row(verticalAlignment = Alignment.Top) {
                        Text(
                            text = item.receta.titulo,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = GreenGrey40,
                            modifier = Modifier.weight(1f)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Insignia(if (item.esCompleta()) "100% compatible" else "Compatible")
                    }
                    Text(text = item.receta.descripcion, fontSize = 13.sp, color = Green40)
                }
            }

            // DETALLE de la receta seleccionada
            if (seleccionada != null) {
                Spacer(modifier = Modifier.height(4.dp))
                TituloSeccion("Detalle: " + seleccionada.receta.titulo)
                for (paso in seleccionada.receta.listaPasos()) {
                    Text(text = "•  $paso", color = GreenGrey40, fontSize = 14.sp)
                }

                val producto = productos.find { it.id == seleccionada.receta.productoId }
                if (producto != null) {
                    Spacer(modifier = Modifier.height(4.dp))
                    BotonPrimario(
                        texto = "Agregar ${producto.nombre} al carro",
                        onClick = { recetasViewModel.agregarAlCarro(producto) },
                        modifier = Modifier.height(64.dp)
                    )
                    Text(
                        text = "${Formato.precio(producto.precio)} c/u · Stock ${producto.stock}",
                        fontSize = 12.sp,
                        color = Green40
                    )
                }
            }

            if (recetasViewModel.mensaje != "") {
                Insignia(texto = recetasViewModel.mensaje, modifier = Modifier.fillMaxWidth())
            }
        }
    }

    // Ventana con el resultado del código QR
    if (recetasViewModel.mostrarDialogoQr) {
        val producto = recetasViewModel.productoQr
        AlertDialog(
            onDismissRequest = { recetasViewModel.cerrarDialogoQr() },
            containerColor = Color.White,
            title = { Text(text = "Código QR leído", color = GreenGrey40) },
            text = {
                if (producto != null) {
                    Column {
                        Text(text = producto.nombre, fontWeight = FontWeight.Bold, color = GreenGrey40)
                        Text(text = producto.descripcion, color = Green40)
                        Text(text = Formato.precio(producto.precio) + " · Stock " + producto.stock, color = Green40)
                    }
                } else {
                    Text(text = "Este código no es de un producto Our Sour:\n" + recetasViewModel.textoQr)
                }
            },
            confirmButton = {
                if (producto != null) {
                    TextButton(onClick = {
                        recetasViewModel.agregarAlCarro(producto)
                        recetasViewModel.cerrarDialogoQr()
                    }) {
                        Text(text = "Agregar al carro", color = Green40, fontWeight = FontWeight.Bold)
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { recetasViewModel.cerrarDialogoQr() }) {
                    Text(text = "Cerrar", color = Green40)
                }
            }
        )
    }
}
