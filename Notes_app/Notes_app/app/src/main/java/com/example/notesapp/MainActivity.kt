package com.example.notesapp

import NotesViewModel
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.notesapp.data.NotesEntity

class MainActivity : ComponentActivity() {
    private val notesViewModel: NotesViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val navController = rememberNavController()
            val notes = notesViewModel.notes.collectAsState().value

            NavHost(navController = navController, startDestination = "notes_list") {

                composable("notes_list") {
                    NotesScreen(
                        notes = notes,
                        onAdd = { navController.navigate("add_note") },
                        onEdit = { note -> navController.navigate("edit_note/${note.id}") },
                        onDelete = { note -> notesViewModel.delete(note) },
                        onSearch = { query -> notesViewModel.searchNotes(query) }
                    )
                }

                composable("add_note") {
                    AddEditNoteScreen(
                        note = null,
                        onSave = { newNote ->
                            notesViewModel.insert(newNote)
                            navController.popBackStack()
                        }
                    )
                }

                composable(
                    "edit_note/{noteId}",
                    arguments = listOf(navArgument("noteId") { type = NavType.IntType })
                ) { backStackEntry ->
                    val noteId = backStackEntry.arguments?.getInt("noteId")
                    val note = notes.find { it.id == noteId }
                    AddEditNoteScreen(
                        note = note,
                        onSave = { updatedNote ->
                            notesViewModel.update(updatedNote)
                            navController.popBackStack()
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun NotesScreen(
    notes: List<NotesEntity>,
    onAdd: () -> Unit,
    onEdit: (NotesEntity) -> Unit,
    onDelete: (NotesEntity) -> Unit,
    onSearch: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = searchQuery,
            onValueChange = {
                searchQuery = it
                onSearch(it)
            },
            label = { Text("Search Notes") },
            modifier = Modifier.fillMaxWidth()
         )

        Spacer(Modifier.height(16.dp))

        // Notes list (scrollable in remaining space)
        LazyColumn(
            modifier = Modifier.weight(1f)
        ) {
            items(notes) { note ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp)
                        .clickable { onEdit(note) },
                    colors = CardDefaults.cardColors(
                        containerColor = Color.Gray.copy(alpha = 0.1f) // grey background
                    )
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(note.title, style = MaterialTheme.typography.titleLarge)
                        Text(note.description, style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { onDelete(note) },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,   // red background
                                contentColor = MaterialTheme.colorScheme.onError    // white text
                            )
                        ) {
                            Text("Delete")
                        }
                    }
                }
            }
        }

        // Add Note button pinned at bottom with black color
        Button(
            onClick = onAdd,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,  // Black background
                contentColor = Color.White     // White text
            )
        ) {
            Text("Add Note")
        }
    }
}

@Composable
fun AddEditNoteScreen(
    note: NotesEntity? = null,
    onSave: (NotesEntity) -> Unit
) {
    var title by remember { mutableStateOf(note?.title ?: "") }
    var description by remember { mutableStateOf(note?.description ?: "") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        OutlinedTextField(
            value = title,
            onValueChange = { title = it },
            label = { Text("Title") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.height(8.dp))

        OutlinedTextField(
            value = description,
            onValueChange = { description = it },
            label = { Text("Description") },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(Modifier.weight(1f)) // pushes button to bottom

        Button(

            onClick = {
                if (title.isNotEmpty()) {
                    onSave(
                        NotesEntity(
                            id = note?.id ?: 0,
                            title = title,
                            description = description
                        )
                    )
                }
            },

                    modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color.Black,
                contentColor = Color.White
            )
        ) {
            Text("Save")
        }
    }
}
