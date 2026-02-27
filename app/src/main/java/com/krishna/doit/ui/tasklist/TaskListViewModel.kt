package com.krishna.doit.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishna.doit.domain.model.Task
import com.krishna.doit.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class SortOption(val label: String) {
    URGENCY("Urgency"),
    DUE_DATE("Due Date"),
    CATEGORY("Category"),
}

data class TaskListUiState(
    val activeTasks: List<Task> = emptyList(),
    val completedTasks: List<Task> = emptyList(),
    val searchQuery: String = "",
    val sortOption: SortOption = SortOption.URGENCY,
    val isSearchActive: Boolean = false,
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val repository: TaskRepository,
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _sortOption = MutableStateFlow(SortOption.URGENCY)
    private val _isSearchActive = MutableStateFlow(false)

    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                repository.getAllTasks(),
                _searchQuery,
                _sortOption,
                _isSearchActive,
            ) { tasks, query, sort, searchActive ->
                val (completed, active) = tasks.partition { it.isCompleted }

                val filteredActive = if (query.isBlank()) active else active.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.description?.contains(query, ignoreCase = true) == true
                }
                val filteredCompleted = if (query.isBlank()) completed else completed.filter {
                    it.title.contains(query, ignoreCase = true) ||
                        it.description?.contains(query, ignoreCase = true) == true
                }

                val sortedActive = applySorting(filteredActive, sort)

                TaskListUiState(
                    activeTasks = sortedActive,
                    completedTasks = filteredCompleted,
                    searchQuery = query,
                    sortOption = sort,
                    isSearchActive = searchActive,
                )
            }.collect { state ->
                _uiState.value = state
            }
        }
    }

    private fun applySorting(tasks: List<Task>, sort: SortOption): List<Task> = when (sort) {
        SortOption.URGENCY -> tasks.sortedWith(
            compareBy<Task> { it.urgency.ordinal }.thenBy { it.sortOrder }
        )
        SortOption.DUE_DATE -> tasks.sortedWith(
            compareBy<Task, Long?>(nullsLast()) { it.dueDate }.thenBy { it.urgency.ordinal }
        )
        SortOption.CATEGORY -> tasks.sortedWith(
            compareBy<Task, String?>(nullsLast()) { it.category?.name }.thenBy { it.urgency.ordinal }
        )
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onSearchActiveChange(active: Boolean) {
        _isSearchActive.value = active
        if (!active) _searchQuery.value = ""
    }

    fun onSortOptionChange(option: SortOption) {
        _sortOption.value = option
    }

    fun toggleTaskCompleted(taskId: Long, completed: Boolean) {
        viewModelScope.launch {
            repository.setTaskCompleted(taskId, completed)
        }
    }

    fun deleteTask(taskId: Long) {
        viewModelScope.launch {
            repository.deleteTask(taskId)
        }
    }

    fun moveTask(fromIndex: Int, toIndex: Int) {
        _uiState.update { current ->
            val list = current.activeTasks.toMutableList()
            if (fromIndex in list.indices && toIndex in list.indices) {
                val item = list.removeAt(fromIndex)
                list.add(toIndex, item)
            }
            current.copy(activeTasks = list)
        }
    }

    fun persistSortOrders() {
        viewModelScope.launch {
            _uiState.value.activeTasks.forEachIndexed { index, task ->
                repository.updateSortOrder(task.id, index)
            }
        }
    }
}
