
package com.example.projetmi.data.database

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.projetmi.data.dao.SubjectDao
import com.example.projetmi.data.dao.StudyTaskDao
import com.example.projetmi.data.entity.SubjectEntity
import com.example.projetmi.data.entity.StudyTaskEntity

// Déclare la base de données Room et les tables qu'elle contient.
@Database(
    entities = [
        SubjectEntity::class,
        StudyTaskEntity::class
    ],
    version = 1,
    exportSchema = true
)
abstract class AppDatabase : RoomDatabase() {

    // Fournit l'accès aux opérations de la table subjects.
    abstract fun subjectDao(): SubjectDao

    // Fournit l'accès aux opérations de la table study_tasks.
    abstract fun studyTaskDao(): StudyTaskDao
}
