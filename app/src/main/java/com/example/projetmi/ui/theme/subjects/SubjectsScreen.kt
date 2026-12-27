package com.example.projetmi.ui.theme.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.example.projetmi.data.entity.SubjectEntity
import com.example.projetmi.viewmodel.SubjectViewModel

@Composable
fun SubjectsScreen(
    viewModel: SubjectViewModel = hiltViewModel()
) {
    // Observe les matières enregistrées dans Room.
    val subjects by viewModel.subjects.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var subjectToEdit by remember { mutableStateOf<SubjectEntity?>(null) }
    var subjectToDelete by remember { mutableStateOf<SubjectEntity?>(null) }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(horizontal = 16.dp),
        contentPadding = PaddingValues(vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "Mes matières",
                    style = MaterialTheme.typography.headlineMedium
                )

                Button(
                    onClick = { showAddDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Ajouter une matière")
                }
            }
        }

        if (subjects.isEmpty()) {
            item {
                Text("Aucune matière enregistrée. Ajoutez-en une pour commencer.")
            }
        }

        items(subjects, key = { it.id }) { subject ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = subject.name,
                        style = MaterialTheme.typography.titleMedium
                    )

                    if (subject.description.isNotBlank()) {
                        Text(text = subject.description)
                    }

                    Row(
                        horizontalArrangement = Arrangement.End,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        TextButton(onClick = { subjectToEdit = subject }) {
                            Text("Modifier")
                        }

                        TextButton(onClick = { subjectToDelete = subject }) {
                            Text("Supprimer")
                        }
                    }
                }
            }
        }
    }

    // Formulaire d'ajout.
    if (showAddDialog) {
        SubjectFormDialog(
            initialName = "",
            initialDescription = "",
            existingNames = subjects.map { it.name },
            title = "Nouvelle matière",
            confirmLabel = "Enregistrer",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, description ->
                viewModel.addSubject(name, description)
                showAddDialog = false
            }
        )
    }

    // Formulaire de modification.
    subjectToEdit?.let { subject ->
        SubjectFormDialog(
            initialName = subject.name,
            initialDescription = subject.description,
            // La matière modifiée peut garder son propre nom.
            existingNames = subjects.filter { it.id != subject.id }.map { it.name },
            title = "Modifier la matière",
            confirmLabel = "Enregistrer",
            onDismiss = { subjectToEdit = null },
            onConfirm = { name, description ->
                viewModel.updateSubject(
                    subject.copy(name = name, description = description)
                )
                subjectToEdit = null
            }
        )
    }

    // Confirmation avant suppression.
    subjectToDelete?.let { subject ->
        AlertDialog(
            onDismissRequest = { subjectToDelete = null },
            title = { Text("Supprimer cette matière ?") },
            text = { Text("La suppression effacera également ses tâches.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteSubject(subject)
                        subjectToDelete = null
                    }
                ) {
                    Text("Supprimer")
                }
            },
            dismissButton = {
                TextButton(onClick = { subjectToDelete = null }) {
                    Text("Annuler")
                }
            }
        )
    }
}

// Formulaire réutilisable pour ajouter ou modifier une matière.
@Composable
fun SubjectFormDialog(
    initialName: String,
    initialDescription: String,
    existingNames: List<String>,
    title: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    var name by remember(initialName) { mutableStateOf(initialName) }
    var description by remember(initialDescription) { mutableStateOf(initialDescription) }

    // Message d'erreur, ou null si le nom est valide.
    val nameError = when {
        name.isBlank() -> "Le nom est obligatoire."
        existingNames.any { it.equals(name.trim(), ignoreCase = true) } ->
            "Une matière porte déjà ce nom."
        else -> null
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nom de la matière") },
                    isError = nameError != null,
                    supportingText = { nameError?.let { Text(it) } },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Description (facultative)") }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = { onConfirm(name.trim(), description.trim()) },
                enabled = nameError == null
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Annuler")
            }
        }
    )
}