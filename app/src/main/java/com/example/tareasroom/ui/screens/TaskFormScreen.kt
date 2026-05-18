package com.example.tareasroom.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tareasroom.data.local.Prioridad
import com.example.tareasroom.data.local.TagEntity
import com.example.tareasroom.data.local.TaskEntity
import com.example.tareasroom.data.local.TaskWithTags

@Composable
fun TaskFormScreen(
    taskId: Long,
    tareas: List<TaskWithTags>,
    etiquetas: List<TagEntity>,
    onGuardar: (TaskEntity, List<Long>) -> Unit,
    onVolver: () -> Unit
) {
    val existente = tareas.firstOrNull { it.tarea.id == taskId }

    var titulo by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var fechaTexto by remember { mutableStateOf("") }
    var prioridad by remember { mutableStateOf(Prioridad.MEDIA.name) }
    var completada by remember { mutableStateOf(false) }
    var fechaCreacion by remember { mutableStateOf(System.currentTimeMillis()) }
    var error by remember { mutableStateOf("") }
    val etiquetasSeleccionadas = remember { mutableStateListOf<Long>() }

    LaunchedEffect(existente) {
        existente?.let {
            titulo = it.tarea.titulo
            descripcion = it.tarea.descripcion
            fechaTexto = it.tarea.fechaVencimiento?.formatearFecha() ?: ""
            prioridad = it.tarea.prioridad
            completada = it.tarea.completada
            fechaCreacion = it.tarea.fechaCreacion
            etiquetasSeleccionadas.clear()
            etiquetasSeleccionadas.addAll(it.etiquetas.map { tag -> tag.id })
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = if (taskId == 0L) "Nueva tarea" else "Editar tarea",
            style = MaterialTheme.typography.headlineMedium
        )

        OutlinedTextField(
            value = titulo,
            onValueChange = { titulo = it },
            label = { Text("Título obligatorio") },
            modifier = Modifier.fillMaxWidth()
        )

        OutlinedTextField(
            value = descripcion,
            onValueChange = { descripcion = it },
            label = { Text("Descripción opcional") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 3
        )

        OutlinedTextField(
            value = fechaTexto,
            onValueChange = { fechaTexto = it },
            label = { Text("Fecha vencimiento yyyy-MM-dd") },
            modifier = Modifier.fillMaxWidth()
        )

        Text("Prioridad", fontWeight = FontWeight.Bold)
        Prioridad.values().forEach { item ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                RadioButton(
                    selected = prioridad == item.name,
                    onClick = { prioridad = item.name }
                )
                Text(item.name)
            }
        }

        Text("Etiquetas", fontWeight = FontWeight.Bold)
        if (etiquetas.isEmpty()) {
            Text("Aún no existen etiquetas. Créelas desde la pantalla Etiquetas.")
        } else {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                etiquetas.forEach { tag ->
                    FilterChip(
                        selected = etiquetasSeleccionadas.contains(tag.id),
                        onClick = {
                            if (etiquetasSeleccionadas.contains(tag.id)) {
                                etiquetasSeleccionadas.remove(tag.id)
                            } else {
                                etiquetasSeleccionadas.add(tag.id)
                            }
                        },
                        label = { Text(tag.nombre) }
                    )
                }
            }
        }

        if (error.isNotEmpty()) {
            Text(error, color = MaterialTheme.colorScheme.error)
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (titulo.isBlank()) {
                        error = "El título es obligatorio."
                        return@Button
                    }
                    val fecha = fechaTexto.parseFecha()
                    val tarea = TaskEntity(
                        id = taskId,
                        titulo = titulo.trim(),
                        descripcion = descripcion.trim(),
                        fechaVencimiento = fecha,
                        prioridad = prioridad,
                        completada = completada,
                        fechaCreacion = fechaCreacion
                    )
                    onGuardar(tarea, etiquetasSeleccionadas.toList())
                    onVolver()
                }
            ) {
                Text("Guardar")
            }
            AssistChip(onClick = onVolver, label = { Text("Cancelar") })
        }
    }
}
