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
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import androidx.lifecycle.repeatOnLifecycle
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.taskflow.adapter.TaskAdapter
import com.example.taskflow.data.TaskDatabase
import com.example.taskflow.data.TaskRepository
import com.example.taskflow.model.Task
import com.example.taskflow.model.TaskPriority
import com.example.taskflow.viewmodel.TaskViewModel
import com.example.taskflow.viewmodel.TaskViewModelFactory
import kotlinx.coroutines.launch
import com.example.taskflow.utils.SmartTaskRecommender
import android.widget.TextView
class MainActivity : AppCompatActivity() {

    private lateinit var taskAdapter: TaskAdapter

    private lateinit var taskViewModel: TaskViewModel

    private lateinit var addTaskLauncher: ActivityResultLauncher<Intent>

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

        // Initialize Room database
        val database = TaskDatabase.getDatabase(applicationContext)

        // Initialize Repository
        val repository = TaskRepository(database.taskDao())

        // Initialize ViewModel
        val factory = TaskViewModelFactory(repository)

        taskViewModel = ViewModelProvider(
            this,
            factory
        )[TaskViewModel::class.java]

        // Initialize RecyclerView
        val recyclerView = findViewById<RecyclerView>(R.id.rvTasks)

        taskAdapter = TaskAdapter(
            onTaskChecked = { task ->
                taskViewModel.updateTask(task)
            },
            onTaskDeleted = { task ->
                taskViewModel.deleteTask(task)
            },
            onTaskEdited = { task ->
                val intent = Intent(this, AddTaskActivity::class.java).apply {
                    putExtra("task_id", task.id)
                    putExtra("task_title", task.title)
                    putExtra("task_description", task.description)
                    putExtra("task_priority", task.priority.name)
                    putExtra("task_completed", task.isCompleted)

                    task.dueDateMillis?.let {
                        putExtra("task_due_date", it)
                    }
                }

                addTaskLauncher.launch(intent)
            }
        )

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = taskAdapter

        // Observe tasks from Room database
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                taskViewModel.allTasks.collect { tasks ->

                    // Update RecyclerView
                    taskAdapter.updateTasks(tasks)

                    // Get Smart Task Recommendation
                    val recommendation = SmartTaskRecommender.recommend(tasks)

                    val tvSmartTaskTitle =
                        findViewById<TextView>(R.id.tvSmartTaskTitle)

                    val tvSmartTaskDetails =
                        findViewById<TextView>(R.id.tvSmartTaskDetails)

                    val tvSmartTaskReason =
                        findViewById<TextView>(R.id.tvSmartTaskReason)

                    if (recommendation != null) {

                        val task = recommendation.task

                        tvSmartTaskTitle.text = task.title

                        val priorityText = task.priority.name.lowercase()
                            .replaceFirstChar { it.uppercase() }

                        val deadlineText = task.dueDateMillis?.let {
                            val date = java.text.SimpleDateFormat(
                                "dd MMM yyyy",
                                java.util.Locale.getDefault()
                            ).format(java.util.Date(it))

                            "Due $date"
                        } ?: "No deadline"

                        tvSmartTaskDetails.text =
                            "$priorityText Priority • $deadlineText"

                        tvSmartTaskReason.text = recommendation.reason

                    } else {

                        tvSmartTaskTitle.text = "All tasks completed!"
                        tvSmartTaskDetails.text = "Nothing pending"
                        tvSmartTaskReason.text =
                            "Great work! You've completed all your tasks."
                    }
                }
            }
        }

        // Register Activity Result Launcher
        addTaskLauncher = registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { result ->

            if (result.resultCode == RESULT_OK) {

                val data = result.data
                    ?: return@registerForActivityResult

                val task = Task(
                    id = data.getLongExtra("task_id", -1L),
                    title = data.getStringExtra("task_title") ?: "",
                    description = data.getStringExtra("task_description") ?: "",
                    priority = TaskPriority.valueOf(
                        data.getStringExtra("task_priority") ?: "MEDIUM"
                    ),
                    dueDateMillis = if (data.hasExtra("task_due_date")) {
                        data.getLongExtra("task_due_date", 0L)
                    } else {
                        null
                    },
                    isCompleted = data.getBooleanExtra("task_completed", false)
                )

                if (task.id == -1L) {
                    taskViewModel.insertTask(task)
                } else {
                    taskViewModel.updateTask(task)
                }
            }
        }

        // Add Task button
        val btnAddTask = findViewById<Button>(R.id.btnAddTask)

        btnAddTask.setOnClickListener {

            val intent = Intent(
                this,
                AddTaskActivity::class.java
            )

            addTaskLauncher.launch(intent)
        }
    }
}
