
package com.example.projetmi.ui.theme.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.projetmi.viewmodel.SubjectViewModel
import com.example.projetmi.viewmodel.StudyTaskViewModel

// Affiche les statistiques réelles de l'application.
@Composable
fun HomeScreen(
    subjectViewModel: SubjectViewModel = hiltViewModel(),
    taskViewModel: StudyTaskViewModel = hiltViewModel()
) {

    // Observe les matières enregistrées dans Room.
    val subjects by subjectViewModel.subjects.collectAsState()

    // Observe les tâches enregistrées dans Room.
    val tasks by taskViewModel.tasks.collectAsState()

    // Calcule les statistiques à partir des données.
    val totalSubjects = subjects.size
    val totalTasks = tasks.size
    val completedTasks = tasks.count { it.status == "COMPLETED" }
    val inProgressTasks = tasks.count { it.status == "IN_PROGRESS" }

    // Évite une division par zéro.
    val progress = if (totalTasks > 0) {
        completedTasks.toFloat() / totalTasks.toFloat()
    } else {
        0f
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.Top
    ) {

        Text(
            text = "Bonjour étudiant !",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Voici un aperçu de tes études.",
            style = MaterialTheme.typography.bodyMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatisticCard(
                title = "Matières",
                value = totalSubjects.toString(),
                modifier = Modifier.weight(1f)
            )

            StatisticCard(
                title = "Tâches",
                value = totalTasks.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatisticCard(
                title = "Terminées",
                value = completedTasks.toString(),
                modifier = Modifier.weight(1f)
            )

            StatisticCard(
                title = "En cours",
                value = inProgressTasks.toString(),
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Progression générale",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${(progress * 100).toInt()} % de tâches terminées",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

// Affiche une carte contenant le nom et la valeur d'une statistique.
@Composable
fun StatisticCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        elevation = CardDefaults.cardElevation(
            defaultElevation = 4.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium
            )
        }
    }
}
