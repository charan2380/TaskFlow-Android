package com.example.taskflow.utils

import com.example.taskflow.model.Task
import com.example.taskflow.model.TaskPriority
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.temporal.ChronoUnit

data class TaskRecommendation(
    val task: Task,
    val reason: String
)

object SmartTaskRecommender {

    fun recommend(tasks: List<Task>): TaskRecommendation? {

        val pendingTasks = tasks.filter { !it.isCompleted }

        if (pendingTasks.isEmpty()) {
            return null
        }

        val today = LocalDate.now()

        val recommendedTask = pendingTasks.maxByOrNull { task ->

            var score = when (task.priority) {
                TaskPriority.HIGH -> 30
                TaskPriority.MEDIUM -> 20
                TaskPriority.LOW -> 10
            }

            task.dueDateMillis?.let { dueDateMillis ->

                val dueDate = Instant.ofEpochMilli(dueDateMillis)
                    .atZone(ZoneId.systemDefault())
                    .toLocalDate()

                val daysUntilDue = ChronoUnit.DAYS.between(
                    today,
                    dueDate
                )

                score += when {
                    daysUntilDue < 0 -> 50
                    daysUntilDue == 0L -> 45
                    daysUntilDue == 1L -> 40
                    daysUntilDue <= 3 -> 30
                    daysUntilDue <= 7 -> 20
                    else -> 5
                }
            }

            score
        } ?: return null

        val daysUntilDue = recommendedTask.dueDateMillis?.let {
            val dueDate = Instant.ofEpochMilli(it)
                .atZone(ZoneId.systemDefault())
                .toLocalDate()

            ChronoUnit.DAYS.between(today, dueDate)
        }

        val reason = when {
            daysUntilDue != null && daysUntilDue < 0 ->
                "This task is overdue. Complete it as soon as possible."

            daysUntilDue == 0L ->
                "This task is due today. Prioritize it."

            daysUntilDue == 1L ->
                "This task is due tomorrow."

            daysUntilDue != null && daysUntilDue <= 7 ->
                "This task is due in $daysUntilDue days."

            recommendedTask.priority == TaskPriority.HIGH ->
                "High-priority task. Give this your attention first."

            else ->
                "Recommended based on task priority."
        }

        return TaskRecommendation(
            task = recommendedTask,
            reason = reason
        )
    }
}