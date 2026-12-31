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
import android.widget.Spinner
import android.widget.EditText
class MainActivity : AppCompatActivity() {

    private lateinit var taskAdapter: TaskAdapter

    private lateinit var taskViewModel: TaskViewModel

    private lateinit var addTaskLauncher: ActivityResultLauncher<Intent>

    private var allTasksList = emptyList<Task>()
    private var currentFilter = "ALL"
    private var currentSort = "Newest First"

    private var searchQuery = ""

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
            },

            onTaskFocused = { task ->
                val intent = Intent(this, FocusActivity::class.java).apply {
                    putExtra("task_title", task.title)
                }
                startActivity(intent)
            }


        )
        val spTaskSort = findViewById<Spinner>(R.id.spTaskSort)

        spTaskSort.onItemSelectedListener =
            object : android.widget.AdapterView.OnItemSelectedListener {

                override fun onItemSelected(
                    parent: android.widget.AdapterView<*>?,
                    view: android.view.View?,
                    position: Int,
                    id: Long
                ) {
                    currentSort = parent?.getItemAtPosition(position).toString()
                    applyTaskFilter()
                }

                override fun onNothingSelected(
                    parent: android.widget.AdapterView<*>?
                ) {
                }
            }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = taskAdapter

        val btnFilterAll = findViewById<Button>(R.id.btnFilterAll)
        val btnFilterPending = findViewById<Button>(R.id.btnFilterPending)
        val btnFilterCompleted = findViewById<Button>(R.id.btnFilterCompleted)

        btnFilterAll.setOnClickListener {
            currentFilter = "ALL"
            applyTaskFilter()
        }

        btnFilterPending.setOnClickListener {
            currentFilter = "PENDING"
            applyTaskFilter()
        }

        btnFilterCompleted.setOnClickListener {
            currentFilter = "COMPLETED"
            applyTaskFilter()
        }

        val etSearchTasks = findViewById<EditText>(R.id.etSearchTasks)

        etSearchTasks.addTextChangedListener(
            object : android.text.TextWatcher {

                override fun beforeTextChanged(
                    s: CharSequence?,
                    start: Int,
                    count: Int,
                    after: Int
                ) {
                }

                override fun onTextChanged(
                    s: CharSequence?,
                    start: Int,
                    before: Int,
                    count: Int
                ) {
                    searchQuery = s.toString().trim()
                    applyTaskFilter()
                }

                override fun afterTextChanged(s: android.text.Editable?) {
                }
            }
        )
        // Observe tasks from Room database
        lifecycleScope.launch {
            repeatOnLifecycle(Lifecycle.State.STARTED) {
                taskViewModel.allTasks.collect { tasks ->

                    // Update RecyclerView
                    allTasksList = tasks
                    applyTaskFilter()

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
                            val dueDate = java.time.Instant.ofEpochMilli(it)
                                .atZone(java.time.ZoneId.systemDefault())
                                .toLocalDate()

                            val today = java.time.LocalDate.now()

                            val dateLabel = when {
                                dueDate.isBefore(today) -> "Overdue"
                                dueDate.isEqual(today) -> "Due Today"
                                dueDate.isEqual(today.plusDays(1)) -> "Due Tomorrow"
                                else -> "Due ${dueDate.format(
                                    java.time.format.DateTimeFormatter.ofPattern(
                                        "dd MMM yyyy",
                                        java.util.Locale.getDefault()
                                    )
                                )}"
                            }

                            dateLabel
                        } ?: "No Deadline"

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
        val tvBottomFocus = findViewById<TextView>(R.id.tvBottomFocus)

        tvBottomFocus.setOnClickListener {
            val intent = Intent(this, FocusActivity::class.java)
            startActivity(intent)
        }
    }
    private fun applyTaskFilter() {

        // Apply selected filter
        val filteredTasks = when (currentFilter) {

            "PENDING" -> allTasksList.filter {
                !it.isCompleted
            }

            "COMPLETED" -> allTasksList.filter {
                it.isCompleted
            }

            else -> allTasksList
        }

        // Apply search
        val searchedTasks = filteredTasks.filter { task ->
            task.title.contains(searchQuery, ignoreCase = true)
        }

        // Apply sorting
        val sortedTasks = when (currentSort) {

            "Priority" -> searchedTasks.sortedBy {
                when (it.priority) {
                    TaskPriority.HIGH -> 1
                    TaskPriority.MEDIUM -> 2
                    TaskPriority.LOW -> 3
                }
            }

            "Due Date" -> searchedTasks.sortedWith(
                compareBy<Task> { it.dueDateMillis == null }
                    .thenBy { it.dueDateMillis }
            )

            else -> searchedTasks.sortedByDescending {
                it.id
            }
        }

        taskAdapter.updateTasks(sortedTasks)
    }

}
