package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.model.Category
import com.example.data.model.Task
import com.example.data.model.TaskPriority
import com.example.data.repository.TaskRepository
import com.example.util.DateUtils
import com.example.util.ScheduleBucket
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class TaskFilter(val label: String) {
    ALL("All"),
    PENDING("Pending"),
    COMPLETED("Completed"),
    HIGH_PRIORITY("High Priority")
}

enum class TaskSort(val label: String) {
    DUE_DATE("Due Date"),
    PRIORITY_DESC("Priority (High–Low)"),
    TITLE_ASC("Title (A–Z)")
}

enum class AnalyticsTimeframe(val label: String, val days: Int?) {
    SEVEN_DAYS("7 Days", 7),
    THIRTY_DAYS("30 Days", 30),
    ALL_TIME("All Time", null)
}

data class DayBarStat(
    val dayIndex: Int, // 0 = Mon .. 6 = Sun
    val shortLabel: String,
    val fullLabel: String,
    val completedCount: Int,
    val pendingCount: Int
)

data class CategorySlice(
    val categoryName: String,
    val colorHex: Long,
    val count: Int,
    val percentage: Float
)

data class PriorityBreakdownItem(
    val priority: TaskPriority,
    val totalCount: Int,
    val completedCount: Int,
    val ratio: Float
)

data class SmartInsight(
    val mostProductiveDay: String,
    val mostProductiveCount: Int,
    val trendHeadline: String,
    val trendDetail: String,
    val isPositiveTrend: Boolean
)

data class AnalyticsUiState(
    val timeframe: AnalyticsTimeframe = AnalyticsTimeframe.SEVEN_DAYS,
    val completedTasks: Int = 0,
    val totalTasksInWindow: Int = 0,
    val completionRatePercent: Float = 0f,
    val currentStreakDays: Int = 0,
    val pendingCount: Int = 0,
    val overdueCount: Int = 0,
    val weeklyBars: List<DayBarStat> = emptyList(),
    val selectedDayIndex: Int? = null,
    val categorySlices: List<CategorySlice> = emptyList(),
    val priorityBreakdown: List<PriorityBreakdownItem> = emptyList(),
    val smartInsight: SmartInsight = SmartInsight(
        mostProductiveDay = "—",
        mostProductiveCount = 0,
        trendHeadline = "Building momentum",
        trendDetail = "Complete tasks to unlock weekly comparisons.",
        isPositiveTrend = true
    )
)

data class TaskPulseUiState(
    val allTasks: List<Task> = emptyList(),
    val filteredTasks: List<Task> = emptyList(),
    val scheduleGroups: Map<ScheduleBucket, List<Task>> = emptyMap(),
    val categories: List<Category> = emptyList(),
    val searchQuery: String = "",
    val selectedFilter: TaskFilter = TaskFilter.ALL,
    val selectedSort: TaskSort = TaskSort.DUE_DATE,
    val isDarkMode: Boolean = false,
    val analytics: AnalyticsUiState = AnalyticsUiState(),
    val editingTask: Task? = null,
    val isTaskSheetOpen: Boolean = false,
    val recentlyDeletedTask: Task? = null,
    val isLoaded: Boolean = false
)

