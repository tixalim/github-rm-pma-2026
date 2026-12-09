package com.example.myapp010asharedtasklist

import android.graphics.Color
import android.graphics.Paint
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.myapp010asharedtasklist.databinding.ItemTaskBinding

// Adapter zobrazuje seznam úkolů. Co se stane po kliknutí, řeší MainActivity přes callbacky.
class TaskAdapter(
    private var tasks: List<Task>,
    private val onChecked: (Task) -> Unit,
    private val onDelete: (Task) -> Unit
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    inner class TaskViewHolder(val binding: ItemTaskBinding) :
        RecyclerView.ViewHolder(binding.root)

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val binding = ItemTaskBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return TaskViewHolder(binding)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]
        val b = holder.binding

        b.textTitle.text = task.title

        // Hotový úkol bude přeškrtnutý
        b.textTitle.paintFlags = if (task.completed) {
            b.textTitle.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            b.textTitle.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }

        // Priorita: text z string-array a barva podle úrovně
        val levels = b.root.context.resources.getStringArray(R.array.priority_levels)
        val index = (task.priority - 1).coerceIn(0, levels.lastIndex)
        b.textPriority.text = levels[index]
        b.textPriority.setTextColor(
            when (task.priority) {
                3 -> Color.rgb(198, 40, 40)   // vysoká = červená
                2 -> Color.rgb(239, 108, 0)   // střední = oranžová
                else -> Color.rgb(46, 125, 50) // nízká = zelená
            }
        )

        // Listener nejdřív odpojíme, aby se nespustil při nastavování isChecked
        b.checkCompleted.setOnCheckedChangeListener(null)
        b.checkCompleted.isChecked = task.completed
        b.checkCompleted.setOnCheckedChangeListener { _, _ -> onChecked(task) }

        b.imageDelete.setOnClickListener { onDelete(task) }
    }

    override fun getItemCount() = tasks.size

    fun submitList(newList: List<Task>) {
        tasks = newList
        notifyDataSetChanged()
    }
}