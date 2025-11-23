package com.android.vyomanote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewmodel.compose.viewModel

// ------------------------------------------------------------
// DATA MODEL
// ------------------------------------------------------------
data class Note(val id: Int, val text: String)


// ------------------------------------------------------------
// VIEWMODEL
// ------------------------------------------------------------
class NotesViewModel : ViewModel() {

    private var noteId = 0
    var notes = mutableStateListOf<Note>()
        private set

    fun addNote(text: String) {
        if (text.isNotBlank()) {
            notes.add(Note(id = noteId++, text = text))
        }
    }

    fun deleteNote(note: Note) {
        notes.remove(note)
    }

    fun updateNote(id: Int, newText: String) {
        val index = notes.indexOfFirst { it.id == id }
        if (index != -1) {
            notes[index] = notes[index].copy(text = newText)
        }
    }
}


// ------------------------------------------------------------
// MAIN ACTIVITY
// ------------------------------------------------------------
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            NoteApp()
        }
    }
}


// ------------------------------------------------------------
// UI: FULL MODERN NOTE APP
// ------------------------------------------------------------
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NoteApp(viewModel: NotesViewModel = viewModel()) {

    var text by remember { mutableStateOf("") }
    var isEditing by remember { mutableStateOf(false) }
    var editNoteId by remember { mutableStateOf(-1) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Vyoma Note") }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .padding(padding)
                .padding(16.dp)
        ) {

            OutlinedTextField(
                value = text,
                onValueChange = { text = it },
                label = { Text(if (isEditing) "Edit note" else "Write a note") },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            Button(
                onClick = {
                    if (isEditing) {
                        viewModel.updateNote(editNoteId, text)
                        isEditing = false
                    } else {
                        viewModel.addNote(text)
                    }
                    text = ""
                },
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (isEditing) "Update Note" else "Add Note")
            }

            Spacer(Modifier.height(20.dp))

            LazyColumn {
                items(viewModel.notes) { note ->
                    NoteItem(
                        note = note,
                        onEdit = {
                            text = note.text
                            isEditing = true
                            editNoteId = note.id
                        },
                        onDelete = { viewModel.deleteNote(note) }
                    )
                }
            }
        }
    }
}


// ------------------------------------------------------------
// UI: NOTE ITEM CARD
// ------------------------------------------------------------
@Composable
fun NoteItem(note: Note, onEdit: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 6.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 5.dp)
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {

            Text(
                text = note.text,
                modifier = Modifier.weight(1f)
            )

            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Edit")
            }

            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = "Delete")
            }
        }
    }
}