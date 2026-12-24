
package com.example.projetmi.ui.theme.planning

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.projetmi.data.entity.StudyTaskEntity
import com.example.projetmi.viewmodel.StudyTaskViewModel
import com.example.projetmi.viewmodel.SubjectViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

// Affiche les tâches selon une journée ou une semaine.
@Composable
fun PlanningScreen(
    taskViewModel: StudyTaskViewModel = hiltViewModel(),
    subjectViewModel: SubjectViewModel = hiltViewModel()
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val subjects by subjectViewModel.subjects.collectAsState()

    // Date utilisée comme référence pour consulter le planning.
    var selectedDate by remember {
        mutableStateOf(System.currentTimeMillis())
    }

    // Détermine le mode d'affichage : jour ou semaine.
    var selectedMode by remember {
        mutableStateOf("JOUR")
    }

    var showDatePicker by remember {
        mutableStateOf(false)
    }

    // Sélectionne les tâches correspondant à la période choisie.
    val filteredTasks = remember(tasks, selectedDate, selectedMode) {
        val calendar = Calendar.getInstance().apply {
            timeInMillis = selectedDate
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }

        if (selectedMode == "JOUR") {
            val startOfDay = calendar.timeInMillis
            calendar.add(Calendar.DAY_OF_MONTH, 1)
            val endOfDay = calendar.timeInMillis

            tasks.filter {
                it.plannedDate >= startOfDay &&
                        it.plannedDate < endOfDay
            }
        } else {
            // Le calendrier commence le lundi.
            val dayOfWeek = calendar.get(Calendar.DAY_OF_WEEK)
            val daysFromMonday =
                (dayOfWeek + 5) % 7

            calendar.add(Calendar.DAY_OF_MONTH, -daysFromMonday)
            val startOfWeek = calendar.timeInMillis

            calendar.add(Calendar.DAY_OF_MONTH, 7)
            val endOfWeek = calendar.timeInMillis

            tasks.filter {
                it.plannedDate >= startOfWeek &&
                        it.plannedDate < endOfWeek
            }
        }.sortedBy { it.plannedDate }
    }

    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Planning des études",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Permet de choisir la vue quotidienne ou hebdomadaire.
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = { selectedMode = "JOUR" },
                modifier = Modifier.weight(1f),
                enabled = selectedMode != "JOUR"
            ) {
                Text("Jour")
            }

            Button(
                onClick = { selectedMode = "SEMAINE" },
                modifier = Modifier.weight(1f),
                enabled = selectedMode != "SEMAINE"
            ) {
                Text("Semaine")
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // Affiche la date sélectionnée.
        Text(
            text = "Date de référence : ${dateFormatter.format(Date(selectedDate))}",
            style = MaterialTheme.typography.titleMedium
        )

        TextButton(
            onClick = { showDatePicker = true }
        ) {
            Text("Choisir une date")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = if (selectedMode == "JOUR") {
                "Tâches de cette journée"
            } else {
                "Tâches de cette semaine"
            },
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(12.dp))

        if (filteredTasks.isEmpty()) {
            Text(
                text = "Aucune tâche pour cette période.",
                style = MaterialTheme.typography.bodyLarge
            )
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(
                    items = filteredTasks,
                    key = { it.id }
                ) { task ->
                    val subjectName = subjects.find {
                        it.id == task.subjectId
                    }?.name ?: "Matière inconnue"

                    PlanningTaskCard(
                        task = task,
                        subjectName = subjectName,
                        showDate = selectedMode == "SEMAINE"
                    )
                }
            }
        }
    }

    // Ouvre le calendrier pour choisir la période.
    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDate
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            selectedDate = it
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Valider")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDatePicker = false }
                ) {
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
private fun PlanningTaskCard(
    task: StudyTaskEntity,
    subjectName: String,
    showDate: Boolean
) {
    val deadlineFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.FRENCH)
    }

    Card(
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = task.title,
                style = MaterialTheme.typography.titleMedium
            )

            Text("Matière : $subjectName")

            if (showDate) {
                Text(
                    "Date planifiée : ${deadlineFormatter.format(Date(task.plannedDate))}"
                )
            }

            Text("Priorité : ${planningPriorityLabel(task.priority)}")
            Text("Durée : ${task.estimatedTime} minutes")
            Text("Statut : ${planningStatusLabel(task.status)}")

            if (
                task.deadline < System.currentTimeMillis() &&
                task.status != "COMPLETED"
            ) {
                Text(
                    text = "En retard",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }
}

private fun planningPriorityLabel(priority: String): String {
    return when (priority) {
        "LOW" -> "Faible"
        "HIGH" -> "Élevée"
        else -> "Moyenne"
    }
}

private fun planningStatusLabel(status: String): String {
    return when (status) {
        "TODO" -> "À faire"
        "IN_PROGRESS" -> "En cours"
        "COMPLETED" -> "Terminée"
        else -> status
    }
}
