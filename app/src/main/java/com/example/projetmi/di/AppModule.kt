
package com.example.projetmi.di

import android.content.Context
import androidx.room.Room
import com.example.projetmi.data.dao.SubjectDao
import com.example.projetmi.data.dao.StudyTaskDao
import com.example.projetmi.data.database.AppDatabase
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

// Configure les dépendances de la base de données avec Hilt.
@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    // Crée une instance unique de la base de données Room.
    @Provides
    @Singleton
    fun provideAppDatabase(
        @ApplicationContext context: Context
    ): AppDatabase {
        return Room.databaseBuilder(
            context,
            AppDatabase::class.java,
            "planificateur_etudes_db"
        )
            // Recrée la base si son schéma change sans migration disponible.
            .fallbackToDestructiveMigration()
            .build()
    }

    // Fournit le DAO des matières.
    @Provides
    @Singleton
    fun provideSubjectDao(
        database: AppDatabase
    ): SubjectDao {
        return database.subjectDao()
    }

    // Fournit le DAO des tâches.
    @Provides
    @Singleton
    fun provideStudyTaskDao(
        database: AppDatabase
    ): StudyTaskDao {
        return database.studyTaskDao()
    }
}
