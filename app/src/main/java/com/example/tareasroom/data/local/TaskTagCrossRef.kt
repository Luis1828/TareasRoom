package com.example.tareasroom.data.local

import androidx.room.Entity
import androidx.room.Index

@Entity(
    tableName = "tarea_etiqueta",
    primaryKeys = ["taskId", "tagId"],
    indices = [Index("tagId")]
)
data class TaskTagCrossRef(
    val taskId: Long,
    val tagId: Long
)
