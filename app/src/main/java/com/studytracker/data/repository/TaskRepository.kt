package com.studytracker.data.repository

import com.studytracker.data.model.Task
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Simple in-memory repository. Replace with Room/Firebase for persistence.
 */
class TaskRepository {

    private val _tasks = MutableStateFlow<List<Task>>(emptyList())
    val tasks: StateFlow<List<Task>> = _tasks.asStateFlow()

    fun addTask(task: Task) {
        _tasks.value = _tasks.value + task
    }

    fun updateTask(updated: Task) {
        _tasks.value = _tasks.value.map { if (it.id == updated.id) updated else it }
    }

    fun deleteTask(taskId: String) {
        _tasks.value = _tasks.value.filter { it.id != taskId }
    }

    fun toggleDone(taskId: String) {
        _tasks.value = _tasks.value.map {
            if (it.id == taskId) it.copy(isDone = !it.isDone) else it
        }
    }

    companion object {
        @Volatile
        private var INSTANCE: TaskRepository? = null

        fun getInstance(): TaskRepository =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: TaskRepository().also { INSTANCE = it }
            }
    }
}
