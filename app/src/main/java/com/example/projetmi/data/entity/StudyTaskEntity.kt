
package com.example.projetmi.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "study_tasks")
data class StudyTaskEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,

    val subjectId: Int,

    val title: String,

    val description: String,

    val deadline: Long,

    val priority: String,

    val estimatedTime: Int,

    val status: String,

    val plannedDate: Long
)
