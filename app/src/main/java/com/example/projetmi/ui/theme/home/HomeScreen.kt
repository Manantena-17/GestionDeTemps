package com.example.projetmi.ui.theme.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.projetmi.data.entity.StudyTaskEntity
import com.example.projetmi.util.jour
import com.example.projetmi.viewmodel.StudyTaskViewModel
import com.example.projetmi.viewmodel.SubjectViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

// Affiche le tableau de bord et les statistiques des études.
@Composable
fun HomeScreen(
    subjectViewModel: SubjectViewModel = hiltViewModel(),
    taskViewModel: StudyTaskViewModel = hiltViewModel()
) {
    val subjects by subjectViewModel.subjects.collectAsState()
    val tasks by taskViewModel.tasks.collectAsState()

    val completed = tasks.count { it.status == "COMPLETED" }
    val inProgress = tasks.count { it.status == "IN_PROGRESS" }
    val todo = tasks.count { it.status == "TODO" }

    // Les échéances sont comparées par jour, pas par heure.
    val today = jour(System.currentTimeMillis())
    val unfinished = tasks.filter { it.status != "COMPLETED" }
    val overdue = unfinished.count { jour(it.deadline) < today }
    val upcoming = unfinished
        .filter { jour(it.deadline) >= today }
        .sortedBy { it.deadline }
        .take(5)

    val totalMinutes = tasks.sumOf { it.estimatedTime }

    // Semaine actuelle, du lundi au dimanche.
    val calendar = Calendar.getInstance()
    val daysFromMonday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
    calendar.add(Calendar.DAY_OF_MONTH, -daysFromMonday)
    val monday = jour(calendar.timeInMillis)
    calendar.add(Calendar.DAY_OF_MONTH, 6)
    val sunday = jour(calendar.timeInMillis)

    val weeklyTasks = tasks.filter { jour(it.plannedDate) in monday..sunday }
    val weeklyCompleted = weeklyTasks.count { it.status == "COMPLETED" }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Bonjour !",
            style = MaterialTheme.typography.headlineMedium
        )
        Text("Voici un aperçu de vos études.")

        val colors = MaterialTheme.colorScheme

        StatRow {
            StatisticCard("📚 Matières", "${subjects.size}", colors.primary, Modifier.weight(1f))
            StatisticCard("📋 Tâches", "${tasks.size}", colors.secondary, Modifier.weight(1f))
        }
        StatRow {
            StatisticCard("✅ Terminées", "$completed", colors.tertiary, Modifier.weight(1f))
            StatisticCard("🔄 En cours", "$inProgress", colors.primary, Modifier.weight(1f))
        }
        StatRow {
            StatisticCard("📝 À faire", "$todo", colors.secondary, Modifier.weight(1f))
            StatisticCard("⚠️ En retard", "$overdue", colors.error, Modifier.weight(1f))
        }
        StatisticCard(
            "⏱️ Temps estimé",
            "${totalMinutes / 60} h ${totalMinutes % 60} min",
            colors.tertiary,
            Modifier.fillMaxWidth()
        )

        SectionTitle("Progression générale")
        ProgressBlock(completed, tasks.size)

        SectionTitle("Progression hebdomadaire")
        ProgressBlock(weeklyCompleted, weeklyTasks.size)

        SectionTitle("Progression par matière")
        if (subjects.isEmpty()) {
            Text("Aucune matière enregistrée.")
        }
        subjects.forEach { subject ->
            val subjectTasks = tasks.filter { it.subjectId == subject.id }
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(subject.name, style = MaterialTheme.typography.titleMedium)
                    ProgressBlock(
                        subjectTasks.count { it.status == "COMPLETED" },
                        subjectTasks.size
                    )
                }
            }
        }

        SectionTitle("Prochaines échéances")
        if (upcoming.isEmpty()) {
            Text("Aucune échéance à venir.")
        }
        upcoming.forEach { task ->
            UpcomingTaskCard(
                task = task,
                subjectName = subjects.find { it.id == task.subjectId }?.name
                    ?: "Matière inconnue"
            )
        }
    }
}

// Ligne contenant deux statistiques.
@Composable
private fun StatRow(content: @Composable RowScope.() -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        content = content
    )
}

@Composable
private fun StatisticCard(title: String, value: String, color: Color, modifier: Modifier) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.10f))
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(title, color = color)
            Text(value, style = MaterialTheme.typography.headlineMedium, color = color)
        }
    }
}

@Composable
private fun SectionTitle(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.titleLarge,
        modifier = Modifier.padding(top = 12.dp)
    )
}

// Barre de progression avec son texte.
@Composable
private fun ProgressBlock(done: Int, total: Int) {
    val progress = if (total > 0) done.toFloat() / total else 0f

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("$done tâche(s) terminée(s) sur $total")
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth()
        )
        Text("${(progress * 100).toInt()} % terminé")
    }
}

@Composable
private fun UpcomingTaskCard(task: StudyTaskEntity, subjectName: String) {
    val deadline = SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH).format(Date(task.deadline))

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(task.title, style = MaterialTheme.typography.titleMedium)
            Text("Matière : $subjectName")
            Text("Échéance : $deadline")
            Text("Priorité : ${priorityLabel(task.priority)}")
            Text("Statut : ${statusLabel(task.status)}")
        }
    }
}

private fun priorityLabel(priority: String): String =
    when (priority) {
        "LOW" -> "Faible"
        "HIGH" -> "Élevée"
        else -> "Moyenne"
    }

private fun statusLabel(status: String): String =
    when (status) {
        "TODO" -> "À faire"
        "IN_PROGRESS" -> "En cours"
        "COMPLETED" -> "Terminée"
        else -> status
    }