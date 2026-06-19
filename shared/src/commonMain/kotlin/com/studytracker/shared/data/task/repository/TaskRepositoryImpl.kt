package com.studytracker.shared.data.task.repository

import com.studytracker.shared.data.task.mapper.toDomain
import com.studytracker.shared.data.task.mapper.toRequest
import com.studytracker.shared.data.task.remote.TaskApi
import com.studytracker.shared.data.task.remote.dto.CompleteRequest
import com.studytracker.shared.domain.task.model.NewTask
import com.studytracker.shared.domain.task.model.Task
import com.studytracker.shared.domain.task.model.TaskList
import com.studytracker.shared.domain.task.repository.TaskRepository
import com.studytracker.shared.foundation.RepositoryResult
import com.studytracker.shared.foundation.emptyMapper
import com.studytracker.shared.foundation.repositoryExecute
import kotlinx.datetime.LocalDate

internal class TaskRepositoryImpl(
    private val api: TaskApi,
) : TaskRepository {

    override suspend fun list(date: LocalDate): RepositoryResult<TaskList> =
        repositoryExecute(block = { api.list(date.toString()) }, mapper = { it.toDomain() })

    override suspend fun create(task: NewTask): RepositoryResult<Task> =
        repositoryExecute(block = { api.create(task.toRequest()) }, mapper = { it.toDomain() })

    override suspend fun get(id: String): RepositoryResult<Task> =
        repositoryExecute(block = { api.get(id) }, mapper = { it.toDomain() })

    override suspend fun update(id: String, task: NewTask): RepositoryResult<Task> =
        repositoryExecute(block = { api.update(id, task.toRequest()) }, mapper = { it.toDomain() })

    override suspend fun setCompleted(id: String, completed: Boolean): RepositoryResult<Task> =
        repositoryExecute(block = { api.complete(id, CompleteRequest(completed)) }, mapper = { it.toDomain() })

    override suspend fun delete(id: String): RepositoryResult<Unit> =
        repositoryExecute(block = { api.delete(id) }, mapper = ::emptyMapper)
}
