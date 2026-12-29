package com.example.taskflow

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.taskflow.adapter.TaskAdapter
import com.example.taskflow.model.Task
import com.example.taskflow.model.TaskPriority

class MainActivity : AppCompatActivity() {

    private val tasks = mutableListOf<Task>()

    private lateinit var taskAdapter: TaskAdapter

    private lateinit var addTaskLauncher:
            ActivityResultLauncher<Intent>

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Handle system bar spacing
        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }

        // Register Activity Result Launcher
        addTaskLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data ?: return@registerForActivityResult

                val task = Task(
                    id = data.getLongExtra("task_id", 0L),
                    title = data.getStringExtra("task_title") ?: "",
                    description = data.getStringExtra(
                        "task_description"
                    ) ?: "",
                    priority = TaskPriority.valueOf(
                        data.getStringExtra("task_priority")
                            ?: "MEDIUM"
                    )
                )

                taskAdapter.addTask(task)
            }
        }

        // Initialize RecyclerView
        val recyclerView =
            findViewById<RecyclerView>(R.id.rvTasks)

        taskAdapter = TaskAdapter(tasks)

        recyclerView.layoutManager =
            LinearLayoutManager(this)

        recyclerView.adapter = taskAdapter

        // Add Task button
        val btnAddTask =
            findViewById<Button>(R.id.btnAddTask)

        btnAddTask.setOnClickListener {

            val intent = Intent(
                this,
                AddTaskActivity::class.java
            )

            addTaskLauncher.launch(intent)
        }
    }
}
