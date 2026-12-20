
package com.example.projetmi.data.entity

import androidx.room.Embedded
import androidx.room.Relation

// Regroupe une matière avec toutes les tâches qui lui appartiennent.
data class SubjectWithTasks(

    // Récupère les informations de la matière.
    @Embedded
    val subject: SubjectEntity,

    // Récupère les tâches associées à cette matière.
    @Relation(
        parentColumn = "id",
        entityColumn = "subjectId"
    )
    val tasks: List<StudyTaskEntity>
)
