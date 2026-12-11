package com.example.sour_jonathan.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sour_jonathan.navigation.BarraCliente
import com.example.sour_jonathan.navigation.Routes
import com.example.sour_jonathan.navigation.irA
import com.example.sour_jonathan.ui.components.BotonPrimario
import com.example.sour_jonathan.ui.components.Cabecera
import com.example.sour_jonathan.ui.components.ChipIngrediente
import com.example.sour_jonathan.ui.components.MensajeAviso
import com.example.sour_jonathan.ui.components.TituloSeccion
import com.example.sour_jonathan.viewmodel.IngredientesViewModel

// Pantalla 2 del cliente: Mis ingredientes
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IngredientesScreen(
    navController: NavController,
    ingredientesViewModel: IngredientesViewModel = viewModel()
) {
    val ingredientes by ingredientesViewModel.ingredientes.collectAsState()
    val guardado by ingredientesViewModel.guardado.collectAsState()

    LaunchedEffect(guardado) {
        if (guardado) irA(navController, Routes.Recetas)
    }

    // Las categorías salen de los mismos ingredientes que envía el backend (sin repetir),
    // así, si el administrador agrega una categoría nueva en MySQL, aparece sola en pantalla
    val categorias = ingredientes.map { it.categoria }.distinct()

    Scaffold(
        topBar = { Cabecera(titulo = "Mis ingredientes") },
        bottomBar = { BarraCliente(navController, "Ingredientes") },
        containerColor = Color.White
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp)
        ) {
            for (categoria in categorias) {
                TituloSeccion(categoria)
                Spacer(modifier = Modifier.height(10.dp))

                // FlowRow: pone los chips uno al lado del otro y salta de línea si no caben
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (ingrediente in ingredientes.filter { it.categoria == categoria }) {
                        ChipIngrediente(
                            texto = ingrediente.nombre,
                            seleccionado = ingrediente.id in ingredientesViewModel.seleccionados,
                            onClick = { ingredientesViewModel.alternar(ingrediente.id) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(22.dp))
            }

            if (ingredientesViewModel.mensajeError != "") {
                MensajeAviso(ingredientesViewModel.mensajeError)
                Spacer(modifier = Modifier.height(12.dp))
            }

            BotonPrimario(texto = "Guardar ingredientes", onClick = { ingredientesViewModel.guardar() })
        }
    }
}
