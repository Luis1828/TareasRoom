package com.example.tareasroom.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.tareasroom.data.local.TaskEntity
import com.example.tareasroom.data.local.TaskWithTags

@Composable
fun TaskDetailScreen(
    taskId: Long,
    tareas: List<TaskWithTags>,
    onEditar: (Long) -> Unit,
    onEliminar: (TaskEntity) -> Unit,
    onVolver: () -> Unit
) {
    val item = tareas.firstOrNull { it.tarea.id == taskId }

    if (item == null) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text("No se encontró la tarea")
            Button(onClick = onVolver) { Text("Volver") }
        }
        return
    }

    val tarea = item.tarea

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Text("Detalle de tarea", style = MaterialTheme.typography.headlineMedium)

        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(colorPrioridad(tarea.prioridad))
            )
            Text(
                text = tarea.titulo,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(start = 8.dp)
            )
        }

        Text("Descripción: ${tarea.descripcion.ifBlank { "Sin descripción" }}")
        Text("Prioridad: ${tarea.prioridad}")
        Text(if (tarea.completada) "Estado: completada" else "Estado: pendiente")
        Text("Fecha de vencimiento: ${tarea.fechaVencimiento?.formatearFecha() ?: "Sin fecha"}")
        Text("Fecha de creación: ${tarea.fechaCreacion.formatearFecha()}")
        Text("Etiquetas: ${item.etiquetas.joinToString { it.nombre }.ifBlank { "Sin etiquetas" }}")

        Spacer(modifier = Modifier.height(12.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(onClick = { onEditar(tarea.id) }) { Text("Editar") }
            TextButton(onClick = {
                onEliminar(tarea)
                onVolver()
            }) {
                Text("Eliminar")
            }
            TextButton(onClick = onVolver) { Text("Volver") }
        }
    }
}
