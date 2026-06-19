package com.studytracker.viewmodel

import androidx.lifecycle.ViewModel
import com.studytracker.shared.domain.task.model.NewTask
import com.studytracker.shared.domain.task.model.NotificationOffset
import com.studytracker.shared.domain.task.model.TaskColor
import com.studytracker.shared.domain.task.repository.TaskRepository
import com.studytracker.shared.foundation.RepositoryResult
import com.studytracker.shared.foundation.map
import com.studytracker.shared.foundation.onSuccess
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock
import kotlin.time.ExperimentalTime

/** Editable task draft used by the detail screen. */
data class TaskDraft(
    val id: String? = null,
    val title: String = "",
    val color: TaskColor = TaskColor.BLUE,
    val date: LocalDate = today(),
    val startTime: String = "09:00",
    val endTime: String? = null,
    val notificationOffset: NotificationOffset? = null,
) {
    val isNew: Boolean get() = id == null
}

@OptIn(ExperimentalTime::class)
private fun today(): LocalDate =
    Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date

class TaskViewModel(
    private val repository: TaskRepository,
) : ViewModel() {

    private val _draft = MutableStateFlow(TaskDraft())
    val draft: StateFlow<TaskDraft> = _draft.asStateFlow()

    /** Loads an existing task into the draft. Returns false if it couldn't be fetched. */
    suspend fun loadTask(taskId: String): Boolean =
        repository.get(taskId)
            .onSuccess { task ->
                _draft.value = TaskDraft(
                    id = task.id,
                    title = task.title,
                    color = task.color,
                    date = task.date,
                    startTime = task.startTime,
                    endTime = task.intervalEnd,
                    notificationOffset = task.notificationOffset,
                )
            }
            .let { it.isRight }

    fun setTitle(title: String) { _draft.value = _draft.value.copy(title = title) }
    fun setColor(color: TaskColor) { _draft.value = _draft.value.copy(color = color) }
    fun setDate(date: LocalDate) { _draft.value = _draft.value.copy(date = date) }
    fun setStartTime(time: String) { _draft.value = _draft.value.copy(startTime = time) }
    fun setEndTime(time: String) { _draft.value = _draft.value.copy(endTime = time) }
    fun setReminder(offset: NotificationOffset?) { _draft.value = _draft.value.copy(notificationOffset = offset) }

    /** Creates or updates the task. Returns [RepositoryResult] with the saved id. */
    suspend fun save(): RepositoryResult<String>? {
        val d = _draft.value
        if (d.title.isBlank()) return null
        val payload = NewTask(
            title = d.title.trim(),
            description = null,
            date = d.date,
            startTime = d.startTime,
            intervalStart = if (d.endTime != null) d.startTime else null,
            intervalEnd = d.endTime,
            color = d.color,
            notificationOffset = d.notificationOffset,
        )
        return if (d.id == null) {
            repository.create(payload).map { it.id }
        } else {
            repository.update(d.id, payload).map { it.id }
        }
    }

    suspend fun delete(): RepositoryResult<Unit>? {
        val id = _draft.value.id ?: return null
        return repository.delete(id)
    }
}
