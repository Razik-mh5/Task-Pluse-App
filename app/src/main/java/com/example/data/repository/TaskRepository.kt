package com.example.data.repository

import com.example.data.local.CategoryDao
import com.example.data.local.CategoryEntity
import com.example.data.local.SampleDataSeeder
import com.example.data.local.TaskDao
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.data.model.Category
import com.example.data.model.RepeatInterval
import com.example.data.model.Task
import com.example.data.preferences.UserPreferencesRepository
import com.example.util.DateUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class TaskRepository(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao,
    private val preferencesRepository: UserPreferencesRepository
) {
    val allTasks: Flow<List<Task>> = taskDao.observeAllTasks().map { list ->
        list.map { it.toDomain() }
    }

    val allCategories: Flow<List<Category>> = categoryDao.observeAllCategories().map { list ->
        list.map { it.toDomain() }
    }

    val isDarkMode: Flow<Boolean> = preferencesRepository.isDarkMode

    suspend fun ensureSeeded() {
        if (!preferencesRepository.isInitialSeeded()) {
            if (categoryDao.getCategoryCount() == 0) {
                categoryDao.insertCategories(SampleDataSeeder.defaultCategories())
            }
            if (taskDao.getTaskCount() == 0) {
                taskDao.insertTasks(SampleDataSeeder.initialTasks())
            }
            preferencesRepository.markInitialSeeded()
        }
    }

    suspend fun upsertTask(task: Task): Long {
        return if (task.id == 0L) {
            taskDao.insertTask(task.toEntity())
        } else {
            taskDao.updateTask(task.toEntity())
            task.id
        }
    }

    suspend fun toggleTaskCompletion(task: Task) {
        val now = System.currentTimeMillis()
        val nextCompleted = !task.isCompleted
        val updated = task.copy(
            isCompleted = nextCompleted,
            completedAt = if (nextCompleted) now else null
        )
        taskDao.updateTask(updated.toEntity())

        // If completing a repeating task, schedule its next occurrence
        if (nextCompleted && task.repeat != RepeatInterval.NONE) {
            val baseDue = task.dueDate ?: DateUtils.startOfDayMillis(now)
            val nextDue = DateUtils.nextDueDate(baseDue, task.repeat)
            val nextOccurrence = task.copy(
                id = 0L,
                dueDate = nextDue,
                isCompleted = false,
                completedAt = null,
                createdAt = now,
                subtasks = task.subtasks.map { it.copy(isDone = false) }
            )
            taskDao.insertTask(nextOccurrence.toEntity())
        }
    }

    suspend fun toggleSubtask(task: Task, subtaskId: String) {
        val updatedSubtasks = task.subtasks.map { sub ->
            if (sub.id == subtaskId) sub.copy(isDone = !sub.isDone) else sub
        }
        taskDao.updateTask(task.copy(subtasks = updatedSubtasks).toEntity())
    }

    suspend fun deleteTask(taskId: Long) {
        taskDao.deleteTaskById(taskId)
    }

    suspend fun restoreTask(task: Task) {
        taskDao.insertTask(task.toEntity())
    }

    suspend fun clearCompletedTasks() {
        taskDao.deleteCompletedTasks()
    }

    suspend fun addCategory(name: String, colorHex: Long) {
        val trimmed = name.trim()
        if (trimmed.isNotEmpty()) {
            categoryDao.insertCategory(
                CategoryEntity(
                    name = trimmed,
                    colorHex = colorHex,
                    isDefault = false
                )
            )
        }
    }

    suspend fun deleteCategory(categoryId: Long) {
        categoryDao.deleteCategoryById(categoryId)
    }

    suspend fun setDarkMode(enabled: Boolean) {
        preferencesRepository.setDarkMode(enabled)
    }
}
