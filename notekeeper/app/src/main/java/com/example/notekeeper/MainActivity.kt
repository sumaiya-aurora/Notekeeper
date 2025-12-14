@file:OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)

package com.example.notekeeper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import com.example.notekeeper.model.Note
import com.example.notekeeper.ui.NoteCard
import com.example.notekeeper.ui.SearchBar
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = Prefs(this)
        setContent {
            MaterialTheme(colorScheme = lightColorScheme()) {
                val notes = remember { mutableStateListOf<Note>().also { it.addAll(prefs.loadNotes()) } }
                var showDialog by remember { mutableStateOf(false) }
                var editingIndex by remember { mutableStateOf<Int?>(null) }
                var searchQuery by remember { mutableStateOf(TextFieldValue("")) }
                var showDeleteConfirmIndex by remember { mutableStateOf<Int?>(null) }

                LaunchedEffect(notes) {
                    snapshotFlow { notes.toList() }.collect { prefs.saveNotes(it) }
                }

                Scaffold(
                    topBar = {
                        Surface(tonalElevation = 1.dp) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                SearchBar(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    modifier = Modifier.fillMaxWidth(0.94f)
                                )
                            }
                        }
                    },
                    floatingActionButton = {
                        ExtendedFloatingActionButton(
                            text = { Text("New note") },
                            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                            onClick = { editingIndex = null; showDialog = true }
                        )
                    },
                    modifier = Modifier.background(AppColors.Background)
                ) { paddingValues ->
                    // If editing, show full-screen editor instead of grid
                    if (showDialog) {
                        val noteToEdit = editingIndex?.let { notes[it] }
                        com.example.notekeeper.ui.NoteEditor(
                            initialNote = noteToEdit,
                            onClose = { editedNote: Note? ->
                                if (editedNote != null) {
                                    if (editingIndex == null) {
                                        notes.add(0, editedNote)
                                    } else {
                                        val idx = editingIndex!!
                                        if (idx in 0 until notes.size) {
                                            notes[idx] = editedNote
                                        }
                                    }
                                }
                                showDialog = false
                            },
                            onDelete = {
                                val idx = editingIndex
                                if (idx != null && idx in 0 until notes.size) {
                                    notes.removeAt(idx)
                                }
                                showDialog = false
                            },
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        )
                    } else {
                        val filtered = notes.filter { it.title.contains(searchQuery.text, ignoreCase = true) || it.content.contains(searchQuery.text, ignoreCase = true) }
                        LazyVerticalStaggeredGrid(
                            columns = StaggeredGridCells.Adaptive(minSize = 180.dp),
                            contentPadding = PaddingValues(8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalItemSpacing = 8.dp,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(paddingValues)
                        ) {
                            items(filtered, key = { it.hashCode() }) { note ->
                                NoteCard(
                                    note = note,
                                    onClick = {
                                        editingIndex = notes.indexOf(note)
                                        showDialog = true
                                    },
                                    onLongPress = {
                                        showDeleteConfirmIndex = notes.indexOf(note)
                                    }
                                )
                            }
                        }
                    }

                    // Delete confirmation dialog
                    showDeleteConfirmIndex?.let { delIdx ->
                        AlertDialog(
                            onDismissRequest = { showDeleteConfirmIndex = null },
                            confirmButton = {
                                TextButton(onClick = {
                                    notes.removeAt(delIdx)
                                    showDeleteConfirmIndex = null
                                }) { Text("Delete") }
                            },
                            dismissButton = {
                                TextButton(onClick = { showDeleteConfirmIndex = null }) { Text("Cancel") }
                            },
                            title = { Text("Delete note?") },
                            text = { Text("This action cannot be undone.") }
                        )
                    }
                }
            }
        }
    }
}
