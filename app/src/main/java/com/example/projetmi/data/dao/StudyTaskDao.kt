
package com.example.projetmi.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.example.projetmi.data.entity.StudyTaskEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface StudyTaskDao {

    // Ajouter une nouvelle tâche.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertTask(task: StudyTaskEntity)

    // Récupérer toutes les tâches par date limite.
    @Query("SELECT * FROM study_tasks ORDER BY deadline ASC")
    fun getAllTasks(): Flow<List<StudyTaskEntity>>

    // Récupérer les tâches d'une matière précise.
    @Query("SELECT * FROM study_tasks WHERE subjectId = :subjectId")
    fun getTasksBySubject(subjectId: Int): Flow<List<StudyTaskEntity>>

    // Rechercher une tâche par son identifiant.
    @Query("SELECT * FROM study_tasks WHERE id = :id")
    suspend fun getTaskById(id: Int): StudyTaskEntity?

    // Récupérer les tâches selon leur statut.
    @Query("SELECT * FROM study_tasks WHERE status = :status")
    fun getTasksByStatus(status: String): Flow<List<StudyTaskEntity>>

    // Modifier une tâche existante.
    @Update
    suspend fun updateTask(task: StudyTaskEntity)

    // Supprimer une tâche.
    @Delete
    suspend fun deleteTask(task: StudyTaskEntity)
}
