package com.example.tareasroom.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tareasroom.data.local.Prioridad
import com.example.tareasroom.data.local.TaskEntity
import com.example.tareasroom.data.local.TaskWithTags
import com.example.tareasroom.ui.viewmodel.SortOrder
import com.example.tareasroom.ui.viewmodel.TaskUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskListScreen(
    state: TaskUiState,
    onSearchQueryChange: (String) -> Unit,
    onFilterEstadoChange: (Boolean?) -> Unit,
    onFilterPrioridadChange: (String?) -> Unit,
    onFilterTagChange: (Long?) -> Unit,
    onSortOrderChange: (SortOrder) -> Unit,
    onNuevaTarea: () -> Unit,
    onVerDetalle: (Long) -> Unit,
    onEditar: (Long) -> Unit,
    onCambiarEstado: (TaskEntity) -> Unit,
    onEtiquetas: () -> Unit
) {
    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = onNuevaTarea) {
                Text("+", fontSize = 24.sp)
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Mis tareas", style = MaterialTheme.typography.headlineMedium)
                Button(onClick = onEtiquetas) {
                    Text("Etiquetas")
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = state.searchQuery,
                onValueChange = onSearchQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Buscar tareas por título...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                FilterChipsRow(state, onFilterEstadoChange, onFilterPrioridadChange, onFilterTagChange)
                Spacer(modifier = Modifier.weight(1f))
                SortMenu(state.sortOrder, onSortOrderChange)
            }

            Spacer(modifier = Modifier.height(12.dp))

            val tareas = state.tareasFiltradas
            if (tareas.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No se encontraron tareas")
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    items(tareas) { item ->
                        TaskItemCard(
                            item = item,
                            onVerDetalle = { onVerDetalle(item.tarea.id) },
                            onEditar = { onEditar(item.tarea.id) },
                            onCambiarEstado = { onCambiarEstado(item.tarea) }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FilterChipsRow(
    state: TaskUiState,
    onFilterEstado: (Boolean?) -> Unit,
    onFilterPrioridad: (String?) -> Unit,
    onFilterTag: (Long?) -> Unit
) {
    var showFilters by remember { mutableStateOf(false) }

    Row(verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = { showFilters = !showFilters }) {
            Text(
                text = "☰",
                color = if (showFilters) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }

        if (showFilters) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 4.dp)
            ) {
                item {
                    FilterChip(
                        selected = state.filterEstado == null,
                        onClick = { onFilterEstado(null) },
                        label = { Text("Todas") }
                    )
                }
                item {
                    FilterChip(
                        selected = state.filterEstado == false,
                        onClick = { onFilterEstado(false) },
                        label = { Text("Pendientes") }
                    )
                }
                item {
                    FilterChip(
                        selected = state.filterEstado == true,
                        onClick = { onFilterEstado(true) },
                        label = { Text("Completadas") }
                    )
                }
                Prioridad.values().forEach { p ->
                    item {
                        FilterChip(
                            selected = state.filterPrioridad == p.name,
                            onClick = { onFilterPrioridad(if (state.filterPrioridad == p.name) null else p.name) },
                            label = { Text(p.name) }
                        )
                    }
                }
                state.etiquetas.forEach { tag ->
                    item {
                        FilterChip(
                            selected = state.filterTagId == tag.id,
                            onClick = { onFilterTag(if (state.filterTagId == tag.id) null else tag.id) },
                            label = { Text(tag.nombre) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SortMenu(currentOrder: SortOrder, onOrderChange: (SortOrder) -> Unit) {
    var expanded by remember { mutableStateOf(false) }

    Box {
        IconButton(onClick = { expanded = true }) {
            Text(
                text = "↕",
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            SortOrder.values().forEach { order ->
                DropdownMenuItem(
                    text = { 
                        val label = when(order) {
                            SortOrder.FECHA_VENCIMIENTO -> "Fecha de vencimiento"
                            SortOrder.FECHA_CREACION -> "Fecha de creación"
                            SortOrder.PRIORIDAD -> "Prioridad"
                            SortOrder.TITULO -> "Título"
                        }
                        Text(label) 
                    },
                    onClick = {
                        onOrderChange(order)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun TaskItemCard(
    item: TaskWithTags,
    onVerDetalle: () -> Unit,
    onEditar: () -> Unit,
    onCambiarEstado: () -> Unit
) {
    val tarea = item.tarea
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onVerDetalle() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (tarea.completada) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f) else MaterialTheme.colorScheme.surface
        )
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .background(colorPrioridad(tarea.prioridad))
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 10.dp)
                ) {
                    Text(
                        tarea.titulo, 
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Vence: ${tarea.fechaVencimiento?.formatearFecha() ?: "Sin fecha"}", fontSize = 12.sp)
                }
                Checkbox(checked = tarea.completada, onCheckedChange = { onCambiarEstado() })
            }

            if (item.etiquetas.isNotEmpty()) {
                Spacer(modifier = Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    item.etiquetas.forEach { tag ->
                        Surface(
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text(
                                tag.nombre, 
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSecondaryContainer
                            )
                        }
                    }
                }
            }

            Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                TextButton(onClick = onEditar) { Text("Editar") }
            }
        }
    }
}

fun colorPrioridad(prioridad: String): Color {
    return when (prioridad) {
        Prioridad.ALTA.name -> Color(0xFFD32F2F)
        Prioridad.MEDIA.name -> Color(0xFFFFA000)
        else -> Color(0xFF388E3C)
    }
}
