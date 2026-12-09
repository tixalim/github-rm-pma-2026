package com.example.myapp009amynotehub

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.lifecycle.lifecycleScope
import com.example.myapp009amynotehub.data.Note
import com.example.myapp009amynotehub.data.NoteHubDatabaseInstance
import com.example.myapp009amynotehub.databinding.ActivityAddNoteBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import kotlinx.coroutines.launch

// Jedna obrazovka pro přidání i úpravu poznámky.
// Když přijde ID poznámky v intentu, jde o úpravu, jinak o novou poznámku.
class AddNoteActivity : AppCompatActivity() {

    private lateinit var binding: ActivityAddNoteBinding
    private var existingNote: Note? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityAddNoteBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Odsazení od systémových lišt i od klávesnice (ime)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.ime()
            )
            val pad = (16 * resources.displayMetrics.density).toInt()
            v.setPadding(bars.left + pad, bars.top + pad, bars.right + pad, bars.bottom + pad)
            insets
        }

        val noteDao = NoteHubDatabaseInstance.getDatabase(this).noteDao()
        val noteId = intent.getIntExtra(EXTRA_NOTE_ID, 0)

        // Režim úpravy: načteme poznámku z DB a vyplníme formulář
        if (noteId != 0) {
            binding.tvScreenTitle.setText(R.string.edit_note)
            binding.btnDeleteNote.isVisible = true
            lifecycleScope.launch {
                existingNote = noteDao.getById(noteId)
                existingNote?.let {
                    binding.editTextTitle.setText(it.title)
                    binding.editTextContent.setText(it.content)
                }
            }
        }

        // CREATE / UPDATE
        binding.btnSaveNote.setOnClickListener {
            val title = binding.editTextTitle.text.toString().trim()
            val content = binding.editTextContent.text.toString().trim()

            if (title.isEmpty() || content.isEmpty()) {
                Toast.makeText(this, R.string.fill_both, Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Room suspend funkce běží samy mimo hlavní vlákno,
            // takže stačí lifecycleScope a UI se nezasekne
            lifecycleScope.launch {
                val note = existingNote
                if (note == null) {
                    noteDao.insert(Note(title = title, content = content))
                } else {
                    // copy() vytvoří kopii se stejným ID, jen se změněným textem
                    noteDao.update(note.copy(title = title, content = content))
                }
                Toast.makeText(this@AddNoteActivity, R.string.note_saved, Toast.LENGTH_SHORT).show()
                finish()
            }
        }

        // DELETE s potvrzením
        binding.btnDeleteNote.setOnClickListener {
            val note = existingNote ?: return@setOnClickListener
            MaterialAlertDialogBuilder(this)
                .setMessage(R.string.delete_confirm)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete) { _, _ ->
                    lifecycleScope.launch {
                        noteDao.delete(note)
                        Toast.makeText(this@AddNoteActivity, R.string.note_deleted, Toast.LENGTH_SHORT).show()
                        finish()
                    }
                }
                .show()
        }
    }

    companion object {
        const val EXTRA_NOTE_ID = "note_id"
    }
}