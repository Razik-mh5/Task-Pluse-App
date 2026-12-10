package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import androidx.room.TypeConverter
import com.example.data.model.Category
import com.example.data.model.RepeatInterval
import com.example.data.model.Subtask
import com.example.data.model.Task
import com.example.data.model.TaskPriority
import org.json.JSONArray
import org.json.JSONObject

@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val description: String,
    val category: String,
    val priority: TaskPriority,
    val dueDate: Long?,
    val repeat: RepeatInterval,
    val isCompleted: Boolean,
    val completedAt: Long?,
    val createdAt: Long,
    val subtasks: List<Subtask>
)

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val name: String,
    val colorHex: Long,
    val isDefault: Boolean
)

class TaskConverters {
    @TypeConverter
    fun fromPriority(priority: TaskPriority): String = priority.name

    @TypeConverter
    fun toPriority(value: String): TaskPriority =
        runCatching { TaskPriority.valueOf(value) }.getOrDefault(TaskPriority.MEDIUM)

    @TypeConverter
    fun fromRepeat(repeat: RepeatInterval): String = repeat.name

    @TypeConverter
    fun toRepeat(value: String): RepeatInterval =
        runCatching { RepeatInterval.valueOf(value) }.getOrDefault(RepeatInterval.NONE)

    @TypeConverter
    fun fromSubtaskList(subtasks: List<Subtask>): String {
        val array = JSONArray()
        subtasks.forEach { item ->
            val obj = JSONObject()
            obj.put("id", item.id)
            obj.put("title", item.title)
            obj.put("isDone", item.isDone)
            array.put(obj)
        }
        return array.toString()
    }

    @TypeConverter
    fun toSubtaskList(json: String): List<Subtask> {
        if (json.isBlank()) return emptyList()
        return runCatching {
            val array = JSONArray(json)
            buildList {
                for (i in 0 until array.length()) {
                    val obj = array.getJSONObject(i)
                    add(
                        Subtask(
                            id = obj.optString("id"),
                            title = obj.optString("title"),
                            isDone = obj.optBoolean("isDone", false)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }
}

fun TaskEntity.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    category = category,
    priority = priority,
    dueDate = dueDate,
    repeat = repeat,
    isCompleted = isCompleted,
    completedAt = completedAt,
    createdAt = createdAt,
    subtasks = subtasks
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    category = category,
    priority = priority,
    dueDate = dueDate,
    repeat = repeat,
    isCompleted = isCompleted,
    completedAt = completedAt,
    createdAt = createdAt,
    subtasks = subtasks
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    colorHex = colorHex,
    isDefault = isDefault
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    colorHex = colorHex,
    isDefault = isDefault
)
