package com.example.myapp009amynotehub.data

import androidx.room3.Entity
import androidx.room3.PrimaryKey

// Jedna poznámka = jeden řádek v tabulce note_table
@Entity(tableName = "note_table")
data class Note(
    @PrimaryKey(autoGenerate = true) val id: Int = 0, // ID se generuje automaticky
    val title: String,   // Název poznámky
    val content: String  // Obsah poznámky
)