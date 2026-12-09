package com.example.myapp009amynotehub.data

import android.content.Context
import androidx.room3.Room

// Singleton: databáze se vytvoří jen jednou pro celou aplikaci
object NoteHubDatabaseInstance {

    // @Volatile = změnu hodnoty uvidí všechna vlákna okamžitě
    @Volatile
    private var INSTANCE: NoteHubDatabase? = null

    fun getDatabase(context: Context): NoteHubDatabase {
        return INSTANCE ?: synchronized(this) {
            val instance = Room.databaseBuilder(
                context.applicationContext,
                NoteHubDatabase::class.java,
                "notehub_database"
            ).build()
            INSTANCE = instance
            instance
        }
    }
}