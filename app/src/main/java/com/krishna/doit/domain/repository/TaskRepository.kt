package com.krishna.doit.domain.repository

import com.krishna.doit.domain.model.Category
import com.krishna.doit.domain.model.Task
import kotlinx.coroutines.flow.Flow

interface TaskRepository {
    fun getAllTasks(): Flow<List<Task>>
    suspend fun getTaskById(taskId: Long): Task?
    suspend fun insertTask(task: Task): Long
    suspend fun updateTask(task: Task)
    suspend fun deleteTask(taskId: Long)
    suspend fun setTaskCompleted(taskId: Long, completed: Boolean)
    suspend fun updateSortOrder(taskId: Long, sortOrder: Int)

    fun getAllCategories(): Flow<List<Category>>
    suspend fun insertCategory(category: Category): Long
    suspend fun deleteCategory(category: Category)
}
