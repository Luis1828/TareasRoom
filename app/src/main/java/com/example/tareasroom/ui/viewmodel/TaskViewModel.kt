package com.example.tareasroom.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tareasroom.data.local.AppDatabase
import com.example.tareasroom.data.local.TagEntity
import com.example.tareasroom.data.local.TaskEntity
import com.example.tareasroom.domain.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch

class TaskViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = TaskRepository(
        AppDatabase.getDatabase(application).taskDao()
    )

    private val _uiState = MutableStateFlow(TaskUiState())
    val uiState: StateFlow<TaskUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(repository.tareas, repository.etiquetas) { tareas, etiquetas ->
                TaskUiState(
                    tareas = tareas,
                    etiquetas = etiquetas,
                    cargando = false
                )
            }.collect { estado ->
                _uiState.value = estado
            }
        }
    }

    fun guardarTarea(tarea: TaskEntity, etiquetasIds: List<Long>) {
        viewModelScope.launch {
            repository.guardarTarea(tarea, etiquetasIds)
        }
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setFilterEstado(completada: Boolean?) {
        _uiState.value = _uiState.value.copy(filterEstado = completada)
    }

    fun setFilterPrioridad(prioridad: String?) {
        _uiState.value = _uiState.value.copy(filterPrioridad = prioridad)
    }

    fun setFilterTag(tagId: Long?) {
        _uiState.value = _uiState.value.copy(filterTagId = tagId)
    }

    fun setSortOrder(order: SortOrder) {
        _uiState.value = _uiState.value.copy(sortOrder = order)
    }

    fun cambiarEstado(tarea: TaskEntity) {
        viewModelScope.launch {
            repository.cambiarEstado(tarea)
        }
    }

    fun eliminarTarea(tarea: TaskEntity) {
        viewModelScope.launch {
            repository.eliminarTarea(tarea)
        }
    }

    fun crearEtiqueta(nombre: String) {
        viewModelScope.launch {
            repository.crearEtiqueta(nombre)
        }
    }

    fun eliminarEtiqueta(etiqueta: TagEntity) {
        viewModelScope.launch {
            repository.eliminarEtiqueta(etiqueta)
        }
    }
}
