package com.studytracker.shared.data.task.remote

import com.studytracker.shared.data.task.remote.dto.CompleteRequest
import com.studytracker.shared.data.task.remote.dto.TaskListResponse
import com.studytracker.shared.data.task.remote.dto.TaskRequest
import com.studytracker.shared.data.task.remote.dto.TaskResponse
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.patch
import io.ktor.client.request.post
import io.ktor.client.request.setBody

internal interface TaskApi {
    suspend fun list(date: String): TaskListResponse
    suspend fun create(body: TaskRequest): TaskResponse
    suspend fun get(id: String): TaskResponse
    suspend fun update(id: String, body: TaskRequest): TaskResponse
    suspend fun complete(id: String, body: CompleteRequest): TaskResponse
    suspend fun delete(id: String)
}

internal class DefaultTaskApi(
    private val client: HttpClient,
) : TaskApi {

    override suspend fun list(date: String): TaskListResponse =
        client.get("tasks") { parameter("date", date) }.body()

    override suspend fun create(body: TaskRequest): TaskResponse =
        client.post("tasks") { setBody(body) }.body()

    override suspend fun get(id: String): TaskResponse =
        client.get("tasks/$id").body()

    override suspend fun update(id: String, body: TaskRequest): TaskResponse =
        client.patch("tasks/$id") { setBody(body) }.body()

    override suspend fun complete(id: String, body: CompleteRequest): TaskResponse =
        client.patch("tasks/$id/complete") { setBody(body) }.body()

    override suspend fun delete(id: String) {
        client.delete("tasks/$id")
    }
}
