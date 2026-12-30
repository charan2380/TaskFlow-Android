package com.example.taskflow

import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.taskflow.model.TaskPriority
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class AddTaskActivity : AppCompatActivity() {

    private lateinit var etTaskTitle: EditText
    private lateinit var etDescription: EditText
    private lateinit var spPriority: Spinner
    private lateinit var btnSaveTask: Button
    private lateinit var btnSelectDueDate: Button

    private var taskId: Long = -1L
    private var taskIsCompleted: Boolean = false
    private var taskDueDateMillis: Long? = null

    private val isEditMode: Boolean
        get() = taskId != -1L

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_task)

        etTaskTitle = findViewById(R.id.etTaskTitle)
        etDescription = findViewById(R.id.etDescription)
        spPriority = findViewById(R.id.spPriority)
        btnSaveTask = findViewById(R.id.btnSaveTask)
        btnSelectDueDate = findViewById(R.id.btnSelectDueDate)

        // Setup priority dropdown
        val priorities = TaskPriority.values().map { it.name }

        val adapter = ArrayAdapter(
            this,
            android.R.layout.simple_spinner_item,
            priorities
        )

        adapter.setDropDownViewResource(
            android.R.layout.simple_spinner_dropdown_item
        )

        spPriority.adapter = adapter

        // Read existing task details in edit mode
        taskId = intent.getLongExtra("task_id", -1L)

        taskIsCompleted = intent.getBooleanExtra(
            "task_completed",
            false
        )

        taskDueDateMillis = if (intent.hasExtra("task_due_date")) {
            intent.getLongExtra("task_due_date", 0L)
        } else {
            null
        }

        if (isEditMode) {

            etTaskTitle.setText(
                intent.getStringExtra("task_title") ?: ""
            )

            etDescription.setText(
                intent.getStringExtra("task_description") ?: ""
            )

            val priority = intent.getStringExtra("task_priority")
                ?: "MEDIUM"

            val priorityPosition = priorities.indexOf(priority)

            if (priorityPosition >= 0) {
                spPriority.setSelection(priorityPosition)
            }

            btnSaveTask.text = "Update Task"
        }

        // Display existing due date when editing
        updateDueDateButton()

        // Open date picker
        btnSelectDueDate.setOnClickListener {
            showDatePicker()
        }

        btnSaveTask.setOnClickListener {
            saveTask()
        }
    }

    private fun showDatePicker() {

        val calendar = Calendar.getInstance()

        taskDueDateMillis?.let {
            calendar.timeInMillis = it
        }

        val datePickerDialog = DatePickerDialog(
            this,
            { _, year, month, dayOfMonth ->

                calendar.set(
                    year,
                    month,
                    dayOfMonth,
                    0,
                    0,
                    0
                )

                calendar.set(Calendar.MILLISECOND, 0)

                taskDueDateMillis = calendar.timeInMillis

                updateDueDateButton()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        )

        datePickerDialog.show()
    }

    private fun updateDueDateButton() {

        if (taskDueDateMillis == null) {
            btnSelectDueDate.text = "Select Due Date"
        } else {
            val dateFormat = SimpleDateFormat(
                "dd MMM yyyy",
                Locale.getDefault()
            )

            btnSelectDueDate.text = dateFormat.format(
                Date(taskDueDateMillis!!)
            )
        }
    }

    private fun saveTask() {

        val title = etTaskTitle.text.toString().trim()
        val description = etDescription.text.toString().trim()

        val priority = TaskPriority.valueOf(
            spPriority.selectedItem.toString()
        )

        if (title.isEmpty()) {
            etTaskTitle.error = "Task title is required"
            etTaskTitle.requestFocus()
            return
        }

        val resultIntent = Intent().apply {

            putExtra("task_id", taskId)
            putExtra("task_title", title)
            putExtra("task_description", description)
            putExtra("task_priority", priority.name)
            putExtra("task_completed", taskIsCompleted)

            taskDueDateMillis?.let {
                putExtra("task_due_date", it)
            }
        }

        setResult(Activity.RESULT_OK, resultIntent)

        val message = if (isEditMode) {
            "Task updated successfully!"
        } else {
            "Task created successfully!"
        }

        Toast.makeText(
            this,
            message,
            Toast.LENGTH_SHORT
        ).show()

        finish()
    }
}
