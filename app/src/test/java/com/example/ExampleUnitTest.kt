package com.example

import com.example.data.local.SampleDataSeeder
import com.example.data.model.RepeatInterval
import com.example.data.model.Subtask
import com.example.data.model.Task
import com.example.data.model.TaskPriority
import com.example.util.DateUtils
import com.example.util.ScheduleBucket
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ExampleUnitTest {

    @Test
    fun `schedule bucket classification groups overdue, today, tomorrow, this week, and later`() {
        val now = 1_765_000_000_000L
        val today = DateUtils.startOfDayMillis(now) + 10 * 3_600_000L

        assertEquals(ScheduleBucket.OVERDUE, DateUtils.classifyScheduleBucket(DateUtils.addDays(today, -2), now))
        assertEquals(ScheduleBucket.TODAY, DateUtils.classifyScheduleBucket(today, now))
        assertEquals(ScheduleBucket.TOMORROW, DateUtils.classifyScheduleBucket(DateUtils.addDays(today, 1), now))
        assertEquals(ScheduleBucket.THIS_WEEK, DateUtils.classifyScheduleBucket(DateUtils.addDays(today, 4), now))
        assertEquals(ScheduleBucket.LATER, DateUtils.classifyScheduleBucket(DateUtils.addDays(today, 12), now))
    }

    @Test
    fun `repeat interval advances due dates accurately`() {
        val base = DateUtils.startOfDayMillis() + 9 * 3_600_000L
        val nextDay = DateUtils.nextDueDate(base, RepeatInterval.DAILY)
        val nextWeek = DateUtils.nextDueDate(base, RepeatInterval.WEEKLY)
        val nextMonth = DateUtils.nextDueDate(base, RepeatInterval.MONTHLY)

        assertTrue(nextDay > base)
        assertTrue(nextWeek > nextDay)
        assertTrue(nextMonth > nextWeek)
        assertEquals(base, DateUtils.nextDueDate(base, RepeatInterval.NONE))
    }

    @Test
    fun `sample seeder provides default categories and both pending and completed tasks`() {
        val categories = SampleDataSeeder.defaultCategories()
        assertEquals(5, categories.size)
        assertEquals(listOf("Work", "Personal", "Study", "Health", "Finance"), categories.map { it.name })

        val tasks = SampleDataSeeder.initialTasks()
        assertTrue(tasks.any { !it.isCompleted })
        assertTrue(tasks.any { it.isCompleted })
        assertTrue(tasks.any { it.subtasks.isNotEmpty() })
        assertTrue(tasks.any { it.priority == TaskPriority.HIGH })
        assertFalse(tasks.any { it.title.isBlank() })
    }

    @Test
    fun `subtask progress counts completed subtasks accurately`() {
        val task = Task(
            id = 1L,
            title = "Prepare presentation",
            subtasks = listOf(
                Subtask(title = "Outline", isDone = true),
                Subtask(title = "Slides", isDone = true),
                Subtask(title = "Rehearse", isDone = false),
                Subtask(title = "Export PDF", isDone = false)
            )
        )
        assertEquals(2, task.subtasks.count { it.isDone })
        assertEquals(4, task.subtasks.size)
    }
}
