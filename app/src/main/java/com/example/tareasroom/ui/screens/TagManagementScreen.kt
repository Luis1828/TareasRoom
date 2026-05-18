package com.example.tareasroom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tareasroom.data.local.TagEntity

@Composable
fun TagManagementScreen(
    etiquetas: List<TagEntity>,
    onCrear: (String) -> Unit,
    onEliminar: (TagEntity) -> Unit,
    onVolver: () -> Unit
) {
    var nombre by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Gestión de etiquetas", style = MaterialTheme.typography.headlineMedium)

        OutlinedTextField(
            value = nombre,
            onValueChange = { nombre = it },
            label = { Text("Nombre de etiqueta") },
            modifier = Modifier.fillMaxWidth()
        )

        Button(onClick = {
            onCrear(nombre)
            nombre = ""
        }) {
            Text("Crear etiqueta")
        }

        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            items(etiquetas) { etiqueta ->
                Card(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(etiqueta.nombre)
                        TextButton(onClick = { onEliminar(etiqueta) }) {
                            Text("Eliminar")
                        }
                    }
                }
            }
        }

        TextButton(onClick = onVolver) {
            Text("Volver")
        }
    }
}
