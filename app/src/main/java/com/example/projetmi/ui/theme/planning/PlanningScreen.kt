package com.example.projetmi.ui.theme.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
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

// Affiche les tâches selon une journée ou une semaine.
@Composable
fun PlanningScreen(
    taskViewModel: StudyTaskViewModel = hiltViewModel(),
    subjectViewModel: SubjectViewModel = hiltViewModel()
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val subjects by subjectViewModel.subjects.collectAsState()

    var selectedDate by rememberSaveable { mutableStateOf(System.currentTimeMillis()) }
    var weekMode by rememberSaveable { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    // Passe au jour ou à la semaine précédente/suivante.
    fun changePeriod(amount: Int) {
        val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }
        calendar.add(Calendar.DAY_OF_MONTH, if (weekMode) 7 * amount else amount)
        selectedDate = calendar.timeInMillis
    }

    // Premier et dernier jour de la période (la semaine commence le lundi).
    val calendar = Calendar.getInstance().apply { timeInMillis = selectedDate }
    if (weekMode) {
        val daysFromMonday = (calendar.get(Calendar.DAY_OF_WEEK) + 5) % 7
        calendar.add(Calendar.DAY_OF_MONTH, -daysFromMonday)
    }
    val start = calendar.timeInMillis
    if (weekMode) calendar.add(Calendar.DAY_OF_MONTH, 6)
    val end = calendar.timeInMillis

    val periodTasks = tasks
        .filter { jour(it.plannedDate) in jour(start)..jour(end) }
        .sortedBy { it.plannedDate }

    val totalMinutes = periodTasks.sumOf { it.estimatedTime }
    val completed = periodTasks.count { it.status == "COMPLETED" }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Planning des études",
                    style = MaterialTheme.typography.headlineMedium
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { weekMode = false },
                        modifier = Modifier.weight(1f),
                        enabled = weekMode
                    ) {
                        Text("Jour")
                    }
                    Button(
                        onClick = { weekMode = true },
                        modifier = Modifier.weight(1f),
                        enabled = !weekMode
                    ) {
                        Text("Semaine")
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    TextButton(onClick = { changePeriod(-1) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = null
                        )
                        Text("Précédent")
                    }
                    TextButton(onClick = { changePeriod(1) }) {
                        Text("Suivant")
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null
                        )
                    }
                }

                Text(
                    text = if (weekMode) {
                        "Semaine du ${formatDate(start)} au ${formatDate(end)}"
                    } else {
                        "Journée du ${formatDate(start)}"
                    },
                    style = MaterialTheme.typography.titleMedium
                )

                TextButton(onClick = { showDatePicker = true }) {
                    Text("Choisir une date")
                }
            }
        }

        // Résumé de la période.
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Résumé du planning",
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text("Nombre de tâches : ${periodTasks.size}")
                    Text("Durée totale : ${totalMinutes / 60} h ${totalMinutes % 60} min")
                    Text("Tâches terminées : $completed")
                    Text("Tâches restantes : ${periodTasks.size - completed}")
                }
            }
        }

        if (periodTasks.isEmpty()) {
            item { Text("Aucune tâche pour cette période.") }
        }

        items(periodTasks, key = { it.id }) { task ->
            PlanningTaskCard(
                task = task,
                subjectName = subjects.find { it.id == task.subjectId }?.name
                    ?: "Matière inconnue"
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selectedDate = it }
                        showDatePicker = false
                    }
                ) {
                    Text("Valider")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

// Affiche une tâche dans le planning.
@Composable
private fun PlanningTaskCard(task: StudyTaskEntity, subjectName: String) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(text = task.title, style = MaterialTheme.typography.titleMedium)
            Text("Matière : $subjectName")
            Text("Date de planification : ${formatDate(task.plannedDate)}")
            Text("Date limite : ${formatDate(task.deadline)}")
            Text("Priorité : ${priorityLabel(task.priority)}")
            Text("Durée estimée : ${task.estimatedTime} minutes")
            Text("Statut : ${statusLabel(task.status)}")

            // Signale les tâches en retard ou à échéance proche.
            if (task.status != "COMPLETED") {
                val now = System.currentTimeMillis()
                val dansDeuxJours = now + 2 * 24 * 60 * 60 * 1000L
                val alerte = when {
                    jour(task.deadline) < jour(now) -> "En retard"
                    jour(task.deadline) <= jour(dansDeuxJours) ->
                        "Attention : échéance proche !"
                    else -> null
                }
                alerte?.let {
                    Text(
                        text = it,
                        color = MaterialTheme.colorScheme.error,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }
}

private fun priorityLabel(priority: String): String {
    return when (priority) {
        "LOW" -> "Faible"
        "HIGH" -> "Élevée"
        else -> "Moyenne"
    }
}

private fun statusLabel(status: String): String {
    return when (status) {
        "TODO" -> "À faire"
        "IN_PROGRESS" -> "En cours"
        "COMPLETED" -> "Terminée"
        else -> status
    }
}

private fun formatDate(timestamp: Long): String {
    return SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH).format(Date(timestamp))
}