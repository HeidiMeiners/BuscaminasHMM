package com.example.buscaminas

import android.os.Bundle
import android.widget.Button
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.buscaminas.ui.theme.BuscaminasTheme
import kotlin.random.Random

class MainActivity : ComponentActivity() {
    @OptIn(ExperimentalMaterial3Api::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            BuscaminasTheme {
                Scaffold(modifier = Modifier.fillMaxSize(),
                    topBar = { TopAppBar(title={Text("Buscaminas")}) }) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding),
                        mensaje= {mensaje()}
                    )
                }
            }
        }
    }

    fun mensaje(){
        Toast.makeText(this,"Bien", Toast.LENGTH_SHORT).show()
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier, mensaje : ()->Unit) {
    var columnas=7
    var filas=11

    var racha = remember { mutableStateOf(0) }
    var verVictoria = remember { mutableStateOf(false) }

    var estadoBotones = remember {
        List(filas * columnas) { mutableStateOf(true) }
    }
    var minas = remember {
        List(filas * columnas) { mutableStateOf(asignaMina()) }
    }
    var verAlerta = remember {
        mutableStateOf(false)
    }

    if(verAlerta.value){
        AlertDialog(onDismissRequest = {
            verAlerta.value = false
        }, title = { Text(text = "Perdiste") }, text = { Text(text =
            "Encontraste una mina")
        }, confirmButton = {
            Button(onClick = {
                verAlerta.value = false
                estadoBotones.forEach { it.value = true }
                minas.forEach { it.value = asignaMina() }
            }) {
                Text(text = "Reiniciar juego")
            }
        })
        if(verAlerta.value){
            AlertDialog(
                onDismissRequest = {
                    verAlerta.value = false
                },
                title = { Text(text = "Perdiste") },
                text = { Text(text = "Encontraste una mina") },
                confirmButton = {
                    Button(onClick = {
                        verAlerta.value = false
                        racha.value = 0
                        estadoBotones.forEach { it.value = true }
                        minas.forEach { it.value = asignaMina() }
                    }) {
                        Text(text = "Reiniciar juego")
                    }
                }
            )
        }
        if(verVictoria.value){
            AlertDialog(
                onDismissRequest = { verVictoria.value = false },
                title = { Text(text = "¡Ganaste!") },
                text = { Text(text = "Destapaste 10 casillas sin minas") },
                confirmButton = {
                    Button(onClick = {
                        verVictoria.value = false
                        racha.value = 0
                        estadoBotones.forEach { it.value = true }
                        minas.forEach { it.value = asignaMina() }
                    }) {
                        Text("Reiniciar juego")
                    }
                }
            )
        }
    }

    Column(modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
        for(i in 0 until filas){
            Row(modifier= Modifier.fillMaxSize().weight(1f)){
                for(j in 0 until columnas){
                    val index = i*columnas+j
                    Column(modifier= Modifier.fillMaxSize().weight(1f).padding(2.dp)) {
                        Button(onClick = {
                            estadoBotones[index].value=false
                             if(!minas[index].value){
                                 racha.value++
                                 mensaje()

                                 if(racha.value == 10){
                                     verVictoria.value = true
                                 }
                             }
                             else{
                                 racha.value = 0
                                 verAlerta.value = true
                             }},
                            shape= RectangleShape,
                            modifier= Modifier.fillMaxSize(),
                            enabled = estadoBotones[index].value
                        ){
                            Text(if(!estadoBotones[index].value && minas[index].value)
                                "O" else "X",
                                style = TextStyle(fontSize = 24.sp),
                                color = if (!estadoBotones[index].value && minas[index].value)
                                    Color.Red else Color.Black
                            )

                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    BuscaminasTheme {
        Scaffold(modifier = Modifier.fillMaxSize(),
            topBar = { TopAppBar(title={Text("Buscaminas")}) }) { innerPadding ->
            Greeting(
                name = "Android",
                modifier = Modifier.padding(innerPadding),
                mensaje= {}
            )
        }
    }
}

fun asignaMina(): Boolean{
    val numeroRandom = java.util.Random().nextInt(10)
    return (numeroRandom>7)
}