
package com.example.projetmi.ui.theme.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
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
import java.util.Date
import java.util.Locale

@Composable
fun TasksScreen(
    taskViewModel: StudyTaskViewModel = hiltViewModel(),
    subjectViewModel: SubjectViewModel = hiltViewModel()
) {
    val tasks by taskViewModel.tasks.collectAsState()
    val subjects by subjectViewModel.subjects.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var taskToEdit by remember { mutableStateOf<StudyTaskEntity?>(null) }
    var taskToDelete by remember { mutableStateOf<StudyTaskEntity?>(null) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(
            text = "Mes tâches",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ajouter une tâche")
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (tasks.isEmpty()) {
            Text("Aucune tâche enregistrée.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(items = tasks, key = { it.id }) { task ->

                    val subjectName = subjects.find {
                        it.id == task.subjectId
                    }?.name ?: "Matière inconnue"

                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = task.title,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text("Matière : $subjectName")
                            Text("Description : ${task.description}")
                            Text("Priorité : ${priorityLabel(task.priority)}")
                            Text("Durée estimée : ${task.estimatedTime} minutes")
                            // Jour prévu pour travailler sur cette tâche.
                            Text("Date de planification : ${formatDate(task.plannedDate)}")
                            Text("Date limite : ${formatDate(task.deadline)}")
                            Text("Statut : ${statusLabel(task.status)}")

                            Spacer(modifier = Modifier.height(12.dp))

                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                TextButton(
                                    onClick = { taskToEdit = task }
                                ) {
                                    Text("Modifier")
                                }

                                TextButton(
                                    onClick = { taskToDelete = task }
                                ) {
                                    Text("Supprimer")
                                }
                            }

                            TextButton(
                                onClick = {
                                    val nextStatus = when (task.status) {
                                        "TODO" -> "IN_PROGRESS"
                                        "IN_PROGRESS" -> "COMPLETED"
                                        else -> "TODO"
                                    }

                                    taskViewModel.updateTask(
                                        task.copy(status = nextStatus)
                                    )
                                }
                            ) {
                                Text("Changer le statut")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        TaskFormDialog(
            subjectNames = subjects.map { it.id to it.name },
            onDismiss = { showAddDialog = false },
            onConfirm = {
                    subjectId, title, description, plannedDate, deadline, priority ->
                taskViewModel.addTask(
                    subjectId = subjectId,
                    title = title,
                    description = description,
                    deadline = deadline,
                    priority = priority,
                    estimatedTime = 60,
                    plannedDate = plannedDate
                )
                showAddDialog = false
            }
        )
    }

    taskToEdit?.let { task ->
        TaskFormDialog(
            subjectNames = subjects.map { it.id to it.name },
            initialTask = task,
            onDismiss = { taskToEdit = null },
            onConfirm = {
                    subjectId, title, description, plannedDate, deadline, priority ->
                taskViewModel.updateTask(
                    task.copy(
                        subjectId = subjectId,
                        title = title,
                        description = description,
                        plannedDate = plannedDate,
                        deadline=deadline,
                        priority = priority
                    )
                )
                taskToEdit = null
            }
        )
    }

    taskToDelete?.let { task ->
        AlertDialog(
            onDismissRequest = { taskToDelete = null },
            title = { Text("Supprimer la tâche") },
            text = {
                Text("Voulez-vous vraiment supprimer « ${task.title} » ?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        taskViewModel.deleteTask(task)
                        taskToDelete = null
                    }
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { taskToDelete = null }
                ) {
                    Text("Annuler")
                }
            }
        )
    }
}

@Composable
private fun TaskFormDialog(
    subjectNames: List<Pair<Int, String>>,
    initialTask: StudyTaskEntity? = null,
    onDismiss: () -> Unit,
    onConfirm: (
        Int,     // Identifiant de la matière
        String,  // Titre
        String,  // Description
        Long,    // Date de planification
        Long,    // Date limite
        String   // Priorité
    ) -> Unit
) {
    var title by remember(initialTask) {
        mutableStateOf(initialTask?.title ?: "")
    }

    var description by remember(initialTask) {
        mutableStateOf(initialTask?.description ?: "")
    }

    var selectedSubjectId by remember(initialTask, subjectNames) {
        mutableStateOf(
            initialTask?.subjectId ?: subjectNames.firstOrNull()?.first
        )
    }

    var selectedPriority by remember(initialTask) {
        mutableStateOf(initialTask?.priority ?: "MEDIUM")
    }

    var deadline by remember(initialTask) {
        mutableStateOf(
            initialTask?.deadline ?: System.currentTimeMillis()
        )
    }
    var plannedDate by remember(initialTask) {
        mutableStateOf(
            initialTask?.plannedDate ?: System.currentTimeMillis()
        )
    }

    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var priorityMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    // Contrôle l'ouverture du calendrier de planification.
    var showPlannedDatePicker by remember {
        mutableStateOf(false)
    }
    // Message affiché lorsque les dates ne sont pas cohérentes.
    var dateError by remember {
        mutableStateOf(false)
    }
    val selectedSubjectName = subjectNames.find {
        it.first == selectedSubjectId
    }?.second ?: "Choisir une matière"

    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (initialTask == null) {
                    "Ajouter une tâche"
                } else {
                    "Modifier une tâche"
                }
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (subjectNames.isEmpty()) {
                    Text(
                        "Aucune matière disponible. Ajoutez d'abord une matière.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    Box {
                        OutlinedTextField(
                            value = selectedSubjectName,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Matière") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    subjectMenuExpanded = true
                                }
                        )

                        DropdownMenu(
                            expanded = subjectMenuExpanded,
                            onDismissRequest = {
                                subjectMenuExpanded = false
                            }
                        ) {
                            subjectNames.forEach { subject ->
                                DropdownMenuItem(
                                    text = { Text(subject.second) },
                                    onClick = {
                                        selectedSubjectId = subject.first
                                        subjectMenuExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titre de la tâche") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = description,
                        onValueChange = { description = it },
                        label = { Text("Description") },
                        modifier = Modifier.fillMaxWidth(),
                        minLines = 2,
                        maxLines = 3
                    )

                    // Affiche et permet de choisir la date de planification.
                  Text(
                        "Date de planification : ${
                            dateFormatter.format(Date(plannedDate))
                        }"
                    )

                    TextButton(
                        onClick = { showPlannedDatePicker = true }
                    ) {
                        Text("Choisir la date de planification")
                    }


                    Text("Date de planification : ${formatDate(plannedDate)}")

                    Text("Date limite : ${formatDate(deadline)}")

                    TextButton(
                        onClick = { showDatePicker = true }
                    ) {
                        Text("Choisir la date limite")
                    }
                    // Informe l'étudiant si la date limite est incorrecte.
                    if (dateError) {
                        Text(
                            text = "La date limite doit être égale ou postérieure à la date de planification.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Box {
                        OutlinedTextField(
                            value = priorityLabel(selectedPriority),
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Priorité") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    priorityMenuExpanded = true
                                }
                        )

                        DropdownMenu(
                            expanded = priorityMenuExpanded,
                            onDismissRequest = {
                                priorityMenuExpanded = false
                            }
                        ) {
                            DropdownMenuItem(
                                text = { Text("Faible") },
                                onClick = {
                                    selectedPriority = "LOW"
                                    priorityMenuExpanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Moyenne") },
                                onClick = {
                                    selectedPriority = "MEDIUM"
                                    priorityMenuExpanded = false
                                }
                            )

                            DropdownMenuItem(
                                text = { Text("Élevée") },
                                onClick = {
                                    selectedPriority = "HIGH"
                                    priorityMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val subjectId = selectedSubjectId

                    if (subjectId != null && title.isNotBlank()) {

                        // Vérifie que la date limite n'est pas avant la planification.
                        if (deadline < plannedDate) {
                            dateError = true
                        } else {
                            dateError = false

                            onConfirm(
                                subjectId,
                                title.trim(),
                                description.trim(),
                                plannedDate,
                                deadline,
                                selectedPriority
                            )
                        }
                    }
                },
                enabled = subjectNames.isNotEmpty() &&
                        selectedSubjectId != null &&
                        title.isNotBlank()
            ) {
                Text("Enregistrer")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
    // Affiche le calendrier permettant de choisir la date de planification.
    if (showPlannedDatePicker) {

        val plannedDatePickerState = rememberDatePickerState(
            initialSelectedDateMillis = plannedDate
        )

        DatePickerDialog(
            onDismissRequest = {
                showPlannedDatePicker = false
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        plannedDatePickerState.selectedDateMillis?.let {
                            plannedDate = it
                        }

                        showPlannedDatePicker = false
                    }
                ) {
                    Text("Valider")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showPlannedDatePicker = false
                    }
                ) {
                    Text("Annuler")
                }
            }
        ) {
            DatePicker(state = plannedDatePickerState)
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = deadline
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let {
                            deadline = it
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
    return SimpleDateFormat(
        "dd/MM/yyyy",
        Locale.getDefault()
    ).format(Date(timestamp))
}
