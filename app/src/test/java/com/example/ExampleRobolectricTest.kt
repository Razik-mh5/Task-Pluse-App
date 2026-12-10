package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.local.TaskPulseDatabase
import com.example.data.model.RepeatInterval
import com.example.data.model.Subtask
import com.example.data.model.Task
import com.example.data.model.TaskPriority
import com.example.data.preferences.UserPreferencesRepository
import com.example.data.repository.TaskRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    private lateinit var context: Context
    private lateinit var database: TaskPulseDatabase
    private lateinit var repository: TaskRepository

    @Before
    fun setup() {
        context = ApplicationProvider.getApplicationContext()
        database = Room.inMemoryDatabaseBuilder(context, TaskPulseDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(context)
        repository = TaskRepository(database.taskDao(), database.categoryDao(), prefs)
    }

    @After
    fun tearDown() {
        database.close()
    }

    @Test
    fun `read app name from context`() {
        val appName = context.getString(R.string.app_name)
        assertEquals("TaskPulse", appName)
    }

    @Test
    fun `repository seeds default data and supports task lifecycle`() = runBlocking {
        repository.ensureSeeded()
        val initialTasks = repository.allTasks.first()
        val initialCategories = repository.allCategories.first()
        assertTrue(initialTasks.isNotEmpty())
        assertEquals(5, initialCategories.size)

        val newTask = Task(
            title = "Write Robolectric tests",
            description = "Verify Room and analytics state",
            category = "Work",
            priority = TaskPriority.HIGH,
            dueDate = System.currentTimeMillis(),
            repeat = RepeatInterval.DAILY,
            subtasks = listOf(
                Subtask(title = "Setup in-memory Room", isDone = true),
                Subtask(title = "Test recurring task", isDone = false)
            )
        )
        val insertedId = repository.upsertTask(newTask)
        val afterInsert = repository.allTasks.first()
        val saved = afterInsert.first { it.id == insertedId }
        assertEquals("Write Robolectric tests", saved.title)
        assertEquals(2, saved.subtasks.size)

        // Completing a daily repeating task marks it completed and spawns next occurrence
        repository.toggleTaskCompletion(saved)
        val afterToggle = repository.allTasks.first()
        assertEquals(afterInsert.size + 1, afterToggle.size)
        assertTrue(afterToggle.first { it.id == insertedId }.isCompleted)

        // Delete & restore
        repository.deleteTask(insertedId)
        val afterDelete = repository.allTasks.first()
        assertTrue(afterDelete.none { it.id == insertedId })

        repository.restoreTask(saved)
        val afterRestore = repository.allTasks.first()
        assertTrue(afterRestore.any { it.id == insertedId })
    }
}
