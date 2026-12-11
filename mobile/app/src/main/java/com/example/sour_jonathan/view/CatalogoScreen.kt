package com.example.sour_jonathan.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import com.example.sour_jonathan.navigation.BarraAdmin
import com.example.sour_jonathan.navigation.Routes
import com.example.sour_jonathan.navigation.irYLimpiar
import com.example.sour_jonathan.ui.components.BotonPrimario
import com.example.sour_jonathan.ui.components.Cabecera
import com.example.sour_jonathan.ui.components.Insignia
import com.example.sour_jonathan.ui.components.Tarjeta
import com.example.sour_jonathan.ui.theme.Green40
import com.example.sour_jonathan.ui.theme.GreenGrey40
import com.example.sour_jonathan.util.Formato
import com.example.sour_jonathan.viewmodel.CatalogoViewModel
import com.example.sour_jonathan.ui.components.MensajeAviso

// Administrador: Catálogo de productos
@Composable
fun CatalogoScreen(
    navController: NavController,
    catalogoViewModel: CatalogoViewModel = viewModel()
) {
    val productos by catalogoViewModel.productos.collectAsState()
    val sesionCerrada by catalogoViewModel.sesionCerrada.collectAsState()

    LaunchedEffect(sesionCerrada) {
        if (sesionCerrada) irYLimpiar(navController, Routes.Login)
    }

    // Cada vez que la pantalla aparece, pide el catálogo al backend (GET api/productos)
    LaunchedEffect(Unit) {
        catalogoViewModel.cargar()
    }

    Scaffold(
        topBar = { Cabecera(titulo = "Catálogo", subtitulo = "OUR SOUR · ADMIN") },
        bottomBar = { BarraAdmin(navController, onCerrarSesion = { catalogoViewModel.cerrarSesion() }) },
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
            if (catalogoViewModel.cargando) {
                Text(text = "Cargando catálogo…", color = Green40)
            }
            if (catalogoViewModel.mensajeError != "") {
                MensajeAviso(catalogoViewModel.mensajeError)
            }

            for (producto in productos) {
                // Al tocar la tarjeta abrimos "Editar producto" con su id
                Tarjeta(onClick = { navController.navigate(Routes.editarProducto(producto.id)) }) {
                    Row(verticalAlignment = Alignment.Top) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = producto.nombre, fontWeight = FontWeight.Bold, color = GreenGrey40)
                            Text(text = Formato.precio(producto.precio), fontSize = 13.sp, color = Green40)
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        // Stock bajo (menos de 10) se marca en dorado
                        Insignia(texto = "Stock ${producto.stock}", alerta = producto.stock < 10)
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))
            // id 0 = producto nuevo
            BotonPrimario(texto = "+ Agregar producto", onClick = { navController.navigate(Routes.editarProducto(0)) })
        }
    }
}
