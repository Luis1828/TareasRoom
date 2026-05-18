package com.example.tareasroom.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.tareasroom.data.local.TagEntity
import com.example.tareasroom.data.local.TaskEntity
import com.example.tareasroom.data.local.TaskTagCrossRef
import com.example.tareasroom.data.local.TaskWithTags
import kotlinx.coroutines.flow.Flow

@Dao
interface TaskDao {
    @Transaction
    @Query("SELECT * FROM tareas")
    fun getTareasConEtiquetas(): Flow<List<TaskWithTags>>

    @Transaction
    @Query("SELECT * FROM tareas WHERE id = :id LIMIT 1")
    fun getTareaConEtiquetas(id: Long): Flow<TaskWithTags?>

    @Query("SELECT * FROM etiquetas")
    fun getEtiquetas(): Flow<List<TagEntity>>

    @Insert
    suspend fun insertarTarea(tarea: TaskEntity): Long

    @Update
    suspend fun actualizarTarea(tarea: TaskEntity)

    @Delete
    suspend fun eliminarTarea(tarea: TaskEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun insertarEtiqueta(etiqueta: TagEntity): Long

    @Delete
    suspend fun eliminarEtiqueta(etiqueta: TagEntity)

    @Insert(onConflict = OnConflictStrategy.Companion.IGNORE)
    suspend fun asociarEtiqueta(ref: TaskTagCrossRef)

    @Query("DELETE FROM tarea_etiqueta WHERE taskId = :taskId AND tagId = :tagId")
    suspend fun desasociarEtiqueta(taskId: Long, tagId: Long)

    @Query("DELETE FROM tarea_etiqueta WHERE taskId = :taskId")
    suspend fun eliminarEtiquetasDeTarea(taskId: Long)

    @Query("DELETE FROM tarea_etiqueta WHERE tagId = :tagId")
    suspend fun eliminarRelacionesDeEtiqueta(tagId: Long)
}