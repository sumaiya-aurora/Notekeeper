package com.example.notekeeper.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.notekeeper.AppColors
import com.example.notekeeper.model.ChecklistItem

// A single checklist row: text field + checkbox aligned to the right
@Composable
fun ChecklistItemRow(
    item: ChecklistItem,
    onItemChange: (ChecklistItem) -> Unit,
) {
    var text by remember { mutableStateOf(item.text) }
    var checked by remember { mutableStateOf(item.checked) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        TextField(
            value = text,
            onValueChange = {
                text = it
                onItemChange(item.copy(text = it, checked = checked))
            },
            modifier = Modifier.weight(1f),
            textStyle = TextStyle(color = AppColors.Text, fontSize = 16.sp),
            singleLine = true,
            placeholder = { Text("Checklist item", color = AppColors.Text.copy(alpha = 0.6f)) }
        )
        Spacer(modifier = Modifier.width(8.dp))
        Checkbox(
            checked = checked,
            onCheckedChange = {
                checked = it
                onItemChange(item.copy(text = text, checked = it))
            }
        )
    }
}
