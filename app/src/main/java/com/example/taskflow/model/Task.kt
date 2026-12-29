package com.example.taskflow.model

data class Task(
    val id: Long,
    val title: String,
    val description: String = "",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDateMillis: Long? = null,
    val isCompleted: Boolean = false
)

enum class TaskPriority {
    LOW,
    MEDIUM,
    HIGH
}
