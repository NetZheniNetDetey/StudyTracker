package com.studytracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytracker.shared.domain.task.model.Task
import com.studytracker.shared.domain.task.repository.TaskRepository
import com.studytracker.shared.foundation.onFailure
import com.studytracker.shared.foundation.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

enum class TaskFilter { ALL, ACTIVE, COMPLETED }

class HomeViewModel(
    private val repository: TaskRepository,
) : ViewModel() {

    private val _filter = MutableStateFlow(TaskFilter.ALL)
    val filter: StateFlow<TaskFilter> = _filter.asStateFlow()

    private val _filteredTasks = MutableStateFlow<List<Task>>(emptyList())
    val filteredTasks: StateFlow<List<Task>> = _filteredTasks.asStateFlow()

    private val _progress = MutableStateFlow("0/0")
    val progress: StateFlow<String> = _progress.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    private var loaded: List<Task> = emptyList()

    @OptIn(ExperimentalTime::class)
    private fun today() = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

    fun refresh() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            repository.list(today())
                .onSuccess { list ->
                    loaded = list.items
                    _progress.value = "${list.completed}/${list.total}"
                    applyFilter()
                }
                .onFailure { _error.value = it.displayMessage ?: "Не удалось загрузить задачи" }
            _isLoading.value = false
        }
    }

    fun setFilter(f: TaskFilter) {
        _filter.value = f
        applyFilter()
    }

    fun toggleDone(task: Task) {
        viewModelScope.launch {
            repository.setCompleted(task.id, !task.isCompleted)
                .onSuccess { refresh() }
                .onFailure { _error.value = it.displayMessage ?: "Не удалось обновить задачу" }
        }
    }

    fun consumeError() {
        _error.value = null
    }

    private fun applyFilter() {
        _filteredTasks.value = when (_filter.value) {
            TaskFilter.ALL -> loaded
            TaskFilter.ACTIVE -> loaded.filter { !it.isCompleted }
            TaskFilter.COMPLETED -> loaded.filter { it.isCompleted }
        }
    }
}
