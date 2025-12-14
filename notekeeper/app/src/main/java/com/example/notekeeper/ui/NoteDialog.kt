package com.example.notekeeper.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notekeeper.AppColors
import com.example.notekeeper.model.ChecklistItem
import com.example.notekeeper.model.Note

// Add/Edit Note dialog composable.
// Lets users edit title, content, and manage checklist items.
@Composable
fun NoteDialog(
    initialNote: Note?,
    onDismiss: () -> Unit,
    onSave: (Note) -> Unit
) {
    var title by remember { mutableStateOf(initialNote?.title ?: "") }
    var content by remember { mutableStateOf(initialNote?.content ?: "") }
    var checklist by remember { mutableStateOf(initialNote?.checklist?.toMutableList() ?: mutableListOf()) }
    val isChecked = initialNote?.isChecked ?: false

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            Button(onClick = {
                val note = Note(
                    title = title,
                    content = content,
                    isChecked = isChecked,
                    checklist = checklist
                )
                onSave(note)
            }) {
                Text("Save")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
        title = { Text(text = if (initialNote == null) "Add Note" else "Edit Note") },
        text = {
            Column(modifier = Modifier.fillMaxWidth()) {
                TextField(
                    value = title,
                    onValueChange = { title = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = AppColors.Text, fontSize = 18.sp),
                    placeholder = { Text("Title", color = AppColors.Text.copy(alpha = 0.6f)) }
                )
                Spacer(modifier = Modifier.height(8.dp))
                TextField(
                    value = content,
                    onValueChange = { content = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = AppColors.Text, fontSize = 16.sp),
                    placeholder = { Text("Content", color = AppColors.Text.copy(alpha = 0.6f)) }
                )
                Spacer(modifier = Modifier.height(12.dp))

                Text("Checklist", style = MaterialTheme.typography.titleSmall, color = AppColors.Text)
                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(modifier = Modifier.heightIn(max = 240.dp)) {
                    itemsIndexed(checklist) { idx, item ->
                        ChecklistItemRow(item = item) { changed ->
                            checklist[idx] = changed
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Button(onClick = { checklist.add(ChecklistItem()) }) {
                    Text("Add checklist item")
                }
            }
        }
    )
}
