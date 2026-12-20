
package com.example.projetmi.presentation.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projetmi.data.entity.SubjectEntity
import com.example.projetmi.data.repository.SubjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

// Gère les données et les actions liées aux matières.
@HiltViewModel
class SubjectViewModel @Inject constructor(
    private val repository: SubjectRepository
) : ViewModel() {

    // Observe les matières et conserve leur état pendant l'utilisation de l'écran.
    val subjects = repository.getAllSubjects().stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    // Ajoute une nouvelle matière.
    fun addSubject(name: String, description: String) {
        viewModelScope.launch {
            repository.insertSubject(
                SubjectEntity(
                    name = name,
                    description = description
                )
            )
        }
    }

    // Modifie une matière existante.
    fun updateSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.updateSubject(subject)
        }
    }

    // Supprime une matière.
    fun deleteSubject(subject: SubjectEntity) {
        viewModelScope.launch {
            repository.deleteSubject(subject)
        }
    }
}
