package com.example.sour_jonathan.view

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.sour_jonathan.navigation.BarraAcceso
import com.example.sour_jonathan.navigation.Routes
import com.example.sour_jonathan.navigation.irA
import com.example.sour_jonathan.navigation.irYLimpiar
import com.example.sour_jonathan.ui.components.BotonPrimario
import com.example.sour_jonathan.ui.components.Cabecera
import com.example.sour_jonathan.ui.components.CampoTexto
import com.example.sour_jonathan.ui.components.MensajeAviso
import com.example.sour_jonathan.ui.theme.Green40
import com.example.sour_jonathan.viewmodel.LoginViewmodel

@Composable
fun LoginScreen(
    navController: NavController,
    loginViewmodel: LoginViewmodel = viewModel()
) {
    // La pantalla observa la variable pública del ViewModel
    val loginCorrecto by loginViewmodel.loginCorrecto.collectAsState()

    // Cuando loginCorrecto cambia a true, navegamos (cliente -> Recetas, admin -> Catálogo)
    LaunchedEffect(loginCorrecto) {
        if (loginCorrecto) {
            if (loginViewmodel.esAdmin.value) irYLimpiar(navController, Routes.Catalogo)
            else irYLimpiar(navController, Routes.Recetas)
        }
    }

    Scaffold(
        topBar = { Cabecera(titulo = "Iniciar sesión") },
        bottomBar = { BarraAcceso(navController, "Ingresar") },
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
                etiqueta = "Correo",
                valor = loginViewmodel.mail,
                onValueChange = { loginViewmodel.cambiarMail(it) }
            )
            CampoTexto(
                etiqueta = "Contraseña",
                valor = loginViewmodel.pass,
                onValueChange = { loginViewmodel.cambiarPass(it) },
                esPassword = true
            )

            // Mensaje del backend: "Correo o contraseña incorrectos" o "No se pudo conectar con el servidor"
            if (loginViewmodel.mensajeError != "") {
                MensajeAviso(loginViewmodel.mensajeError)
            }

            Spacer(modifier = Modifier.height(4.dp))
            if (loginViewmodel.cargando) {
                Text(text = "Conectando con el servidor…", color = Green40)
            }
            BotonPrimario(texto = "Ingresar", onClick = { loginViewmodel.login() })

            // "¿No tienes una cuenta? Regístrate"
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(text = "¿No tienes una cuenta?", color = Green40)
                TextButton(onClick = { irA(navController, Routes.Registro) }) {
                    Text(text = "Regístrate", fontWeight = FontWeight.Bold, color = Green40)
                }
            }
        }
    }
}
