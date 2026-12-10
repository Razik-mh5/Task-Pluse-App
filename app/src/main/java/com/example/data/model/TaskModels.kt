package com.example.data.model

import java.util.UUID

enum class TaskPriority(val label: String, val sortWeight: Int) {
    HIGH("High", 3),
    MEDIUM("Medium", 2),
    LOW("Low", 1)
}

enum class RepeatInterval(val label: String) {
    NONE("None"),
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly")
}

data class Subtask(
    val id: String = UUID.randomUUID().toString(),
    val title: String,
    val isDone: Boolean = false
)

data class Task(
    val id: Long = 0L,
    val title: String,
    val description: String = "",
    val category: String = "Work",
    val priority: TaskPriority = TaskPriority.MEDIUM,
    val dueDate: Long? = null,
    val repeat: RepeatInterval = RepeatInterval.NONE,
    val isCompleted: Boolean = false,
    val completedAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis(),
    val subtasks: List<Subtask> = emptyList()
)

data class Category(
    val id: Long = 0L,
    val name: String,
    val colorHex: Long,
    val isDefault: Boolean = false
)
