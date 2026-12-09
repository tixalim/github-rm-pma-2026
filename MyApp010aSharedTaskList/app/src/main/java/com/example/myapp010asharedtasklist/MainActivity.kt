package com.example.myapp010asharedtasklist

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.myapp010asharedtasklist.databinding.ActivityMainBinding
import com.google.firebase.Firebase
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.firestore

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var db: FirebaseFirestore
    private lateinit var adapter: TaskAdapter

    private val collectionName = "tasks_2026"
    private val channelId = "tasks_channel"

    // Realtime posluchač si uložíme, abychom ho při zavření aktivity mohli odpojit
    private var tasksListener: ListenerRegistration? = null

    // Předchozí stav seznamu, podle něj poznáme, který úkol byl právě dokončen
    private var previousTasks: List<Task> = emptyList()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Odsazení od systémových lišt (16dp je původní padding z layoutu)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val bars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val pad = (16 * resources.displayMetrics.density).toInt()
            v.setPadding(bars.left + pad, bars.top + pad, bars.right + pad, bars.bottom + pad)
            insets
        }

        db = Firebase.firestore

        adapter = TaskAdapter(
            tasks = emptyList(),
            onChecked = { task -> toggleCompleted(task) },
            onDelete = { task -> deleteTask(task) }
        )
        binding.recyclerViewTasks.adapter = adapter
        binding.recyclerViewTasks.layoutManager = LinearLayoutManager(this)

        // Výchozí priorita ve Spinneru = Střední
        binding.spinnerPriority.setSelection(1)

        binding.buttonAdd.setOnClickListener {
            val title = binding.inputTask.text.toString().trim()
            if (title.isNotEmpty()) {
                // pozice ve Spinneru 0..2 -> priorita 1..3
                val priority = binding.spinnerPriority.selectedItemPosition + 1
                addTask(title, priority)
                binding.inputTask.text.clear()
            }
        }

        createNotificationChannel()
        requestNotificationPermission()
        listenForTasks()
    }

    // CREATE
    private fun addTask(title: String, priority: Int) {
        val task = Task(title = title, completed = false, priority = priority)
        db.collection(collectionName).add(task) // ID dokumentu vygeneruje Firestore
    }

    // UPDATE - přepne hotovo/nehotovo. Pracujeme přímo s ID dokumentu,
    // takže dva úkoly se stejným názvem se navzájem neovlivní.
    private fun toggleCompleted(task: Task) {
        db.collection(collectionName)
            .document(task.id)
            .update("completed", !task.completed)
    }

    // DELETE
    private fun deleteTask(task: Task) {
        db.collection(collectionName)
            .document(task.id)
            .delete()
    }

    // READ - realtime: při každé změně v kolekci (i z jiného zařízení) přijde nový seznam
    private fun listenForTasks() {
        tasksListener = db.collection(collectionName)
            .orderBy("priority", Query.Direction.DESCENDING) // nejdřív vysoká priorita
            .addSnapshotListener { snapshots, _ ->
                val taskList = snapshots?.toObjects(Task::class.java) ?: emptyList()
                detectChanges(previousTasks, taskList)
                previousTasks = taskList
                adapter.submitList(taskList)
            }
    }

    // Porovná starý a nový seznam. Když úkol dřív nebyl hotový a teď je, pošle notifikaci.
    private fun detectChanges(oldList: List<Task>, newList: List<Task>) {
        newList.forEach { newTask ->
            val oldTask = oldList.find { it.id == newTask.id }
            if (oldTask != null && !oldTask.completed && newTask.completed) {
                showNotification(
                    getString(R.string.task_done_title),
                    getString(R.string.task_done_text, newTask.title)
                )
            }
        }
    }

    // Notifikační kanál (existuje až od Androidu 8 / API 26)
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId,
                getString(R.string.channel_name),
                NotificationManager.IMPORTANCE_DEFAULT
            )
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    // Od Androidu 13 (API 33) se musí o notifikace požádat jako o oprávnění
    private fun requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= 33 &&
            ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(android.Manifest.permission.POST_NOTIFICATIONS),
                1001
            )
        }
    }

    // Oprávnění kontrolujeme ručně na začátku funkce, proto potlačíme varování
    @SuppressLint("MissingPermission")
    private fun showNotification(title: String, message: String) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ActivityCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS)
            != PackageManager.PERMISSION_GRANTED
        ) {
            return // bez povolení notifikaci nezobrazíme
        }

        val builder = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)

        NotificationManagerCompat.from(this)
            .notify(System.currentTimeMillis().toInt(), builder.build())
    }

    override fun onDestroy() {
        super.onDestroy()
        tasksListener?.remove() // odpojíme realtime posluchač
    }
}