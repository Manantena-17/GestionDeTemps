
package com.example.projetmi.data.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import com.example.projetmi.data.entity.SubjectEntity
import com.example.projetmi.data.entity.SubjectWithTasks
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {

    // Ajoute une nouvelle matière dans la base de données.
    @Insert(onConflict = OnConflictStrategy.ABORT)
    suspend fun insertSubject(subject: SubjectEntity)

    // Récupère toutes les matières par ordre alphabétique.
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    fun getAllSubjects(): Flow<List<SubjectEntity>>

    // Recherche une matière grâce à son identifiant.
    @Query("SELECT * FROM subjects WHERE id = :id")
    suspend fun getSubjectById(id: Int): SubjectEntity?

    // Modifie une matière existante.
    @Update
    suspend fun updateSubject(subject: SubjectEntity)

    // Supprime une matière.
    @Delete
    suspend fun deleteSubject(subject: SubjectEntity)

    // Récupère une matière avec toutes ses tâches associées.
    @Transaction
    @Query("SELECT * FROM subjects WHERE id = :subjectId")
    suspend fun getSubjectWithTasks(subjectId: Int): SubjectWithTasks?
    // Supprime les tâches d'une matière.
    @Query("DELETE FROM study_tasks WHERE subjectId = :subjectId")
    suspend fun deleteTasksOfSubject(subjectId: Int)

    // Supprime la matière et ses tâches en une seule transaction.
    @Transaction
    suspend fun deleteSubjectWithTasks(subject: SubjectEntity) {
        deleteTasksOfSubject(subject.id)
        deleteSubject(subject)
    }
}
