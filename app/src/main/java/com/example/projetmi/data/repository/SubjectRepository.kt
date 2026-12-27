
package com.example.projetmi.data.repository

import com.example.projetmi.data.dao.SubjectDao
import com.example.projetmi.data.entity.SubjectEntity
import com.example.projetmi.data.entity.SubjectWithTasks
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

// Centralise les opérations liées aux matières.
@Singleton
class SubjectRepository @Inject constructor(
    private val subjectDao: SubjectDao
) {

    // Récupère toutes les matières.
    fun getAllSubjects(): Flow<List<SubjectEntity>> {
        return subjectDao.getAllSubjects()
    }

    // Recherche une matière par son identifiant.
    suspend fun getSubjectById(id: Int): SubjectEntity? {
        return subjectDao.getSubjectById(id)
    }

    // Ajoute une nouvelle matière.
    suspend fun insertSubject(subject: SubjectEntity) {
        subjectDao.insertSubject(subject)
    }

    // Modifie une matière existante.
    suspend fun updateSubject(subject: SubjectEntity) {
        subjectDao.updateSubject(subject)
    }


    // Supprime une matière et ses tâches.
    suspend fun deleteSubject(subject: SubjectEntity) {
        subjectDao.deleteSubjectWithTasks(subject)
    }

    // Récupère une matière avec toutes ses tâches.
    suspend fun getSubjectWithTasks(id: Int): SubjectWithTasks? {
        return subjectDao.getSubjectWithTasks(id)
    }
}
