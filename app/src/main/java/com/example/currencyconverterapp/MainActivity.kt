package com.example.conversormoedas

import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.material3.Button
import androidx.compose.ui.text.input.KeyboardOptions
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.TextStyle

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ConversorScreen()
        }
    }
}

@Composable
fun ConversorScreen() {
    var valor by remember { mutableStateOf("") }
    var resultado by remember { mutableStateOf("") }
    var moedaOrigem by remember { mutableStateOf("BRL") }
    var moedaDestino by remember { mutableStateOf("USD") }

    val taxaCambio: Map<Pair<String, String>, Double> = mapOf(
        Pair("BRL", "USD") to 0.19,
        Pair("USD", "BRL") to 5.30,
        Pair("BRL", "EUR") to 0.18,
        Pair("EUR", "BRL") to 5.50,
        Pair("USD", "EUR") to 0.94,
        Pair("EUR", "USD") to 1.06
    )

    // Função de conversão
    fun converter() {
        try {
            val valorNumerico = valor.toDouble()
            val taxa = taxaCambio[Pair(moedaOrigem, moedaDestino)] ?: 1.0
            val valorConvertido = valorNumerico * taxa
            resultado = String.format("%.2f", valorConvertido)
        } catch (e: Exception) {
            Toast.makeText(LocalContext.current, "Valor inválido", Toast.LENGTH_SHORT).show()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Entrada de valor
        BasicTextField(
            value = valor,
            onValueChange = { valor = it },
            keyboardOptions = KeyboardOptions.Default.copy(
                keyboardType = KeyboardType.Number,
                imeAction = ImeAction.Done
            ),
            textStyle = TextStyle(fontSize = 18.sp),
            modifier = Modifier.fillMaxWidth().padding(8.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Seleção de moedas de origem e destino
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            DropdownMenuComponent(selectedItem = moedaOrigem, onItemSelected = { moedaOrigem = it }, items = listOf("BRL", "USD", "EUR"))
            DropdownMenuComponent(selectedItem = moedaDestino, onItemSelected = { moedaDestino = it }, items = listOf("BRL", "USD", "EUR"))
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Botão de conversão
        Button(onClick = { converter() }) {
            Text("Converter")
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Resultado
        Text("Resultado: $resultado")
    }
}

@Composable
fun DropdownMenuComponent(selectedItem: String, onItemSelected: (String) -> Unit, items: List<String>) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = it }) {
        OutlinedTextField(
            value = selectedItem,
            onValueChange = {},
            label = { Text("Moeda") },
            readOnly = true,
            trailingIcon = {
                IconButton(onClick = { expanded = !expanded }) {
                    Icon(Icons.Default.ArrowDropDown, contentDescription = null)
                }
            },
            modifier = Modifier.menuAnchor()
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            items.forEach { item ->
                DropdownMenuItem(onClick = {
                    onItemSelected(item)
                    expanded = false
                }) {
                    Text(text = item)
                }
            }
        }
    }
}
