package com.studytracker.viewmodel

import androidx.lifecycle.ViewModel
import com.studytracker.data.model.Task
import com.studytracker.data.repository.TaskRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.Date

class TaskViewModel(
    private val repository: TaskRepository = TaskRepository.getInstance()
) : ViewModel() {

    private val _task = MutableStateFlow(Task(name = ""))
    val task: StateFlow<Task> = _task.asStateFlow()

    fun loadTask(taskId: String) {
        repository.tasks.value.find { it.id == taskId }?.let {
            _task.value = it
        }
    }

    fun setName(name: String) {
        _task.value = _task.value.copy(name = name)
    }

    fun setColor(color: String) {
        _task.value = _task.value.copy(color = color)
    }

    fun setDate(date: Date) {
        _task.value = _task.value.copy(date = date)
    }

    fun setStartTime(time: String) {
        _task.value = _task.value.copy(startTime = time)
    }

    fun setEndTime(time: String) {
        _task.value = _task.value.copy(endTime = time)
    }

    fun setReminder(minutes: Int) {
        _task.value = _task.value.copy(reminderMinutes = minutes)
    }

    fun saveTask(): Boolean {
        if (_task.value.name.isBlank()) return false
        val existing = repository.tasks.value.any { it.id == _task.value.id }
        if (existing) {
            repository.updateTask(_task.value)
        } else {
            repository.addTask(_task.value)
        }
        return true
    }

    fun deleteTask() {
        repository.deleteTask(_task.value.id)
    }

    fun reminderLabel(): String = when (_task.value.reminderMinutes) {
        15 -> "За 15 мин"
        60 -> "За 1 час"
        1440 -> "За 1 день"
        else -> "Отключено"
    }
}
