package com.example.tareasroom.domain.repository

import com.example.tareasroom.data.local.TagEntity
import com.example.tareasroom.dao.TaskDao
import com.example.tareasroom.data.local.TaskEntity
import com.example.tareasroom.data.local.TaskTagCrossRef
import com.example.tareasroom.data.local.TaskWithTags
import kotlinx.coroutines.flow.Flow

class TaskRepository(private val dao: TaskDao) {
    val tareas: Flow<List<TaskWithTags>> = dao.getTareasConEtiquetas()
    val etiquetas: Flow<List<TagEntity>> = dao.getEtiquetas()

    fun obtenerTarea(id: Long): Flow<TaskWithTags?> = dao.getTareaConEtiquetas(id)

    suspend fun guardarTarea(tarea: TaskEntity, etiquetasIds: List<Long>) {
        val id = if (tarea.id == 0L) {
            dao.insertarTarea(tarea)
        } else {
            dao.actualizarTarea(tarea)
            tarea.id
        }
        dao.eliminarEtiquetasDeTarea(id)
        etiquetasIds.forEach { tagId ->
            dao.asociarEtiqueta(TaskTagCrossRef(taskId = id, tagId = tagId))
        }
    }

    suspend fun cambiarEstado(tarea: TaskEntity) {
        dao.actualizarTarea(tarea.copy(completada = !tarea.completada))
    }

    suspend fun eliminarTarea(tarea: TaskEntity) {
        dao.eliminarEtiquetasDeTarea(tarea.id)
        dao.eliminarTarea(tarea)
    }

    suspend fun crearEtiqueta(nombre: String) {
        val limpio = nombre.trim()
        if (limpio.isNotEmpty()) {
            dao.insertarEtiqueta(TagEntity(nombre = limpio))
        }
    }

    suspend fun eliminarEtiqueta(etiqueta: TagEntity) {
        dao.eliminarRelacionesDeEtiqueta(etiqueta.id)
        dao.eliminarEtiqueta(etiqueta)
    }
}
