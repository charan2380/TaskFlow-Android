package com.example.taskflow.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tasks")
data class TaskEntity(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val title: String,

    val description: String,

    val priority: String,
    val dueDateMillis: Long? = null,

    val isCompleted: Boolean = false
)
