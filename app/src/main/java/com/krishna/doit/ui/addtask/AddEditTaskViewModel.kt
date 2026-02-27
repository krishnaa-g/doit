package com.krishna.doit.ui.addtask

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.krishna.doit.domain.model.Category
import com.krishna.doit.domain.model.Task
import com.krishna.doit.domain.model.Urgency
import com.krishna.doit.domain.repository.TaskRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddEditTaskUiState(
    val title: String = "",
    val description: String = "",
    val urgency: Urgency = Urgency.THIS_WEEK,
    val dueDate: Long? = null,
    val selectedCategory: Category? = null,
    val isEditing: Boolean = false,
    val titleError: Boolean = false,
)

sealed interface AddEditTaskEvent {
    data object TaskSaved : AddEditTaskEvent
}

@HiltViewModel
class AddEditTaskViewModel @Inject constructor(
    private val repository: TaskRepository,
    savedStateHandle: SavedStateHandle,
) : ViewModel() {

    private val taskId: Long = savedStateHandle.get<Long>("taskId") ?: -1L
    private var existingTask: Task? = null

    private val _uiState = MutableStateFlow(AddEditTaskUiState())
    val uiState: StateFlow<AddEditTaskUiState> = _uiState.asStateFlow()

    private val _events = MutableSharedFlow<AddEditTaskEvent>()
    val events = _events.asSharedFlow()

    val categories: StateFlow<List<Category>> = repository.getAllCategories()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        if (taskId != -1L) {
            viewModelScope.launch {
                repository.getTaskById(taskId)?.let { task ->
                    existingTask = task
                    _uiState.update {
                        it.copy(
                            title = task.title,
                            description = task.description.orEmpty(),
                            urgency = task.urgency,
                            dueDate = task.dueDate,
                            selectedCategory = task.category,
                            isEditing = true,
                        )
                    }
                }
            }
        }
    }

    fun onTitleChange(title: String) {
        _uiState.update { it.copy(title = title, titleError = false) }
    }

    fun onDescriptionChange(description: String) {
        _uiState.update { it.copy(description = description) }
    }

    fun onUrgencyChange(urgency: Urgency) {
        _uiState.update { it.copy(urgency = urgency) }
    }

    fun onDueDateChange(dueDate: Long?) {
        _uiState.update { it.copy(dueDate = dueDate) }
    }

    fun onCategorySelected(category: Category?) {
        _uiState.update { it.copy(selectedCategory = category) }
    }

    fun addCategory(name: String, color: Long) {
        viewModelScope.launch {
            val id = repository.insertCategory(Category(name = name, color = color))
            val newCat = Category(id = id, name = name, color = color)
            _uiState.update { it.copy(selectedCategory = newCat) }
        }
    }

    fun saveTask() {
        val current = _uiState.value
        if (current.title.isBlank()) {
            _uiState.update { it.copy(titleError = true) }
            return
        }

        viewModelScope.launch {
            val task = Task(
                id = existingTask?.id ?: 0L,
                title = current.title.trim(),
                description = current.description.trim().ifBlank { null },
                urgency = current.urgency,
                dueDate = current.dueDate,
                category = current.selectedCategory,
                isCompleted = existingTask?.isCompleted ?: false,
                createdAt = existingTask?.createdAt ?: System.currentTimeMillis(),
                sortOrder = existingTask?.sortOrder ?: 0,
            )
            if (existingTask != null) {
                repository.updateTask(task)
            } else {
                repository.insertTask(task)
            }
            _events.emit(AddEditTaskEvent.TaskSaved)
        }
    }
}
