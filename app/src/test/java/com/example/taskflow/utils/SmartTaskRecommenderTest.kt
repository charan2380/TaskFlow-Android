package com.example.taskflow.utils

import com.example.taskflow.model.Task
import com.example.taskflow.model.TaskPriority
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertNotNull
import org.junit.Test
import java.time.LocalDate
import java.time.ZoneId

class SmartTaskRecommenderTest {

    private fun createTask(
        id: Long,
        title: String,
        priority: TaskPriority = TaskPriority.MEDIUM,
        dueDate: LocalDate? = null,
        isCompleted: Boolean = false
    ): Task {

        val dueDateMillis = dueDate?.atStartOfDay(
            ZoneId.systemDefault()
        )?.toInstant()?.toEpochMilli()

        return Task(
            id = id,
            title = title,
            priority = priority,
            dueDateMillis = dueDateMillis,
            isCompleted = isCompleted
        )
    }

    @Test
    fun recommend_returnsNull_whenAllTasksAreCompleted() {
        val tasks = listOf(
            createTask(1, "Task 1", isCompleted = true),
            createTask(2, "Task 2", isCompleted = true)
        )

        val result = SmartTaskRecommender.recommend(tasks)

        assertNull(result)
    }

    @Test
    fun recommend_selectsOverdueTask_overFutureTask() {
        val today = LocalDate.now()

        val tasks = listOf(
            createTask(
                1,
                "Future Task",
                dueDate = today.plusDays(5)
            ),
            createTask(
                2,
                "Overdue Task",
                dueDate = today.minusDays(1)
            )
        )

        val result = SmartTaskRecommender.recommend(tasks)

        assertNotNull(result)
        assertEquals("Overdue Task", result?.task?.title)
        assertEquals(
            "This task is overdue. Complete it as soon as possible.",
            result?.reason
        )
    }

    @Test
    fun recommend_identifiesTaskDueToday() {
        val task = createTask(
            1,
            "Today's Task",
            dueDate = LocalDate.now()
        )

        val result = SmartTaskRecommender.recommend(listOf(task))

        assertEquals("Today's Task", result?.task?.title)
        assertEquals(
            "This task is due today. Prioritize it.",
            result?.reason
        )
    }

    @Test
    fun recommend_identifiesTaskDueTomorrow() {
        val task = createTask(
            1,
            "Tomorrow's Task",
            dueDate = LocalDate.now().plusDays(1)
        )

        val result = SmartTaskRecommender.recommend(listOf(task))

        assertEquals("Tomorrow's Task", result?.task?.title)
        assertEquals(
            "This task is due tomorrow.",
            result?.reason
        )
    }

    @Test
    fun recommend_selectsHighPriorityTask_whenNoDueDatesExist() {
        val tasks = listOf(
            createTask(
                1,
                "Low Priority Task",
                priority = TaskPriority.LOW
            ),
            createTask(
                2,
                "High Priority Task",
                priority = TaskPriority.HIGH
            )
        )

        val result = SmartTaskRecommender.recommend(tasks)

        assertEquals("High Priority Task", result?.task?.title)
        assertEquals(
            "High-priority task. Give this your attention first.",
            result?.reason
        )
    }

    @Test
    fun recommend_selectsMoreUrgentTask() {
        val today = LocalDate.now()

        val tasks = listOf(
            createTask(
                1,
                "Future Task",
                priority = TaskPriority.HIGH,
                dueDate = today.plusDays(5)
            ),
            createTask(
                2,
                "Overdue Task",
                priority = TaskPriority.MEDIUM,
                dueDate = today.minusDays(1)
            )
        )

        val result = SmartTaskRecommender.recommend(tasks)

        assertEquals("Overdue Task", result?.task?.title)
    }

    @Test
    fun recommend_ignoresCompletedHighPriorityTask() {
        val tasks = listOf(
            createTask(
                1,
                "Completed High Priority Task",
                priority = TaskPriority.HIGH,
                isCompleted = true
            ),
            createTask(
                2,
                "Pending Low Priority Task",
                priority = TaskPriority.LOW
            )
        )

        val result = SmartTaskRecommender.recommend(tasks)

        assertNotNull(result)
        assertEquals("Pending Low Priority Task", result?.task?.title)
    }
}