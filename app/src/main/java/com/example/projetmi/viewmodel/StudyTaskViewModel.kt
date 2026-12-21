
package com.example.projetmi.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetmi.data.entity.StudyTaskEntity
import com.example.projetmi.data.repository.StudyTaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// Gère les données et les opérations liées aux tâches d'étude.
@HiltViewModel
class StudyTaskViewModel @Inject constructor(
    private val repository: StudyTaskRepository
) : ViewModel() {

    // Observe automatiquement toutes les tâches enregistrées.
    val tasks = repository.getAllTasks().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Ajoute une nouvelle tâche dans la base de données.
    fun addTask(
        subjectId: Int,
        title: String,
        description: String,
        deadline: Long,
        priority: String,
        estimatedTime: Int,
        plannedDate: Long
    ) {
        viewModelScope.launch {
            repository.insertTask(
                StudyTaskEntity(
                    subjectId = subjectId,
                    title = title,
                    description = description,
                    deadline = deadline,
                    priority = priority,
                    estimatedTime = estimatedTime,
                    status = "TODO",
                    plannedDate = plannedDate
                )
            )
        }
    }

    // Modifie les informations d'une tâche existante.
    fun updateTask(task: StudyTaskEntity) {
        viewModelScope.launch {
            repository.updateTask(task)
        }
    }

    // Supprime une tâche de la base de données.
    fun deleteTask(task: StudyTaskEntity) {
        viewModelScope.launch {
            repository.deleteTask(task)
        }
    }

    // Filtre les tâches selon la matière sélectionnée.
    fun getTasksBySubject(subjectId: Int) =
        repository.getTasksBySubject(subjectId)

    // Filtre les tâches selon leur statut.
    fun getTasksByStatus(status: String) =
        repository.getTasksByStatus(status)
}
