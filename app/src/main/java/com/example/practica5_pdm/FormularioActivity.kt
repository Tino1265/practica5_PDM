package com.example.practica5_pdm

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.room.util.TableInfo
import com.example.practica5_pdm.ui.theme.Practica5_PDMTheme

class FormularioActivity: ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val activity = LocalContext.current
            Practica5_PDMTheme() {
                Scaffold(modifier = Modifier.fillMaxSize(),
                    contentColor = Color.Black) {innerPadding->
                    FormularioMatriz(iniciarJuego = {fil,col->
                        val intent = Intent(this,NumberMatchActivity::class.java)
                        intent.putExtra("filas",fil.toString());
                        intent.putExtra("columnas",col.toString())
                        (activity as? android.app.Activity)?.finish()
                        startActivity(intent)
                    }, modifier = Modifier.padding(innerPadding))
                }
            }
        }
    }
}

@Composable
fun FormularioMatriz(iniciarJuego:(fil:Int,Col: Int)-> Unit, miViewModel: NumberMatchViewModel = viewModel(), modifier: Modifier){
    var error by rememberSaveable { mutableStateOf(false) }
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center){
        Column(verticalArrangement = Arrangement.spacedBy(15.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text("Ingrese la cantidad de columnas y filas", color = Color.White, fontSize = 15.sp)
            OutlinedTextField(
                value = miViewModel.filas.collectAsState().value,
                onValueChange = {miViewModel.modificarFilas(it)},
                label = {Text("Filas")},
                placeholder = {Text("Ingresar Filas")}
            )
            OutlinedTextField(
                value = miViewModel.columnas.collectAsState().value,
                onValueChange = {miViewModel.modificarColumnas(it)},
                label = {Text("Columnas")},
                placeholder = {Text("Ingresar Columnas")}
            )
            Button(onClick = {
                val filas = miViewModel.filas.value;
                val columnas = miViewModel.columnas.value;
                if(filas.toIntOrNull() == null || columnas.toIntOrNull()==null){
                    error = true
                }else{
                    iniciarJuego(filas.toInt(),columnas.toInt())
                    error = false;
                }
            }, colors = ButtonDefaults.buttonColors(
                containerColor = Color.Red,
                contentColor = Color.White
            )) {Text("Enviar")}
            if(error){
                Text("El valor debe ser numerico",
                    modifier= Modifier.background(Color.Red, RoundedCornerShape(10.dp)).padding(20.dp),
                    color = Color.White)
            }
        }
    }
}