package com.example.data.local

import com.example.data.model.RepeatInterval
import com.example.data.model.Subtask
import com.example.data.model.TaskPriority
import com.example.util.DateUtils

object SampleDataSeeder {

    fun defaultCategories(): List<CategoryEntity> = listOf(
        CategoryEntity(name = "Work", colorHex = 0xFF4A6B53, isDefault = true),
        CategoryEntity(name = "Personal", colorHex = 0xFFD98A2B, isDefault = true),
        CategoryEntity(name = "Study", colorHex = 0xFF5D7B8A, isDefault = true),
        CategoryEntity(name = "Health", colorHex = 0xFF6B8E67, isDefault = true),
        CategoryEntity(name = "Finance", colorHex = 0xFFA66B4F, isDefault = true)
    )

    fun initialTasks(nowMillis: Long = System.currentTimeMillis()): List<TaskEntity> {
        val today = DateUtils.startOfDayMillis(nowMillis) + 10 * 3_600_000L
        val yesterday = DateUtils.addDays(today, -1)
        val twoDaysAgo = DateUtils.addDays(today, -2)
        val threeDaysAgo = DateUtils.addDays(today, -3)
        val fourDaysAgo = DateUtils.addDays(today, -4)
        val fiveDaysAgo = DateUtils.addDays(today, -5)
        val nineDaysAgo = DateUtils.addDays(today, -9)
        val twelveDaysAgo = DateUtils.addDays(today, -12)
        val tomorrow = DateUtils.addDays(today, 1)
        val inThreeDays = DateUtils.addDays(today, 3)
        val inFiveDays = DateUtils.addDays(today, 5)
        val inTenDays = DateUtils.addDays(today, 10)

        return listOf(
            TaskEntity(
                title = "Finalize Q4 product roadmap deck",
                description = "Align engineering milestones with customer discovery insights before leadership sync.",
                category = "Work",
                priority = TaskPriority.HIGH,
                dueDate = today,
                repeat = RepeatInterval.NONE,
                isCompleted = false,
                completedAt = null,
                createdAt = twoDaysAgo,
                subtasks = listOf(
                    Subtask(title = "Audit sprint velocity metrics", isDone = true),
                    Subtask(title = "Draft Q4 theme slides", isDone = true),
                    Subtask(title = "Add timeline risks & mitigation", isDone = false),
                    Subtask(title = "Review with design lead", isDone = false)
                )
            ),
            TaskEntity(
                title = "Review quarterly budget & tax reserve",
                description = "Verify automated transfers and reconcile freelance invoice receipts.",
                category = "Finance",
                priority = TaskPriority.HIGH,
                dueDate = yesterday,
                repeat = RepeatInterval.MONTHLY,
                isCompleted = false,
                completedAt = null,
                createdAt = fourDaysAgo,
                subtasks = listOf(
                    Subtask(title = "Export bank CSV statement", isDone = true),
                    Subtask(title = "Categorize software subscriptions", isDone = false),
                    Subtask(title = "Transfer 20% to tax vault", isDone = false)
                )
            ),
            TaskEntity(
                title = "Evening 5km recovery run",
                description = "Keep cadence steady in zone 2 and stretch calves afterward.",
                category = "Health",
                priority = TaskPriority.MEDIUM,
                dueDate = today,
                repeat = RepeatInterval.DAILY,
                isCompleted = false,
                completedAt = null,
                createdAt = today - 3_600_000L,
                subtasks = listOf(
                    Subtask(title = "5-minute dynamic warmup", isDone = true),
                    Subtask(title = "5km outdoor loop", isDone = false)
                )
            ),
            TaskEntity(
                title = "Read Compose Canvas architecture chapter",
                description = "Take concise notes on custom draw scopes, hit-testing, and spring animations.",
                category = "Study",
                priority = TaskPriority.MEDIUM,
                dueDate = tomorrow,
                repeat = RepeatInterval.NONE,
                isCompleted = false,
                completedAt = null,
                createdAt = yesterday,
                subtasks = listOf(
                    Subtask(title = "Read sections 4.1–4.3", isDone = true),
                    Subtask(title = "Build sample chart prototype", isDone = false)
                )
            ),
            TaskEntity(
                title = "Order organic coffee beans & pantry staples",
                description = "Pick up light roast Ethiopian beans, oat milk, and almonds.",
                category = "Personal",
                priority = TaskPriority.LOW,
                dueDate = inThreeDays,
                repeat = RepeatInterval.WEEKLY,
                isCompleted = false,
                completedAt = null,
                createdAt = yesterday,
                subtasks = emptyList()
            ),
            TaskEntity(
                title = "Prepare architecture RFC for offline sync",
                description = "Outline conflict resolution trade-offs and local caching invariants.",
                category = "Work",
                priority = TaskPriority.HIGH,
                dueDate = inFiveDays,
                repeat = RepeatInterval.NONE,
                isCompleted = false,
                completedAt = null,
                createdAt = twoDaysAgo,
                subtasks = listOf(
                    Subtask(title = "Diagram repository boundaries", isDone = false),
                    Subtask(title = "Benchmark SQLite query latency", isDone = false)
                )
            ),
            TaskEntity(
                title = "Plan weekend coastal hike itinerary",
                description = "Check tide chart, trailhead parking, and pack thermos.",
                category = "Personal",
                priority = TaskPriority.LOW,
                dueDate = inTenDays,
                repeat = RepeatInterval.NONE,
                isCompleted = false,
                completedAt = null,
                createdAt = threeDaysAgo,
                subtasks = emptyList()
            ),
            // Completed tasks over the past 2 weeks for rich initial analytics & streak
            TaskEntity(
                title = "Ship onboarding copy polish",
                description = "Tighten headline hierarchy and empty-state guidance.",
                category = "Work",
                priority = TaskPriority.HIGH,
                dueDate = today,
                repeat = RepeatInterval.NONE,
                isCompleted = true,
                completedAt = nowMillis - 2 * 3_600_000L,
                createdAt = yesterday,
                subtasks = listOf(
                    Subtask(title = "Update hero subtitle", isDone = true),
                    Subtask(title = "Verify small-screen wrapping", isDone = true)
                )
            ),
            TaskEntity(
                title = "Morning mobility & hydration routine",
                description = "15 minutes of thoracic mobility and 600ml water.",
                category = "Health",
                priority = TaskPriority.MEDIUM,
                dueDate = yesterday,
                repeat = RepeatInterval.DAILY,
                isCompleted = true,
                completedAt = yesterday,
                createdAt = twoDaysAgo,
                subtasks = emptyList()
            ),
            TaskEntity(
                title = "Complete Kotlin Coroutines Flow lab",
                description = "Practice stateIn, combine, and cold flow error handling.",
                category = "Study",
                priority = TaskPriority.HIGH,
                dueDate = yesterday,
                repeat = RepeatInterval.NONE,
                isCompleted = true,
                completedAt = yesterday + 4 * 3_600_000L,
                createdAt = threeDaysAgo,
                subtasks = listOf(
                    Subtask(title = "Write Flow combine tests", isDone = true),
                    Subtask(title = "Review cancellation semantics", isDone = true)
                )
            ),
            TaskEntity(
                title = "Rebalance index ETF monthly deposit",
                description = "Maintain 70/30 allocation target.",
                category = "Finance",
                priority = TaskPriority.MEDIUM,
                dueDate = twoDaysAgo,
                repeat = RepeatInterval.MONTHLY,
                isCompleted = true,
                completedAt = twoDaysAgo,
                createdAt = fourDaysAgo,
                subtasks = emptyList()
            ),
            TaskEntity(
                title = "Weekly inbox zero & sprint triage",
                description = "Archive resolved threads and tag urgent blockers.",
                category = "Work",
                priority = TaskPriority.MEDIUM,
                dueDate = threeDaysAgo,
                repeat = RepeatInterval.WEEKLY,
                isCompleted = true,
                completedAt = threeDaysAgo,
                createdAt = fiveDaysAgo,
                subtasks = emptyList()
            ),
            TaskEntity(
                title = "Declutter home desk & cable tray",
                description = "Keep workspace calm and minimal.",
                category = "Personal",
                priority = TaskPriority.LOW,
                dueDate = fourDaysAgo,
                repeat = RepeatInterval.NONE,
                isCompleted = true,
                completedAt = fourDaysAgo,
                createdAt = fiveDaysAgo,
                subtasks = emptyList()
            ),
            TaskEntity(
                title = "Strength training upper-body session",
                description = "45 minutes progressive overload.",
                category = "Health",
                priority = TaskPriority.MEDIUM,
                dueDate = fiveDaysAgo,
                repeat = RepeatInterval.NONE,
                isCompleted = true,
                completedAt = fiveDaysAgo,
                createdAt = DateUtils.addDays(today, -6),
                subtasks = emptyList()
            ),
            TaskEntity(
                title = "Audit cloud storage & cancel unused trial",
                description = "Saved $18/month recurring charge.",
                category = "Finance",
                priority = TaskPriority.LOW,
                dueDate = nineDaysAgo,
                repeat = RepeatInterval.NONE,
                isCompleted = true,
                completedAt = nineDaysAgo,
                createdAt = DateUtils.addDays(today, -10),
                subtasks = emptyList()
            ),
            TaskEntity(
                title = "Summarize user interviews from cohort B",
                description = "Extract top 5 friction themes.",
                category = "Work",
                priority = TaskPriority.HIGH,
                dueDate = twelveDaysAgo,
                repeat = RepeatInterval.NONE,
                isCompleted = true,
                completedAt = twelveDaysAgo,
                createdAt = DateUtils.addDays(today, -14),
                subtasks = emptyList()
            )
        )
    }
}
