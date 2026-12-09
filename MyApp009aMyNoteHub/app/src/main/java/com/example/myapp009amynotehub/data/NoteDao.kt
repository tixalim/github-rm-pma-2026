package com.example.myapp009amynotehub.data

import androidx.room3.Dao
import androidx.room3.Delete
import androidx.room3.Insert
import androidx.room3.Query
import androidx.room3.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface NoteDao {

    // CREATE - vloží novou poznámku
    @Insert
    suspend fun insert(note: Note)

    // READ - všechny poznámky jako Flow, seznam se sám aktualizuje při změně v DB
    @Query("SELECT * FROM note_table ORDER BY id DESC")
    fun getAllNotes(): Flow<List<Note>>

    // READ - jedna poznámka podle ID (pro úpravu)
    @Query("SELECT * FROM note_table WHERE id = :id")
    suspend fun getById(id: Int): Note?

    // UPDATE - uloží změny existující poznámky
    @Update
    suspend fun update(note: Note)

    // DELETE - smaže poznámku
    @Delete
    suspend fun delete(note: Note)
}