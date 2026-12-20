
package com.example.projetmi.data.repository

import com.example.projetmi.data.dao.StudyTaskDao
import com.example.projetmi.data.entity.StudyTaskEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

// Centralise les opérations liées aux tâches d'étude.
@Singleton
class StudyTaskRepository @Inject constructor(
    private val studyTaskDao: StudyTaskDao
) {

    // Récupère toutes les tâches par date limite.
    fun getAllTasks(): Flow<List<StudyTaskEntity>> {
        return studyTaskDao.getAllTasks()
    }

    // Récupère les tâches d'une matière.
    fun getTasksBySubject(subjectId: Int): Flow<List<StudyTaskEntity>> {
        return studyTaskDao.getTasksBySubject(subjectId)
    }

    // Recherche une tâche par son identifiant.
    suspend fun getTaskById(id: Int): StudyTaskEntity? {
        return studyTaskDao.getTaskById(id)
    }

    // Récupère les tâches selon leur statut.
    fun getTasksByStatus(status: String): Flow<List<StudyTaskEntity>> {
        return studyTaskDao.getTasksByStatus(status)
    }

    // Ajoute une nouvelle tâche.
    suspend fun insertTask(task: StudyTaskEntity) {
        studyTaskDao.insertTask(task)
    }

    // Modifie une tâche existante.
    suspend fun updateTask(task: StudyTaskEntity) {
        studyTaskDao.updateTask(task)
    }

    // Supprime une tâche.
    suspend fun deleteTask(task: StudyTaskEntity) {
        studyTaskDao.deleteTask(task)
    }
}
