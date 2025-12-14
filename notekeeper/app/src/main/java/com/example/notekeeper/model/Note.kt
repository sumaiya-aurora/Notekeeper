package com.example.notekeeper.model

// Note data model
// Supports title/content, a simple note-level checked flag,
// and optional checklist items (Google Keep-style)
data class Note(
    var title: String = "",
    var content: String = "",
    var isChecked: Boolean = false,
    var checklist: MutableList<ChecklistItem> = mutableListOf()
)
