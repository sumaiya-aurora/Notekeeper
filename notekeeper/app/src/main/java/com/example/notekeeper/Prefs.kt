package com.example.notekeeper

import android.content.Context
import android.content.SharedPreferences
import com.example.notekeeper.model.Note
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken

// Simple SharedPreferences helper using Gson to persist the notes list.
// Keeps code beginner-friendly: no databases, no repositories.
class Prefs(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("notekeeper_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()

    fun saveNotes(notes: List<Note>) {
        val json = gson.toJson(notes)
        prefs.edit().putString(KEY_NOTES_JSON, json).apply()
    }

    fun loadNotes(): MutableList<Note> {
        val json = prefs.getString(KEY_NOTES_JSON, null) ?: return mutableListOf()
        return try {
            val type = object : TypeToken<MutableList<Note>>() {}.type
            gson.fromJson<MutableList<Note>>(json, type) ?: mutableListOf()
        } catch (_: Exception) {
            mutableListOf()
        }
    }

    companion object {
        private const val KEY_NOTES_JSON = "notes_json"
    }
}
