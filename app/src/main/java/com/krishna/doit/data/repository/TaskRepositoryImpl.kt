package com.krishna.doit.data.repository

import com.krishna.doit.data.local.CategoryDao
import com.krishna.doit.data.local.TaskDao
import com.krishna.doit.data.mapper.toDomain
import com.krishna.doit.data.mapper.toEntity
import com.krishna.doit.domain.model.Category
import com.krishna.doit.domain.model.Task
import com.krishna.doit.domain.repository.TaskRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TaskRepositoryImpl @Inject constructor(
    private val taskDao: TaskDao,
    private val categoryDao: CategoryDao,
) : TaskRepository {

    override fun getAllTasks(): Flow<List<Task>> =
        taskDao.getAllTasksWithCategory().map { list -> list.map { it.toDomain() } }

    override suspend fun getTaskById(taskId: Long): Task? =
        taskDao.getTaskWithCategoryById(taskId)?.toDomain()

    override suspend fun insertTask(task: Task): Long =
        taskDao.insertTask(task.toEntity())

    override suspend fun updateTask(task: Task) =
        taskDao.updateTask(task.toEntity())

    override suspend fun deleteTask(taskId: Long) =
        taskDao.deleteTaskById(taskId)

    override suspend fun setTaskCompleted(taskId: Long, completed: Boolean) =
        taskDao.setTaskCompleted(taskId, completed)

    override suspend fun updateSortOrder(taskId: Long, sortOrder: Int) =
        taskDao.updateSortOrder(taskId, sortOrder)

    override fun getAllCategories(): Flow<List<Category>> =
        categoryDao.getAllCategories().map { list -> list.map { it.toDomain() } }

    override suspend fun insertCategory(category: Category): Long =
        categoryDao.insertCategory(category.toEntity())

    override suspend fun deleteCategory(category: Category) =
        categoryDao.deleteCategory(category.toEntity())
}
