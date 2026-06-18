package com.studytracker.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.studytracker.data.model.Task
import com.studytracker.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

enum class TaskFilter { ALL, ACTIVE, COMPLETED }

class HomeViewModel(
    private val repository: TaskRepository = TaskRepository.getInstance()
) : ViewModel() {

    private val _filter = MutableStateFlow(TaskFilter.ALL)
    val filter: StateFlow<TaskFilter> = _filter.asStateFlow()

    private val _filteredTasks = MutableStateFlow<List<Task>>(emptyList())
    val filteredTasks: StateFlow<List<Task>> = _filteredTasks.asStateFlow()

    val allTasks = repository.tasks

    init {
        viewModelScope.launch {
            combine(repository.tasks, _filter) { tasks, filter ->
                when (filter) {
                    TaskFilter.ALL -> tasks
                    TaskFilter.ACTIVE -> tasks.filter { !it.isDone }
                    TaskFilter.COMPLETED -> tasks.filter { it.isDone }
                }
            }.collect { _filteredTasks.value = it }
        }
    }

    fun setFilter(f: TaskFilter) {
        _filter.value = f
    }

    fun toggleDone(taskId: String) {
        repository.toggleDone(taskId)
    }

    fun activeCount(): String {
        val all = allTasks.value
        val active = all.count { !it.isDone }
        return "$active/${all.size}"
    }
}
