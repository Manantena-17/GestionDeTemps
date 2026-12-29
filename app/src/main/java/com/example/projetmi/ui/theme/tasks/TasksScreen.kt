package com.example.projetmi.ui.theme.tasks

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.projetmi.data.entity.StudyTaskEntity
import com.example.projetmi.util.jour
import com.example.projetmi.viewmodel.StudyTaskViewModel
import com.example.projetmi.viewmodel.SubjectViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val statuts = listOf("TODO", "IN_PROGRESS", "COMPLETED")
private val priorites = listOf("LOW", "MEDIUM", "HIGH")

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

    // Filtres (null = tout afficher) et tri.
    var subjectFilter by rememberSaveable { mutableStateOf<Int?>(null) }
    var statusFilter by rememberSaveable { mutableStateOf<String?>(null) }
    var sortByPriority by rememberSaveable { mutableStateOf(false) }
    // Texte recherché dans les titres.
    var search by rememberSaveable { mutableStateOf("") }

    val visibleTasks = tasks
        .filter { it.title.contains(search.trim(), ignoreCase = true) }
        .filter { subjectFilter == null || it.subjectId == subjectFilter }
        .filter { statusFilter == null || it.status == statusFilter }
        .let { liste ->
            if (sortByPriority) {
                // Élevée d'abord, puis échéance la plus proche.
                liste.sortedWith(
                    compareByDescending<StudyTaskEntity> { priorites.indexOf(it.priority) }
                        .thenBy { it.deadline }
                )
            } else {
                liste.sortedBy { it.deadline }
            }
        }

    // Une seule liste : l'en-tête défile avec les tâches (petits écrans).
    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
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

                Spacer(modifier = Modifier.height(8.dp))

                OutlinedTextField(
                    value = search,
                    onValueChange = { search = it },
                    label = { Text("Rechercher par titre") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true
                )

                MenuChoix(
                    texte = "Matière : " +
                            (subjects.find { it.id == subjectFilter }?.name ?: "Toutes"),
                    options = listOf<Pair<Int?, String>>(null to "Toutes") +
                            subjects.map { it.id to it.name },
                    onChoix = { subjectFilter = it }
                )

                MenuChoix(
                    texte = "Statut : " + (statusFilter?.let { statusLabel(it) } ?: "Tous"),
                    options = listOf<Pair<String?, String>>(null to "Tous") +
                            statuts.map { it to statusLabel(it) },
                    onChoix = { statusFilter = it }
                )

                MenuChoix(
                    texte = "Trier par : " + if (sortByPriority) "Priorité" else "Échéance",
                    options = listOf(false to "Échéance", true to "Priorité"),
                    onChoix = { sortByPriority = it }
                )

                Spacer(modifier = Modifier.height(8.dp))
            }
        }

        if (visibleTasks.isEmpty()) {
            item {
                Text(
                    when {
                        subjects.isEmpty() -> "Ajoutez d'abord une matière, puis une tâche."
                        tasks.isEmpty() -> "Aucune tâche enregistrée. Ajoutez-en une pour commencer."
                        else -> "Aucune tâche ne correspond à la recherche ou aux filtres."
                    }
                )
            }
        }

        items(items = visibleTasks, key = { it.id }) { task ->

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
                    if (task.description.isNotBlank()) {
                        Text("Description : ${task.description}")
                    }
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
                        TextButton(onClick = { taskToEdit = task }) {
                            Text("Modifier")
                        }

                        TextButton(onClick = { taskToDelete = task }) {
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
                        Text(
                            when (task.status) {
                                "TODO" -> "Commencer"
                                "IN_PROGRESS" -> "Terminer"
                                else -> "Remettre à faire"
                            }
                        )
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
                    subjectId, title, description, plannedDate, deadline, priority, duration ->
                taskViewModel.addTask(
                    subjectId = subjectId,
                    title = title,
                    description = description,
                    deadline = deadline,
                    priority = priority,
                    estimatedTime = duration,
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
                    subjectId, title, description, plannedDate, deadline, priority, duration ->
                taskViewModel.updateTask(
                    task.copy(
                        subjectId = subjectId,
                        title = title,
                        description = description,
                        plannedDate = plannedDate,
                        deadline = deadline,
                        priority = priority,
                        estimatedTime = duration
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
                TextButton(onClick = { taskToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

// Bouton qui ouvre une liste de choix.
@Composable
private fun <T> MenuChoix(
    texte: String,
    options: List<Pair<T, String>>,
    onChoix: (T) -> Unit
) {
    var ouvert by remember { mutableStateOf(false) }

    Box {
        OutlinedButton(
            onClick = { ouvert = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(texte)
        }

        DropdownMenu(
            expanded = ouvert,
            onDismissRequest = { ouvert = false }
        ) {
            options.forEach { (valeur, libelle) ->
                DropdownMenuItem(
                    text = { Text(libelle) },
                    onClick = {
                        onChoix(valeur)
                        ouvert = false
                    }
                )
            }
        }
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
        String,  // Priorité
        Int      // Durée en minutes
    ) -> Unit
) {
    var title by remember(initialTask) {
        mutableStateOf(initialTask?.title ?: "")
    }
    var description by remember(initialTask) {
        mutableStateOf(initialTask?.description ?: "")
    }
    var selectedSubjectId by remember(initialTask, subjectNames) {
        mutableStateOf(initialTask?.subjectId ?: subjectNames.firstOrNull()?.first)
    }
    var selectedPriority by remember(initialTask) {
        mutableStateOf(initialTask?.priority ?: "MEDIUM")
    }
    var duration by remember(initialTask) {
        mutableStateOf((initialTask?.estimatedTime ?: 60).toString())
    }
    var deadline by remember(initialTask) {
        mutableStateOf(initialTask?.deadline ?: System.currentTimeMillis())
    }
    var plannedDate by remember(initialTask) {
        mutableStateOf(initialTask?.plannedDate ?: System.currentTimeMillis())
    }

    var showDatePicker by remember { mutableStateOf(false) }
    // Contrôle l'ouverture du calendrier de planification.
    var showPlannedDatePicker by remember { mutableStateOf(false) }
    // Message affiché lorsque les dates ne sont pas cohérentes.
    var dateError by remember { mutableStateOf(false) }

    val minutes = duration.toIntOrNull() ?: 0
    val formValide = selectedSubjectId != null && title.isNotBlank() && minutes > 0

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (initialTask == null) "Ajouter une tâche" else "Modifier une tâche")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (subjectNames.isEmpty()) {
                    Text(
                        "Aucune matière disponible. Ajoutez d'abord une matière.",
                        color = MaterialTheme.colorScheme.error
                    )
                } else {
                    MenuChoix(
                        texte = "Matière : " + (subjectNames.find {
                            it.first == selectedSubjectId
                        }?.second ?: "Choisir"),
                        options = subjectNames,
                        onChoix = { selectedSubjectId = it }
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text("Titre de la tâche") },
                        isError = title.isBlank(),
                        supportingText = {
                            if (title.isBlank()) Text("Le titre est obligatoire.")
                        },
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

                    OutlinedTextField(
                        value = duration,
                        onValueChange = { saisie ->
                            duration = saisie.filter { it.isDigit() }.take(4)
                        },
                        label = { Text("Durée estimée (minutes)") },
                        isError = minutes <= 0,
                        supportingText = {
                            if (minutes <= 0) Text("Saisissez une durée supérieure à 0.")
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Text("Date de planification : ${formatDate(plannedDate)}")

                    TextButton(onClick = { showPlannedDatePicker = true }) {
                        Text("Choisir la date de planification")
                    }

                    Text("Date limite : ${formatDate(deadline)}")

                    TextButton(onClick = { showDatePicker = true }) {
                        Text("Choisir la date limite")
                    }

                    // Informe l'étudiant si la date limite est incorrecte.
                    if (dateError) {
                        Text(
                            text = "La date limite doit être égale ou postérieure à la date de planification.",
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    MenuChoix(
                        texte = "Priorité : " + priorityLabel(selectedPriority),
                        options = priorites.map { it to priorityLabel(it) },
                        onChoix = { selectedPriority = it }
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val subjectId = selectedSubjectId

                    if (subjectId != null) {
                        // Vérifie que la date limite n'est pas avant la planification.
                        if (jour(deadline) < jour(plannedDate)) {
                            dateError = true
                        } else {
                            dateError = false
                            onConfirm(
                                subjectId,
                                title.trim(),
                                description.trim(),
                                plannedDate,
                                deadline,
                                selectedPriority,
                                minutes
                            )
                        }
                    }
                },
                enabled = formValide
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
            onDismissRequest = { showPlannedDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        plannedDatePickerState.selectedDateMillis?.let {
                            plannedDate = it
                            dateError = false
                        }
                        showPlannedDatePicker = false
                    }
                ) {
                    Text("Valider")
                }
            },
            dismissButton = {
                TextButton(onClick = { showPlannedDatePicker = false }) {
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
                            dateError = false
                        }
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
    return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date(timestamp))
}