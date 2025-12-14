package com.example.notekeeper.model

// Simple checklist item data model
// 'text' is the item content; 'checked' indicates completion state
data class ChecklistItem(
    var text: String = "",
    var checked: Boolean = false
)
