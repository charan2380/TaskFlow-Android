package com.example.taskflow.adapter

import android.graphics.Paint
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.CheckBox
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.taskflow.R
import com.example.taskflow.model.Task

class TaskAdapter(
    private val onTaskChecked: (Task) -> Unit,
    private val onTaskDeleted: (Task) -> Unit,
    private val onTaskEdited: (Task) -> Unit,
    private val onTaskFocused: (Task) -> Unit = {}
) : RecyclerView.Adapter<TaskAdapter.TaskViewHolder>() {

    private val tasks = mutableListOf<Task>()

    class TaskViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val title: TextView = itemView.findViewById(R.id.tvTaskTitle)
        val description: TextView = itemView.findViewById(R.id.tvTaskDescription)
        val priority: TextView = itemView.findViewById(R.id.tvTaskPriority)
        val completed: CheckBox = itemView.findViewById(R.id.cbTaskCompleted)
        val delete: ImageButton = itemView.findViewById(R.id.btnDeleteTask)
        val edit: ImageButton = itemView.findViewById(R.id.btnEditTask)
        val focus: Button = itemView.findViewById(R.id.btnStartTaskFocus)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): TaskViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_task, parent, false)
        return TaskViewHolder(view)
    }

    override fun onBindViewHolder(holder: TaskViewHolder, position: Int) {
        val task = tasks[position]

        holder.title.text = task.title
        holder.description.text = task.description
        holder.priority.text = task.priority.name

        holder.completed.setOnCheckedChangeListener(null)
        holder.completed.isChecked = task.isCompleted
        updateTaskAppearance(holder, task.isCompleted)

        holder.completed.setOnCheckedChangeListener { _, isChecked ->
            task.isCompleted = isChecked
            updateTaskAppearance(holder, isChecked)
            onTaskChecked(task)
        }

        holder.delete.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                onTaskDeleted(tasks[currentPosition])
            }
        }

        holder.edit.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                onTaskEdited(tasks[currentPosition])
            }
        }

        holder.focus.isEnabled = !task.isCompleted
        holder.focus.text = if (task.isCompleted) "Completed" else "Start Focus"

        holder.focus.setOnClickListener {
            val currentPosition = holder.bindingAdapterPosition
            if (currentPosition != RecyclerView.NO_POSITION) {
                val selectedTask = tasks[currentPosition]
                if (!selectedTask.isCompleted) {
                    onTaskFocused(selectedTask)
                }
            }
        }
    }

    private fun updateTaskAppearance(holder: TaskViewHolder, isCompleted: Boolean) {
        if (isCompleted) {
            holder.title.paintFlags =
                holder.title.paintFlags or Paint.STRIKE_THRU_TEXT_FLAG
        } else {
            holder.title.paintFlags =
                holder.title.paintFlags and Paint.STRIKE_THRU_TEXT_FLAG.inv()
        }
    }

    override fun getItemCount(): Int = tasks.size

    fun updateTasks(newTasks: List<Task>) {
        tasks.clear()
        tasks.addAll(newTasks)
        notifyDataSetChanged()
    }
}
