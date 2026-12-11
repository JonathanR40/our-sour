package com.example.sour_jonathan.view

import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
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
import com.example.sour_jonathan.navigation.irA
import com.example.sour_jonathan.ui.components.BotonPrimario
import com.example.sour_jonathan.ui.components.BotonSecundario
import com.example.sour_jonathan.ui.components.Cabecera
import com.example.sour_jonathan.ui.components.MensajeAviso
import com.example.sour_jonathan.ui.components.Tarjeta
import com.example.sour_jonathan.ui.theme.Green40
import com.example.sour_jonathan.ui.theme.Green80
import com.example.sour_jonathan.ui.theme.GreenGrey40
import com.example.sour_jonathan.util.Formato
import com.example.sour_jonathan.viewmodel.CarritoViewModel

// Pantalla 4 del cliente: Carrito
@Composable
fun CarritoScreen(
    navController: NavController,
    carritoViewModel: CarritoViewModel = viewModel()
) {
    val items by carritoViewModel.items.collectAsState()
    val pedidoConfirmado by carritoViewModel.pedidoConfirmado.collectAsState()

    LaunchedEffect(pedidoConfirmado) {
        if (pedidoConfirmado) irA(navController, Routes.Pedido)
    }

    val total = items.sumOf { it.precio * it.cantidad }

    Scaffold(
        topBar = { Cabecera(titulo = "Carrito") },
        bottomBar = { BarraCliente(navController, "Carrito") },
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
            if (items.isEmpty()) {
                Text(text = "Tu carrito está vacío", fontWeight = FontWeight.Bold, color = GreenGrey40)
                BotonSecundario(texto = "Ver recetas", onClick = { irA(navController, Routes.Recetas) })
            } else {
                for (item in items) {
                    Tarjeta {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(text = item.nombre, fontWeight = FontWeight.Bold, color = GreenGrey40)
                                Text(text = Formato.precio(item.precio) + " c/u", fontSize = 13.sp, color = Green40)
                            }
                            // Selector de cantidad:  −  x 2  +
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.border(1.dp, Green80, RoundedCornerShape(8.dp))
                            ) {
                                Text(
                                    text = "−",
                                    fontSize = 18.sp,
                                    color = Green40,
                                    modifier = Modifier
                                        .clickable { carritoViewModel.restar(item) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                                Text(text = "x ${item.cantidad}", color = GreenGrey40)
                                Text(
                                    text = "+",
                                    fontSize = 18.sp,
                                    color = Green40,
                                    modifier = Modifier
                                        .clickable { carritoViewModel.sumar(item) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                HorizontalDivider(color = Green80)
                Row {
                    Text(text = "Total", fontWeight = FontWeight.Bold, color = GreenGrey40, modifier = Modifier.weight(1f))
                    Text(text = Formato.precio(total), fontWeight = FontWeight.Bold, color = GreenGrey40)
                }
                Spacer(modifier = Modifier.height(4.dp))

                if (carritoViewModel.mensajeError != "") {
                    MensajeAviso(carritoViewModel.mensajeError)
                }

                if (carritoViewModel.cargando) {
                    Text(text = "Enviando pedido al servidor…", color = Green40)
                }
                BotonPrimario(texto = "Confirmar pedido", onClick = { carritoViewModel.confirmarPedido() })
            }
        }
    }
}