class TaskPulseViewModel(
    private val repository: TaskRepository
) : ViewModel() {

    private data class FilterControls(
        val searchQuery: String,
        val filter: TaskFilter,
        val sort: TaskSort,
        val timeframe: AnalyticsTimeframe,
        val selectedDayIndex: Int?
    )

    private data class SheetControls(
        val editingTask: Task?,
        val isSheetOpen: Boolean,
        val recentlyDeleted: Task?
    )

    private val searchQuery = MutableStateFlow("")
    private val selectedFilter = MutableStateFlow(TaskFilter.ALL)
    private val selectedSort = MutableStateFlow(TaskSort.DUE_DATE)
    private val selectedTimeframe = MutableStateFlow(AnalyticsTimeframe.SEVEN_DAYS)
    private val selectedDayIndex = MutableStateFlow<Int?>(null)
    private val editingTask = MutableStateFlow<Task?>(null)
    private val isTaskSheetOpen = MutableStateFlow(false)
    private val recentlyDeletedTask = MutableStateFlow<Task?>(null)

    private val filterControlsFlow = combine(
        searchQuery,
        selectedFilter,
        selectedSort,
        selectedTimeframe,
        selectedDayIndex
    ) { query, filter, sort, timeframe, dayIdx ->
        FilterControls(query, filter, sort, timeframe, dayIdx)
    }

    private val sheetControlsFlow = combine(
        editingTask,
        isTaskSheetOpen,
        recentlyDeletedTask
    ) { editing, open, deleted ->
        SheetControls(editing, open, deleted)
    }

    val uiState: StateFlow<TaskPulseUiState> = combine(
        repository.allTasks,
        repository.allCategories,
        repository.isDarkMode,
        filterControlsFlow,
        sheetControlsFlow
    ) { tasks, categories, darkMode, controls, sheet ->
        val filtered = filterAndSortTasks(
            tasks = tasks,
            query = controls.searchQuery,
            filter = controls.filter,
            sort = controls.sort
        )

        val scheduleGroups = buildScheduleGroups(tasks)
        val analytics = computeAnalytics(
            tasks = tasks,
            categories = categories,
            timeframe = controls.timeframe,
            selectedDayIndex = controls.selectedDayIndex
        )

        TaskPulseUiState(
            allTasks = tasks,
            filteredTasks = filtered,
            scheduleGroups = scheduleGroups,
            categories = categories,
            searchQuery = controls.searchQuery,
            selectedFilter = controls.filter,
            selectedSort = controls.sort,
            isDarkMode = darkMode,
            analytics = analytics,
            editingTask = sheet.editingTask,
            isTaskSheetOpen = sheet.isSheetOpen,
            recentlyDeletedTask = sheet.recentlyDeleted,
            isLoaded = true
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = TaskPulseUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureSeeded()
        }
    }

    fun onSearchQueryChange(query: String) {
        searchQuery.value = query
    }

    fun onFilterSelect(filter: TaskFilter) {
        selectedFilter.value = filter
    }

    fun onSortSelect(sort: TaskSort) {
        selectedSort.value = sort
    }

    fun onTimeframeSelect(timeframe: AnalyticsTimeframe) {
        selectedTimeframe.value = timeframe
        selectedDayIndex.value = null
    }

    fun onBarDayToggle(dayIndex: Int) {
        selectedDayIndex.value = if (selectedDayIndex.value == dayIndex) null else dayIndex
    }

    fun openNewTaskSheet() {
        editingTask.value = null
        isTaskSheetOpen.value = true
    }

    fun openEditTaskSheet(task: Task) {
        editingTask.value = task
        isTaskSheetOpen.value = true
    }

    fun dismissTaskSheet() {
        isTaskSheetOpen.value = false
        editingTask.value = null
    }

    fun saveTask(task: Task) {
        viewModelScope.launch {
            repository.upsertTask(task)
            isTaskSheetOpen.value = false
            editingTask.value = null
        }
    }

    fun toggleTaskCompletion(task: Task) {
        viewModelScope.launch {
            repository.toggleTaskCompletion(task)
        }
    }

    fun toggleSubtask(task: Task, subtaskId: String) {
        viewModelScope.launch {
            repository.toggleSubtask(task, subtaskId)
        }
    }

    fun deleteTask(task: Task) {
        viewModelScope.launch {
            recentlyDeletedTask.value = task
            repository.deleteTask(task.id)
        }
    }

    fun undoDeleteTask() {
        val toRestore = recentlyDeletedTask.value ?: return
        recentlyDeletedTask.value = null
        viewModelScope.launch {
            repository.restoreTask(toRestore)
        }
    }

    fun clearCompletedTasks() {
        viewModelScope.launch {
            repository.clearCompletedTasks()
        }
    }

    fun addCategory(name: String, colorHex: Long) {
        viewModelScope.launch {
            repository.addCategory(name, colorHex)
        }
    }

    fun deleteCategory(category: Category) {
        if (category.isDefault) return
        viewModelScope.launch {
            repository.deleteCategory(category.id)
        }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch {
            repository.setDarkMode(enabled)
        }
    }

    private fun filterAndSortTasks(
        tasks: List<Task>,
        query: String,
        filter: TaskFilter,
        sort: TaskSort
    ): List<Task> {
        val trimmedQuery = query.trim().lowercase()
        val filtered = tasks.filter { task ->
            val matchesQuery = trimmedQuery.isEmpty() ||
                task.title.lowercase().contains(trimmedQuery) ||
                task.description.lowercase().contains(trimmedQuery) ||
                task.category.lowercase().contains(trimmedQuery)
            val matchesFilter = when (filter) {
                TaskFilter.ALL -> true
                TaskFilter.PENDING -> !task.isCompleted
                TaskFilter.COMPLETED -> task.isCompleted
                TaskFilter.HIGH_PRIORITY -> task.priority == TaskPriority.HIGH && !task.isCompleted
            }
            matchesQuery && matchesFilter
        }

        val comparator = when (sort) {
            TaskSort.DUE_DATE -> compareBy<Task>(
                { it.isCompleted },
                { it.dueDate == null },
                { it.dueDate ?: Long.MAX_VALUE },
                { -it.priority.sortWeight }
            )
            TaskSort.PRIORITY_DESC -> compareBy<Task>(
                { it.isCompleted },
                { -it.priority.sortWeight },
                { it.dueDate ?: Long.MAX_VALUE }
            )
            TaskSort.TITLE_ASC -> compareBy<Task>(
                { it.isCompleted },
                { it.title.lowercase() }
            )
        }
        return filtered.sortedWith(comparator)
    }

    private fun buildScheduleGroups(tasks: List<Task>): Map<ScheduleBucket, List<Task>> {
        val now = System.currentTimeMillis()
        val scheduled = tasks
            .filter { !it.isCompleted && it.dueDate != null }
            .sortedWith(compareBy({ it.dueDate }, { -it.priority.sortWeight }))

        val grouped = linkedMapOf<ScheduleBucket, MutableList<Task>>()
        ScheduleBucket.entries.forEach { bucket ->
            grouped[bucket] = mutableListOf()
        }
        scheduled.forEach { task ->
            val bucket = DateUtils.classifyScheduleBucket(task.dueDate!!, now)
            grouped[bucket]?.add(task)
        }
        return grouped.filterValues { it.isNotEmpty() }
    }

    private fun computeAnalytics(
        tasks: List<Task>,
        categories: List<Category>,
        timeframe: AnalyticsTimeframe,
        selectedDayIndex: Int?
    ): AnalyticsUiState {
        val now = System.currentTimeMillis()
        val todayStart = DateUtils.startOfDayMillis(now)
        val todayEnd = DateUtils.endOfDayMillis(now)
        val windowStart = timeframe.days?.let { days ->
            DateUtils.startOfDayMillis(DateUtils.addDays(todayStart, -(days - 1)))
        }

        val tasksInWindow = if (windowStart == null) {
            tasks
        } else {
            tasks.filter { task ->
                val refTime = when {
                    task.isCompleted -> task.completedAt ?: task.createdAt
                    task.dueDate != null -> task.dueDate
                    else -> task.createdAt
                }
                refTime in windowStart..todayEnd || (!task.isCompleted && task.dueDate != null && task.dueDate < windowStart)
            }
        }

        val completedInWindow = tasksInWindow.count { it.isCompleted }
        val totalInWindow = tasksInWindow.size
        val rate = if (totalInWindow > 0) (completedInWindow * 100f) / totalInWindow else 0f

        val pendingCount = tasks.count { !it.isCompleted }
        val overdueCount = tasks.count { DateUtils.isOverdue(it.dueDate, it.isCompleted, now) }

        val streak = calculateStreak(tasks, todayStart)

        // Weekly Mon..Sun bar stats
        val completedByWeekday = IntArray(7)
        val pendingByWeekday = IntArray(7)
        tasksInWindow.forEach { task ->
            val refMillis = if (task.isCompleted) {
                task.completedAt ?: task.createdAt
            } else {
                task.dueDate ?: task.createdAt
            }
            val dayIdx = DateUtils.mondayBasedDayOfWeek(refMillis)
            if (task.isCompleted) {
                completedByWeekday[dayIdx]++
            } else {
                pendingByWeekday[dayIdx]++
            }
        }

        val weeklyBars = (0..6).map { idx ->
            DayBarStat(
                dayIndex = idx,
                shortLabel = DateUtils.dayLabelShort(idx),
                fullLabel = DateUtils.dayLabelFull(idx),
                completedCount = completedByWeekday[idx],
                pendingCount = pendingByWeekday[idx]
            )
        }

        // Category distribution
        val colorMap = categories.associate { it.name to it.colorHex }
        val categoryCounts = tasksInWindow.groupingBy { it.category }.eachCount()
        val totalCatCount = categoryCounts.values.sum().coerceAtLeast(1)
        val categorySlices = categoryCounts.entries
            .sortedByDescending { it.value }
            .mapIndexed { idx, (name, count) ->
                val fallbackColors = listOf(0xFF4A6B53, 0xFFD98A2B, 0xFF5D7B8A, 0xFF6B8E67, 0xFFA66B4F)
                CategorySlice(
                    categoryName = name,
                    colorHex = colorMap[name] ?: fallbackColors[idx % fallbackColors.size],
                    count = count,
                    percentage = (count * 100f) / totalCatCount
                )
            }

        // Priority breakdown
        val priorityBreakdown = TaskPriority.entries.map { priority ->
            val ofPriority = tasksInWindow.filter { it.priority == priority }
            val total = ofPriority.size
            val done = ofPriority.count { it.isCompleted }
            PriorityBreakdownItem(
                priority = priority,
                totalCount = total,
                completedCount = done,
                ratio = if (total > 0) done.toFloat() / total else 0f
            )
        }

        val smartInsight = computeSmartInsight(tasks, timeframe, weeklyBars, todayStart, todayEnd)

        return AnalyticsUiState(
            timeframe = timeframe,
            completedTasks = completedInWindow,
            totalTasksInWindow = totalInWindow,
            completionRatePercent = rate,
            currentStreakDays = streak,
            pendingCount = pendingCount,
            overdueCount = overdueCount,
            weeklyBars = weeklyBars,
            selectedDayIndex = selectedDayIndex,
            categorySlices = categorySlices,
            priorityBreakdown = priorityBreakdown,
            smartInsight = smartInsight
        )
    }

    private fun calculateStreak(tasks: List<Task>, todayStart: Long): Int {
        val completedDays = tasks
            .filter { it.isCompleted }
            .mapNotNull { it.completedAt ?: it.createdAt }
            .map { DateUtils.startOfDayMillis(it) }
            .toSet()

        if (completedDays.isEmpty()) return 0

        var cursor = if (completedDays.contains(todayStart)) {
            todayStart
        } else {
            val yesterday = DateUtils.startOfDayMillis(DateUtils.addDays(todayStart, -1))
            if (completedDays.contains(yesterday)) yesterday else return 0
        }

        var streak = 0
        while (completedDays.contains(cursor)) {
            streak++
            cursor = DateUtils.startOfDayMillis(DateUtils.addDays(cursor, -1))
        }
        return streak
    }

    private fun computeSmartInsight(
        tasks: List<Task>,
        timeframe: AnalyticsTimeframe,
        weeklyBars: List<DayBarStat>,
        todayStart: Long,
        todayEnd: Long
    ): SmartInsight {
        val bestDay = weeklyBars.maxByOrNull { it.completedCount }
        val mostProductiveDay = if (bestDay != null && bestDay.completedCount > 0) bestDay.fullLabel else "—"
        val mostProductiveCount = bestDay?.completedCount ?: 0

        val periodDays = timeframe.days ?: 7
        val currentStart = DateUtils.startOfDayMillis(DateUtils.addDays(todayStart, -(periodDays - 1)))
        val prevEnd = currentStart - 1L
        val prevStart = DateUtils.startOfDayMillis(DateUtils.addDays(currentStart, -periodDays))

        val currentDone = tasks.count {
            it.isCompleted && (it.completedAt ?: it.createdAt) in currentStart..todayEnd
        }
        val prevDone = tasks.count {
            it.isCompleted && (it.completedAt ?: it.createdAt) in prevStart..prevEnd
        }

        val (headline, detail, positive) = when {
            currentDone == 0 && prevDone == 0 -> Triple(
                "Ready for a fresh pulse",
                "Complete your first task to start tracking weekly momentum.",
                true
            )
            prevDone == 0 -> Triple(
                "+$currentDone completed this period",
                "Strong momentum with $currentDone tasks wrapped up in the last $periodDays days.",
                true
            )
            else -> {
                val deltaPct = (((currentDone - prevDone).toFloat() / prevDone) * 100).toInt()
                when {
                    deltaPct > 0 -> Triple(
                        "+$deltaPct% vs previous $periodDays days",
                        "You completed $currentDone tasks vs $prevDone in the prior period.",
                        true
                    )
                    deltaPct < 0 -> Triple(
                        "$deltaPct% vs previous $periodDays days",
                        "$currentDone completed so far vs $prevDone in the prior period.",
                        false
                    )
                    else -> Triple(
                        "Steady pace ($currentDone tasks)",
                        "Matching your previous $periodDays-day output consistently.",
                        true
                    )
                }
            }
        }

        return SmartInsight(
            mostProductiveDay = mostProductiveDay,
            mostProductiveCount = mostProductiveCount,
            trendHeadline = headline,
            trendDetail = detail,
            isPositiveTrend = positive
        )
    }
}

class TaskPulseViewModelFactory(
    private val repository: TaskRepository
) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(TaskPulseViewModel::class.java)) {
            return TaskPulseViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
    }
}
