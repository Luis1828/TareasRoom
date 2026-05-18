package com.example.tareasroom.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tareas")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val titulo: String,
    val descripcion: String = "",
    val fechaVencimiento: Long? = null,
    val prioridad: String = Prioridad.MEDIA.name,
    val completada: Boolean = false,
    val fechaCreacion: Long = System.currentTimeMillis()
)
