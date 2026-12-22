
package com.example.projetmi.ui.theme.tasks

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
            Text(
                text = "Aucune tâche enregistrée.",
                style = MaterialTheme.typography.bodyLarge
            )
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
                            Text("Priorité : ${task.priority}")
                            Text("Durée estimée : ${task.estimatedTime} minutes")
                            Text("Statut : ${task.status}")
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddTaskDialog(
            subjectNames = subjects.map { it.id to it.name },
            onDismiss = { showAddDialog = false },
            onConfirm = { subjectId, title, description, deadline, priority ->
                taskViewModel.addTask(
                    subjectId = subjectId,
                    title = title,
                    description = description,
                    deadline = deadline,
                    priority = priority,
                    estimatedTime = 60,
                    plannedDate = deadline
                )
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddTaskDialog(
    subjectNames: List<Pair<Int, String>>,
    onDismiss: () -> Unit,
    onConfirm: (
        Int,
        String,
        String,
        Long,
        String
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedSubjectId by remember(subjectNames) {
        mutableStateOf(subjectNames.firstOrNull()?.first)
    }
    var selectedPriority by remember { mutableStateOf("MEDIUM") }
    var deadline by remember { mutableStateOf(System.currentTimeMillis()) }

    var subjectMenuExpanded by remember { mutableStateOf(false) }
    var priorityMenuExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedSubjectName = subjectNames.find {
        it.first == selectedSubjectId
    }?.second ?: "Choisir une matière"

    val dateFormatter = remember {
        SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text("Ajouter une tâche")
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (subjectNames.isEmpty()) {
                    Text(
                        text = "Aucune matière disponible. Ajoutez d'abord une matière.",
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

                    Text("Date limite : ${dateFormatter.format(Date(deadline))}")

                    TextButton(
                        onClick = { showDatePicker = true }
                    ) {
                        Text("Choisir une date")
                    }

                    Box {
                        OutlinedTextField(
                            value = when (selectedPriority) {
                                "LOW" -> "Faible"
                                "HIGH" -> "Élevée"
                                else -> "Moyenne"
                            },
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

                    if (
                        subjectId != null &&
                        title.isNotBlank()
                    ) {
                        onConfirm(
                            subjectId,
                            title.trim(),
                            description.trim(),
                            deadline,
                            selectedPriority
                        )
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
