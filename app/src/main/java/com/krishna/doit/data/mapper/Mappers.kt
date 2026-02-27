package com.krishna.doit.data.mapper

import com.krishna.doit.data.local.CategoryEntity
import com.krishna.doit.data.local.TaskEntity
import com.krishna.doit.data.local.TaskWithCategory
import com.krishna.doit.domain.model.Category
import com.krishna.doit.domain.model.Task
import com.krishna.doit.domain.model.Urgency

fun TaskWithCategory.toDomain(): Task = Task(
    id = task.id,
    title = task.title,
    description = task.description,
    urgency = try { Urgency.valueOf(task.urgency) } catch (_: Exception) { Urgency.THIS_WEEK },
    dueDate = task.dueDate,
    category = category?.toDomain(),
    isCompleted = task.isCompleted,
    createdAt = task.createdAt,
    sortOrder = task.sortOrder,
)

fun Task.toEntity(): TaskEntity = TaskEntity(
    id = id,
    title = title,
    description = description,
    urgency = urgency.name,
    dueDate = dueDate,
    categoryId = category?.id,
    isCompleted = isCompleted,
    createdAt = createdAt,
    sortOrder = sortOrder,
)

fun CategoryEntity.toDomain(): Category = Category(
    id = id,
    name = name,
    color = color,
)

fun Category.toEntity(): CategoryEntity = CategoryEntity(
    id = id,
    name = name,
    color = color,
)
