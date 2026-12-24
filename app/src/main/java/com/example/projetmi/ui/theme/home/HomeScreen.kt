
package com.example.projetmi.ui.theme.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.projetmi.data.entity.StudyTaskEntity
import com.example.projetmi.viewmodel.SubjectViewModel
import com.example.projetmi.viewmodel.StudyTaskViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Affiche le tableau de bord et toutes les statistiques des études.
@Composable
fun HomeScreen(
    subjectViewModel: SubjectViewModel = hiltViewModel(),
    taskViewModel: StudyTaskViewModel = hiltViewModel()
) {
    // Observe les matières enregistrées dans Room.
    val subjects by subjectViewModel.subjects.collectAsState()

    // Observe les tâches enregistrées dans Room.
    val tasks by taskViewModel.tasks.collectAsState()

    // Calcule les statistiques générales.
    val totalSubjects = subjects.size
    val totalTasks = tasks.size

    val completedTasks = tasks.count {
        it.status == "COMPLETED"
    }

    val inProgressTasks = tasks.count {
        it.status == "IN_PROGRESS"
    }

    val todoTasks = tasks.count {
        it.status == "TODO"
    }

    // Calcule la progression globale.
    val progress = if (totalTasks > 0) {
        completedTasks.toFloat() / totalTasks.toFloat()
    } else {
        0f
    }

    // Calcule les tâches dont la date limite est dépassée.
    val currentTime = System.currentTimeMillis()

    val overdueTasks = tasks.count {
        it.deadline < currentTime &&
                it.status != "COMPLETED"
    }

    // Calcule le temps total d'étude estimé.
    val totalEstimatedMinutes = tasks.sumOf {
        it.estimatedTime
    }

    val totalHours = totalEstimatedMinutes / 60
    val remainingMinutes = totalEstimatedMinutes % 60

    // Détermine le début de la semaine actuelle (lundi).
    val calendar = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)

        val daysFromMonday = (get(Calendar.DAY_OF_WEEK) + 5) % 7
        add(Calendar.DAY_OF_MONTH, -daysFromMonday)
    }

    val startOfWeek = calendar.timeInMillis

    // Détermine la fin de la semaine (lundi suivant).
    calendar.add(Calendar.DAY_OF_MONTH, 7)
    val endOfWeek = calendar.timeInMillis

    // Sélectionne les tâches planifiées pendant cette semaine.
    val weeklyTasks = tasks.filter {
        it.plannedDate >= startOfWeek &&
                it.plannedDate < endOfWeek
    }

    val weeklyCompletedTasks = weeklyTasks.count {
        it.status == "COMPLETED"
    }

    // Calcule la progression hebdomadaire.
    val weeklyProgress = if (weeklyTasks.isNotEmpty()) {
        weeklyCompletedTasks.toFloat() / weeklyTasks.size.toFloat()
    } else {
        0f
    }

    // Sélectionne les cinq prochaines échéances non terminées.
    val upcomingTasks = tasks
        .filter {
            it.deadline >= currentTime &&
                    it.status != "COMPLETED"
        }
        .sortedBy { it.deadline }
        .take(5)

    // Prépare le format des dates.
    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
    }

    // Conteneur principal avec défilement vertical.
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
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

        // Première ligne des statistiques.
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

        // Deuxième ligne des statistiques.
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

        Spacer(modifier = Modifier.height(12.dp))

        // Nombre de tâches qui restent à faire.
        StatisticCard(
            title = "À faire",
            value = todoTasks.toString(),
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Statistiques supplémentaires.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatisticCard(
                title = "En retard",
                value = overdueTasks.toString(),
                modifier = Modifier.weight(1f)
            )

            StatisticCard(
                title = "Temps estimé",
                value = "${totalHours}h ${remainingMinutes}min",
                modifier = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Progression générale de toutes les tâches.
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

        Spacer(modifier = Modifier.height(24.dp))

        // Progression de chaque matière.
        Text(
            text = "Progression par matière",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (subjects.isEmpty()) {
            Text("Aucune matière enregistrée.")
        } else {
            subjects.forEach { subject ->

                // Récupère les tâches de cette matière.
                val subjectTasks = tasks.filter {
                    it.subjectId == subject.id
                }

                val subjectCompleted = subjectTasks.count {
                    it.status == "COMPLETED"
                }

                val subjectProgress =
                    if (subjectTasks.isNotEmpty()) {
                        subjectCompleted.toFloat() /
                                subjectTasks.size.toFloat()
                    } else {
                        0f
                    }

                SubjectProgressCard(
                    subjectName = subject.name,
                    totalTasks = subjectTasks.size,
                    completedTasks = subjectCompleted,
                    progress = subjectProgress
                )

                Spacer(modifier = Modifier.height(10.dp))
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Progression des tâches planifiées cette semaine.
        Text(
            text = "Progression hebdomadaire",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "$weeklyCompletedTasks tâche(s) terminée(s) sur ${weeklyTasks.size}"
        )

        Spacer(modifier = Modifier.height(8.dp))

        LinearProgressIndicator(
            progress = { weeklyProgress },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "${(weeklyProgress * 100).toInt()} % de progression cette semaine"
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Affiche les prochaines échéances.
        Text(
            text = "Prochaines échéances",
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (upcomingTasks.isEmpty()) {
            Text("Aucune échéance à venir.")
        } else {
            upcomingTasks.forEach { task ->

                // Recherche le nom de la matière associée.
                val subjectName = subjects.find {
                    it.id == task.subjectId
                }?.name ?: "Matière inconnue"

                UpcomingTaskCard(
                    task = task,
                    subjectName = subjectName,
                    deadline = dateFormatter.format(
                        Date(task.deadline)
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }
}

// Affiche une carte contenant le nom et la valeur d'une statistique.

@Composable
fun StatisticCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    // Choisit une couleur selon le type de statistique.
    val accentColor = when (title) {
        "Matières" -> MaterialTheme.colorScheme.primary
        "Tâches" -> MaterialTheme.colorScheme.secondary
        "Terminées" -> MaterialTheme.colorScheme.tertiary
        "En cours" -> MaterialTheme.colorScheme.primary
        "À faire" -> MaterialTheme.colorScheme.secondary
        "En retard" -> MaterialTheme.colorScheme.error
        "Temps estimé" -> MaterialTheme.colorScheme.tertiary
        else -> MaterialTheme.colorScheme.primary
    }

    // Choisit une icône illustrative.
    val statisticIcon = when (title) {
        "Matières" -> "📚"
        "Tâches" -> "📋"
        "Terminées" -> "✅"
        "En cours" -> "🔄"
        "À faire" -> "📝"
        "En retard" -> "⚠️"
        "Temps estimé" -> "⏱️"
        else -> "📊"
    }

    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(
            containerColor = accentColor.copy(alpha = 0.10f)
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Affiche l'icône et le titre.
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = statisticIcon,
                    style = MaterialTheme.typography.titleLarge
                )

                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyMedium,
                    color = accentColor
                )
            }

            // Affiche la valeur principale.
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium,
                color = accentColor
            )
        }
    }
}


// Affiche la progression individuelle d'une matière.
@Composable
private fun SubjectProgressCard(
    subjectName: String,
    totalTasks: Int,
    completedTasks: Int,
    progress: Float
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = subjectName,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "$completedTasks tâche(s) terminée(s) sur $totalTasks"
            )

            Spacer(modifier = Modifier.height(8.dp))

            LinearProgressIndicator(
                progress = { progress },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "${(progress * 100).toInt()} % terminé"
            )
        }
    }
}

// Affiche une tâche avec sa date limite.
@Composable
private fun UpcomingTaskCard(
    task: StudyTaskEntity,
    subjectName: String,
    deadline: String
) {
    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(6.dp))

            Text(text = "Matière : $subjectName")
            Text(text = "Échéance : $deadline")
            Text(text = "Priorité : ${priorityLabel(task.priority)}")
            Text(text = "Statut : ${statusLabel(task.status)}")
        }
    }
}

// Traduit les valeurs internes des priorités.
private fun priorityLabel(priority: String): String =
    when (priority) {
        "LOW" -> "Faible"
        "HIGH" -> "Élevée"
        else -> "Moyenne"
    }

// Traduit les valeurs internes des statuts.
private fun statusLabel(status: String): String =
    when (status) {
        "TODO" -> "À faire"
        "IN_PROGRESS" -> "En cours"
        "COMPLETED" -> "Terminée"
        else -> status
    }
