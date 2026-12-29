package com.example.taskflow

import android.app.Activity
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.taskflow.model.Task
import com.example.taskflow.model.TaskPriority

class AddTaskActivity : AppCompatActivity() {

    private lateinit var etTaskTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var spPriority: Spinner
    private lateinit var btnSaveTask: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        // Initialize UI components
        etTaskTitle = findViewById(R.id.etTaskTitle)
        etDescription = findViewById(R.id.etDescription)
        spPriority = findViewById(R.id.spPriority)
        btnSaveTask = findViewById(R.id.btnSaveTask)

        // Setup priority dropdown
        val priorities = TaskPriority.values().map {
            it.name
        }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            priorities
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spPriority.adapter = adapter

        // Save button click
        btnSaveTask.setOnClickListener {
            saveTask()
        }
    }

    private fun saveTask() {

        val title = etTaskTitle.text.toString().trim()

        val description = etDescription.text.toString().trim()

        val priority = TaskPriority.valueOf(
            spPriority.selectedItem.toString()
        )

        // Validate title
        if (title.isEmpty()) {
            etTaskTitle.error = "Task title is required"
            etTaskTitle.requestFocus()
            return
        }

        // Create Task object
        val task = Task(
            id = System.currentTimeMillis(),
            title = title,
            description = description,
            priority = priority
        )

        // Return task information to MainActivity
        val resultIntent = android.content.Intent().apply {
            putExtra("task_id", task.id)
            putExtra("task_title", task.title)
            putExtra("task_description", task.description)
            putExtra("task_priority", task.priority.name)
        }

        setResult(Activity.RESULT_OK, resultIntent)

        Toast.makeText(
            this,
            "Task created successfully!",
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
