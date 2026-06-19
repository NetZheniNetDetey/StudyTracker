package com.studytracker.shared.domain.task.repository

import com.studytracker.shared.domain.task.model.NewTask
import com.studytracker.shared.domain.task.model.Task
import com.studytracker.shared.domain.task.model.TaskList
import com.studytracker.shared.foundation.RepositoryResult
import kotlinx.datetime.LocalDate

public interface TaskRepository {

    public suspend fun list(date: LocalDate): RepositoryResult<TaskList>

    public suspend fun create(task: NewTask): RepositoryResult<Task>

    public suspend fun get(id: String): RepositoryResult<Task>

    public suspend fun update(id: String, task: NewTask): RepositoryResult<Task>

    public suspend fun setCompleted(id: String, completed: Boolean): RepositoryResult<Task>

    public suspend fun delete(id: String): RepositoryResult<Unit>
}
