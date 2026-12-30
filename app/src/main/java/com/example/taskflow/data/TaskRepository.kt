package com.example.taskflow.data

import com.example.taskflow.model.Task
import com.example.taskflow.model.TaskPriority
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(
    private val taskDao: TaskDao
) {

    val allTasks: Flow<List<Task>> =
        taskDao.getAllTasks().map { entities ->
            entities.map { entity ->
                Task(
                    id = entity.id,
                    title = entity.title,
                    description = entity.description,
                    priority = TaskPriority.valueOf(entity.priority),
                    dueDateMillis = entity.dueDateMillis,
                    isCompleted = entity.isCompleted
                )
            }
        }

    suspend fun insertTask(task: Task) {
        val entity = TaskEntity(
            title = task.title,
            description = task.description,
            priority = task.priority.name,
            dueDateMillis = task.dueDateMillis,
            isCompleted = task.isCompleted
        )

        taskDao.insertTask(entity)
    }

    suspend fun updateTask(task: Task) {
        val entity = TaskEntity(
            id = task.id,
            title = task.title,
            description = task.description,
            priority = task.priority.name,
            dueDateMillis = task.dueDateMillis,
            isCompleted = task.isCompleted
        )

        taskDao.updateTask(entity)
    }

    suspend fun deleteTask(task: Task) {
        val entity = TaskEntity(
            id = task.id,
            title = task.title,
            description = task.description,
            priority = task.priority.name,
            dueDateMillis = task.dueDateMillis,
            isCompleted = task.isCompleted
        )

        taskDao.deleteTask(entity)
    }
}
