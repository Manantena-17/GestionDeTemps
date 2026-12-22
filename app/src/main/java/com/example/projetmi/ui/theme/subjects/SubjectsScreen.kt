
package com.example.projetmi.ui.theme.subjects

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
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

    // Contrôle l'ouverture du formulaire d'ajout.
    var showAddDialog by remember { mutableStateOf(false) }

    // Stocke la matière à modifier.
    var subjectToEdit by remember {
        mutableStateOf<SubjectEntity?>(null)
    }

    // Stocke la matière à supprimer.
    var subjectToDelete by remember {
        mutableStateOf<SubjectEntity?>(null)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Text(text = "Mes matières")

        Spacer(modifier = Modifier.padding(8.dp))

        Button(
            onClick = { showAddDialog = true },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Ajouter une matière")
        }

        Spacer(modifier = Modifier.padding(8.dp))

        if (subjects.isEmpty()) {
            Text("Aucune matière enregistrée.")
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(subjects, key = { it.id }) { subject ->

                    Card(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp)
                        ) {
                            Text(text = subject.name)

                            Text(text = subject.description)

                            Row(
                                horizontalArrangement = Arrangement.End,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                TextButton(
                                    onClick = {
                                        subjectToEdit = subject
                                    }
                                ) {
                                    Text("Modifier")
                                }

                                TextButton(
                                    onClick = {
                                        subjectToDelete = subject
                                    }
                                ) {
                                    Text("Supprimer")
                                }
                            }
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
            title = "Nouvelle matière",
            confirmLabel = "Enregistrer",
            onDismiss = {
                showAddDialog = false
            },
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
            title = "Modifier la matière",
            confirmLabel = "Enregistrer les modifications",
            onDismiss = {
                subjectToEdit = null
            },
            onConfirm = { name, description ->
                viewModel.updateSubject(
                    subject.copy(
                        name = name,
                        description = description
                    )
                )
                subjectToEdit = null
            }
        )
    }

    // Confirmation avant suppression.
    subjectToDelete?.let { subject ->
        AlertDialog(
            onDismissRequest = {
                subjectToDelete = null
            },
            title = {
                Text("Supprimer cette matière ?")
            },
            text = {
                Text(
                    "La suppression effacera également ses tâches."
                )
            },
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
                TextButton(
                    onClick = {
                        subjectToDelete = null
                    }
                ) {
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
    title: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (String, String) -> Unit
) {
    // Initialise les champs avec les valeurs reçues.
    var name by remember(initialName) {
        mutableStateOf(initialName)
    }

    var description by remember(initialDescription) {
        mutableStateOf(initialDescription)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(title)
        },
        text = {
            Column {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = {
                        Text("Nom de la matière")
                    },
                    singleLine = true
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = {
                        Text("Description")
                    }
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    if (name.isNotBlank()) {
                        onConfirm(
                            name.trim(),
                            description.trim()
                        )
                    }
                },
                enabled = name.isNotBlank()
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss
            ) {
                Text("Annuler")
            }
        }
    )
}
