package com.krishna.doit.ui.tasklist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishna.doit.domain.model.Task
import com.krishna.doit.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TaskListUiState(
    val activeTasks: List<Task> = emptyList(),
    val completedTasks: List<Task> = emptyList(),
)

@HiltViewModel
class TaskListViewModel @Inject constructor(
    private val repository: TaskRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TaskListUiState())
    val uiState: StateFlow<TaskListUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.getAllTasks().collect { tasks ->
                val (completed, active) = tasks.partition { it.isCompleted }
                _uiState.update {
                    it.copy(
                        activeTasks = active.sortedWith(
                            compareBy<Task> { t -> t.urgency.ordinal }.thenBy { t -> t.sortOrder }
                        ),
                        completedTasks = completed,
                    )
                }
            }
        }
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
