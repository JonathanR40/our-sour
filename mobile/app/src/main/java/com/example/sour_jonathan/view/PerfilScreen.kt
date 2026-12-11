package com.example.sour_jonathan.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import com.example.sour_jonathan.navigation.BarraCliente
import com.example.sour_jonathan.navigation.Routes
import com.example.sour_jonathan.navigation.irYLimpiar
import com.example.sour_jonathan.ui.components.BotonSecundario
import com.example.sour_jonathan.ui.components.Cabecera
import com.example.sour_jonathan.ui.components.Insignia
import com.example.sour_jonathan.ui.components.Tarjeta
import com.example.sour_jonathan.ui.components.TituloSeccion
import com.example.sour_jonathan.ui.theme.Green40
import com.example.sour_jonathan.ui.theme.GreenGrey40
import com.example.sour_jonathan.util.Formato
import com.example.sour_jonathan.viewmodel.PerfilViewModel
import com.example.sour_jonathan.ui.components.MensajeAviso

// Perfil del cliente: sus datos, historial de pedidos y cerrar sesión
@Composable
fun PerfilScreen(
    navController: NavController,
    perfilViewModel: PerfilViewModel = viewModel()
) {
    val pedidos by perfilViewModel.pedidos.collectAsState()
    val sesionCerrada by perfilViewModel.sesionCerrada.collectAsState()
    val usuario = perfilViewModel.usuario

    LaunchedEffect(sesionCerrada) {
        if (sesionCerrada) irYLimpiar(navController, Routes.Login)
    }

    Scaffold(
        topBar = { Cabecera(titulo = "Mi perfil") },
        bottomBar = { BarraCliente(navController, "Perfil") },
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
            // Nombre sacado de la base de datos local con el id de la sesión
            Tarjeta {
                Text(text = "Hola, ${usuario?.nombre ?: ""}", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = GreenGrey40)
                Text(text = "RUT: ${usuario?.rut ?: ""}", color = Green40)
                Text(text = usuario?.mail ?: "", color = Green40)
            }

            if (perfilViewModel.mensajeError != "") {
                MensajeAviso(perfilViewModel.mensajeError)
            }

            TituloSeccion("Mis pedidos")
            if (pedidos.isEmpty()) {
                Text(text = "Aún no tienes pedidos", color = Green40)
            }
            for (pedido in pedidos) {
                Tarjeta {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(text = "Pedido N.º ${pedido.id}", fontWeight = FontWeight.Bold, color = GreenGrey40)
                            Text(text = Formato.fecha(pedido.fecha), fontSize = 12.sp, color = Green40)
                            Text(text = Formato.precio(pedido.total), color = GreenGrey40)
                        }
                        Insignia(pedido.estado)
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))
            BotonSecundario(texto = "Cerrar sesión", onClick = { perfilViewModel.cerrarSesion() })
        }
    }
}
