package com.example.tareasroom.ui.viewmodel

import com.example.tareasroom.data.local.TagEntity
import com.example.tareasroom.data.local.TaskWithTags

enum class SortOrder {
    FECHA_VENCIMIENTO, FECHA_CREACION, PRIORIDAD, TITULO
}

data class TaskUiState(
    val tareas: List<TaskWithTags> = emptyList(),
    val etiquetas: List<TagEntity> = emptyList(),
    val cargando: Boolean = true,

    val searchQuery: String = "",
    val filterEstado: Boolean? = null,
    val filterPrioridad: String? = null,
    val filterTagId: Long? = null,

    val sortOrder: SortOrder = SortOrder.FECHA_CREACION
) {
    val tareasFiltradas: List<TaskWithTags>
        get() {
            return tareas.filter { item ->
                val matchQuery = item.tarea.titulo.contains(searchQuery, ignoreCase = true)
                val matchEstado = filterEstado == null || item.tarea.completada == filterEstado
                val matchPrioridad = filterPrioridad == null || item.tarea.prioridad == filterPrioridad
                val matchTag = filterTagId == null || item.etiquetas.any { it.id == filterTagId }
                
                matchQuery && matchEstado && matchPrioridad && matchTag
            }.sortedWith { a, b ->
                when (sortOrder) {
                    SortOrder.FECHA_VENCIMIENTO -> {
                        val d1 = a.tarea.fechaVencimiento ?: Long.MAX_VALUE
                        val d2 = b.tarea.fechaVencimiento ?: Long.MAX_VALUE
                        d1.compareTo(d2)
                    }
                    SortOrder.FECHA_CREACION -> b.tarea.fechaCreacion.compareTo(a.tarea.fechaCreacion)
                    SortOrder.PRIORIDAD -> {
                        val p1 = prioridadToInt(a.tarea.prioridad)
                        val p2 = prioridadToInt(b.tarea.prioridad)
                        p1.compareTo(p2)
                    }
                    SortOrder.TITULO -> a.tarea.titulo.lowercase().compareTo(b.tarea.titulo.lowercase())
                }
            }
        }

    private fun prioridadToInt(prioridad: String): Int {
        return when (prioridad) {
            "ALTA" -> 1
            "MEDIA" -> 2
            "BAJA" -> 3
            else -> 4
        }
    }
}
