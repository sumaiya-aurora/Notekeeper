package com.example.notekeeper.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notekeeper.AppColors
import com.example.notekeeper.model.ChecklistItem
import com.example.notekeeper.model.Note
import androidx.compose.foundation.shape.RoundedCornerShape

@Composable
fun NoteEditor(
    initialNote: Note?,
    onClose: (Note?) -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    val checklist = remember { mutableStateListOf<ChecklistItem>().apply { initialNote?.checklist?.let { addAll(it) } } }
    var isChecked by remember { mutableStateOf(initialNote?.isChecked ?: false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    fun buildNote(): Note? {
        val isEmpty = title.isBlank() && content.isBlank() && checklist.all { it.text.isBlank() }
        return if (isEmpty) null else Note(title = title, content = content, isChecked = isChecked, checklist = checklist.toMutableList())
    }

    BackHandler {
        onClose(buildNote())
    }

    Scaffold(
        topBar = {
            Row(modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                Text(text = "Title", style = MaterialTheme.typography.titleSmall, color = AppColors.Text.copy(alpha = 0.7f))
                Spacer(modifier = Modifier.weight(1f))
                IconButton(onClick = { showDeleteConfirm = true }) {
                    Icon(Icons.Filled.Delete, contentDescription = "Delete")
                }
                Spacer(modifier = Modifier.width(4.dp))
                IconButton(onClick = { onClose(buildNote()) }) {
                    Icon(Icons.Filled.Check, contentDescription = "Done")
                }
            }
        },
        bottomBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = { onClose(buildNote()) }) { Text("Close") }
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Surface(tonalElevation = 2.dp, shape = RoundedCornerShape(12.dp)) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        TextField(
                            value = title,
                            onValueChange = { title = it },
                            modifier = Modifier.fillMaxWidth(),
                            textStyle = TextStyle(color = AppColors.Text, fontSize = 20.sp),
                            placeholder = { Text("Title", color = AppColors.Text.copy(alpha = 0.6f)) },
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        TextField(
                            value = content,
                            onValueChange = { content = it },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 160.dp),
                            textStyle = TextStyle(color = AppColors.Text, fontSize = 16.sp),
                            placeholder = { Text("Note", color = AppColors.Text.copy(alpha = 0.6f)) }
                        )
                    }
                }
            }
            item {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Checklist", style = MaterialTheme.typography.titleSmall, color = AppColors.Text)
                    IconButton(onClick = { checklist.add(ChecklistItem()) }) {
                        Icon(Icons.Filled.Add, contentDescription = "Add item")
                    }
                }
            }
            itemsIndexed(checklist) { idx, item: ChecklistItem ->
                ChecklistItemRow(item = item) { changed ->
                    checklist[idx] = changed
                }
            }
            item { Spacer(modifier = Modifier.height(96.dp)) }
        }

        if (showDeleteConfirm) {
            AlertDialog(
                onDismissRequest = { showDeleteConfirm = false },
                confirmButton = {
                    TextButton(onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    }) { Text("Delete") }
                },
                dismissButton = {
                    TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
                },
                title = { Text("Delete this note?") },
                text = { Text("This action cannot be undone.") }
            )
        }
    }
}
