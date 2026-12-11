package com.example.sour_jonathan.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sour_jonathan.ui.theme.GoldAccent
import com.example.sour_jonathan.ui.theme.Green40
import com.example.sour_jonathan.ui.theme.Green80
import com.example.sour_jonathan.ui.theme.GreenGrey40
import com.example.sour_jonathan.ui.theme.GreenGrey80
import com.example.sour_jonathan.ui.theme.Lime40

// Componentes que se repiten en todas las pantallas.
// Así el diseño es igual en toda la app y si cambias algo aquí, cambia en todas.

// Barra superior del Scaffold: "OUR SOUR" pequeño y el título grande
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Cabecera(titulo: String, subtitulo: String = "OUR SOUR") {
    TopAppBar(
        title = {
            Column {
                Text(
                    text = subtitulo,
                    color = Lime40,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Text(
                    text = titulo,
                    color = Color.White,
                    fontSize = 22.sp
                )
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = Green40)
    )
}

// Barra inferior de texto. La opción seleccionada va en negrita y con una rayita
@Composable
fun BarraInferior(opciones: List<String>, seleccionada: String, alPresionar: (String) -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color.White)
            .navigationBarsPadding()
    ) {
        HorizontalDivider(color = Green80)
        Row(
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp)
        ) {
            for (opcion in opciones) {
                val activa = opcion == seleccionada
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { alPresionar(opcion) }
                        .padding(8.dp)
                ) {
                    Text(
                        text = opcion,
                        fontSize = 13.sp,
                        color = if (activa) GreenGrey40 else Green40.copy(alpha = 0.6f),
                        fontWeight = if (activa) FontWeight.Bold else FontWeight.Normal
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Spacer(
                        modifier = Modifier
                            .width(18.dp)
                            .height(3.dp)
                            .background(if (activa) Green40 else Color.Transparent)
                    )
                }
            }
        }
    }
}

// Botón relleno (acción principal)
@Composable
fun BotonPrimario(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        colors = ButtonDefaults.buttonColors(containerColor = Green40, contentColor = Color.White),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(text = texto, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

// Botón con borde (acción secundaria)
@Composable
fun BotonSecundario(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.5.dp, Green40),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Green40),
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
    ) {
        Text(text = texto, fontWeight = FontWeight.Bold)
    }
}

// Caja de texto con su etiqueta arriba, como en el diseño
@Composable
fun CampoTexto(
    etiqueta: String,
    valor: String,
    onValueChange: (String) -> Unit,
    esPassword: Boolean = false,
    soloNumeros: Boolean = false
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(text = etiqueta, fontSize = 13.sp, color = Green40)
        Spacer(modifier = Modifier.height(4.dp))
        OutlinedTextField(
            value = valor,
            onValueChange = onValueChange,
            singleLine = true,
            shape = RoundedCornerShape(10.dp),
            visualTransformation = if (esPassword) PasswordVisualTransformation() else VisualTransformation.None,
            keyboardOptions = KeyboardOptions(
                keyboardType = when {
                    esPassword -> KeyboardType.Password
                    soloNumeros -> KeyboardType.Number
                    else -> KeyboardType.Text
                }
            ),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Green40,
                unfocusedBorderColor = Green80,
                focusedContainerColor = GreenGrey80.copy(alpha = 0.3f),
                unfocusedContainerColor = GreenGrey80.copy(alpha = 0.3f)
            ),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// Título de sección en mayúsculas: "DESTILADOS", "DETALLE: ..."
@Composable
fun TituloSeccion(texto: String) {
    Text(
        text = texto.uppercase(),
        fontSize = 12.sp,
        letterSpacing = 1.sp,
        color = Green40
    )
}

// Chip redondo para elegir ingredientes (relleno si está seleccionado)
@Composable
fun ChipIngrediente(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    val forma = RoundedCornerShape(50)
    Text(
        text = texto,
        color = if (seleccionado) Color.White else Green40,
        fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Normal,
        modifier = Modifier
            .clip(forma)
            .background(if (seleccionado) Green40 else Color.White)
            .border(1.dp, Green40, forma)
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 8.dp)
    )
}

// Etiqueta pequeña: "Stock 48", "100% compatible", "SOLICITADO".
// alerta = true usa el dorado de la paleta (ej: stock bajo)
@Composable
fun Insignia(texto: String, modifier: Modifier = Modifier, alerta: Boolean = false) {
    Text(
        text = texto,
        fontSize = 12.sp,
        color = GreenGrey40,
        textAlign = TextAlign.Center,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(if (alerta) GoldAccent else GreenGrey80)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    )
}

// Tarjeta blanca con borde verde claro. Si está seleccionada, el borde es más oscuro
@Composable
fun Tarjeta(
    seleccionada: Boolean = false,
    onClick: (() -> Unit)? = null,
    contenido: @Composable ColumnScope.() -> Unit
) {
    val forma = RoundedCornerShape(12.dp)
    var modificador = Modifier
        .fillMaxWidth()
        .clip(forma)
        .background(if (seleccionada) GreenGrey80.copy(alpha = 0.5f) else Color.White)
        .border(if (seleccionada) 2.dp else 1.dp, if (seleccionada) Green40 else Green80, forma)
    if (onClick != null) {
        modificador = modificador.clickable { onClick() }
    }
    Column(modifier = modificador.padding(14.dp), content = contenido)
}

// Mensaje de error / aviso con el dorado de la paleta
@Composable
fun MensajeAviso(texto: String) {
    Text(
        text = texto,
        color = GreenGrey40,
        fontWeight = FontWeight.Medium,
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(10.dp))
            .background(GoldAccent)
            .padding(12.dp)
    )
}

// Botón flotante para leer el código QR
@Composable
fun BotonQr(onClick: () -> Unit) {
    FloatingActionButton(
        onClick = onClick,
        containerColor = Green40,
        contentColor = Color.White,
        shape = RoundedCornerShape(16.dp)
    ) {
        Text(text = "QR", fontWeight = FontWeight.Bold, fontSize = 18.sp)
    }
}
