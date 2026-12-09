package com.example.myapp009amynotehub

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityMainBinding
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Odsazení obsahu od status baru a navigační lišty
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(bars.left, bars.top, bars.right, bars.bottom)
            insets
        }

        val noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()

        // Klik na poznámku otevře editaci a předá ID poznámky
        val adapter = NoteAdapter { note ->
            val intent = Intent(this, AddNoteActivity::class.java)
            intent.putExtra(AddNoteActivity.EXTRA_NOTE_ID, note.id)
            startActivity(intent)
        }
        binding.rvNotes.adapter = adapter

        // READ: sledujeme Flow z DB. Při každé změně v tabulce přijde nový seznam.
        // repeatOnLifecycle = sleduje jen když je aktivita vidět, šetří baterii
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                noteDao.getAllNotes().collect { notes ->
                    adapter.submitList(notes)
                    binding.tvEmpty.isVisible = notes.isEmpty()
                }
            }
        }

        // FAB otevře prázdný formulář pro novou poznámku
        binding.fabAddNote.setOnClickListener {
            startActivity(Intent(this, AddNoteActivity::class.java))
        }
    }
}