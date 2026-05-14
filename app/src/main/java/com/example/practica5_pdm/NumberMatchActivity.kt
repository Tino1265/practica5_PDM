package com.example.practica5_pdm

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.practica5_pdm.ui.theme.Practica5_PDMTheme
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.layout.ModifierLocalBeyondBoundsLayout
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.width
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import kotlinx.coroutines.flow.compose

class NumberMatchActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val filas = intent.getStringExtra("filas")
        val columnas = intent.getStringExtra("columnas")
        setContent {
            Practica5_PDMTheme() {
                Scaffold(Modifier.fillMaxSize()
                    , contentColor = Color.Black) { innerPadding ->
                    if(filas?.toIntOrNull() != null&& columnas?.toIntOrNull() !=null){
                    dibujarMatriz(filas.toInt(),columnas.toInt(),modifier = Modifier.padding(innerPadding
                    ))
                        }
                }
            }
        }
    }
}

@Composable
fun dibujarMatriz(
    filas: Int,
    columnas: Int,
    miViewModel: NumberMatchViewModel = viewModel(),
    modifier: Modifier = Modifier
) {
    LaunchedEffect(Unit) {
        miViewModel.generarTablero(filas, columnas)
    }

    val tablero by miViewModel.tablero.collectAsState()
    val matchesEncontrados by miViewModel.matchesEncontrados.collectAsState()
    val matchesPendientes by miViewModel.matchesPendientes.collectAsState()
    val juegoTerminado by miViewModel.juegoTerminado.collectAsState()
    val pista by miViewModel.pista.collectAsState()

    if (tablero.isEmpty()) return

    if (juegoTerminado) {
        val context = LocalContext.current;
        AlertDialog(
            onDismissRequest = {},
            title = { Text("¡Juego terminado!") },
            text = { Text("No hay más movimientos posibles.\nMatches encontrados: $matchesEncontrados") },
            confirmButton = {
                Row() {
                    Button(onClick = { miViewModel.generarTablero(filas, columnas) }) {
                        Text("Nueva partida")
                    }
                    Spacer(Modifier.width(10.dp))
                    Button(onClick = { (context as? android.app.Activity)?.finish() })
                    { Text("Salir") }
                }
            }
        )
    }

    Column(modifier = modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF1565C0))
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Encontrados", color = Color.White, fontSize = 11.sp)
                Text("$matchesEncontrados", color = Color.White,
                    fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("Pendientes", color = Color.White, fontSize = 11.sp)
                Text("$matchesPendientes", color = Color.White,
                    fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
            Button(
                onClick = { miViewModel.darPista() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFFFC107))
            ) {
                Text("Pista", color = Color.Black, fontSize = 12.sp)
            }
            Button(
                onClick = { miViewModel.deshacer() },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFEF5350))
            ) {
                Text("Deshacer", color = Color.White, fontSize = 12.sp)
            }
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .weight(1f),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth(0.98f)
                    .wrapContentHeight()
                    .background(Color.Black)
                    .border(2.dp, Color.Black)
            ) {
                for (fila in 0 until filas) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        for (columna in 0 until columnas) {
                            val casilla = tablero[fila][columna]
                            val esPista = pista?.first == Pair(fila, columna)
                                    || pista?.second == Pair(fila, columna)

                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .background(
                                        when {
                                            casilla.emparejado -> Color(0xFFE0E0E0)
                                            esPista -> Color(0xFFFFF176)
                                            casilla.seleccionada -> Color(0xFF90CAF9)
                                            else -> Color.White
                                        }
                                    )
                                    .border(0.5.dp, Color.Black.copy(alpha = 0.2f))
                                    .clickable {
                                        if (!casilla.emparejado) {
                                            miViewModel.seleccionarCasilla(fila, columna)
                                            miViewModel.limpiarPista()
                                        }
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (!casilla.emparejado) {
                                    Text(
                                        text = "${casilla.valor}",
                                        color = when {
                                            esPista -> Color(0xFFF57F17)
                                            casilla.seleccionada -> Color(0xFF1565C0)
                                            else -> Color.Black
                                        },
                                        fontSize = 16.sp,
                                        fontWeight = if (casilla.seleccionada || esPista)
                                            FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}