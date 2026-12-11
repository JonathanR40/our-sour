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
import com.example.sour_jonathan.navigation.BarraAcceso
import com.example.sour_jonathan.navigation.Routes
import com.example.sour_jonathan.navigation.irA
import com.example.sour_jonathan.navigation.irYLimpiar
import com.example.sour_jonathan.ui.components.BotonPrimario
import com.example.sour_jonathan.ui.components.BotonSecundario
import com.example.sour_jonathan.ui.components.Cabecera
import com.example.sour_jonathan.ui.components.CampoTexto
import com.example.sour_jonathan.ui.components.MensajeAviso
import com.example.sour_jonathan.viewmodel.RegistroViewModel
import androidx.compose.material3.Text
import com.example.sour_jonathan.ui.theme.Green40

// Pantalla 1 del cliente: Crear cuenta
@Composable
fun RegistroScreen(
    navController: NavController,
    registroViewModel: RegistroViewModel = viewModel()
) {
    val registroCorrecto by registroViewModel.registroCorrecto.collectAsState()

    // Cuenta creada -> elegir ingredientes
    LaunchedEffect(registroCorrecto) {
        if (registroCorrecto) irYLimpiar(navController, Routes.Ingredientes)
    }

    Scaffold(
        topBar = { Cabecera(titulo = "Crear cuenta") },
        bottomBar = { BarraAcceso(navController, "Registro") },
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
                etiqueta = "RUT",
                valor = registroViewModel.rut,
                onValueChange = { registroViewModel.cambiarRut(it) }
            )
            CampoTexto(
                etiqueta = "Nombre completo",
                valor = registroViewModel.nombre,
                onValueChange = { registroViewModel.cambiarNombre(it) }
            )
            CampoTexto(
                etiqueta = "Correo",
                valor = registroViewModel.mail,
                onValueChange = { registroViewModel.cambiarMail(it) }
            )
            CampoTexto(
                etiqueta = "Contraseña",
                valor = registroViewModel.pass,
                onValueChange = { registroViewModel.cambiarPass(it) },
                esPassword = true
            )

            if (registroViewModel.mensajeError != "") {
                MensajeAviso(registroViewModel.mensajeError)
            }

            Spacer(modifier = Modifier.height(4.dp))
            if (registroViewModel.cargando) {
                Text(text = "Creando tu cuenta…", color = Green40)
            }
            BotonPrimario(texto = "Crear cuenta", onClick = { registroViewModel.usuarioAlmacenar() })
            BotonSecundario(texto = "Ya tengo cuenta", onClick = { irA(navController, Routes.Login) })
        }
    }
}
