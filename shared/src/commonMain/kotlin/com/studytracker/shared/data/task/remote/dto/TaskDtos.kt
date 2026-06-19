package com.studytracker.shared.data.task.remote.dto

import kotlinx.serialization.Serializable

@Serializable
internal enum class TaskColorDto { BLUE, RED, ORANGE, GRAY, GREEN, YELLOW, TEAL, PURPLE }

@Serializable
internal enum class NotificationOffsetDto { TEN_MINUTES, ONE_HOUR, ONE_DAY }

@Serializable
internal data class TaskRequest(
    val title: String,
    val description: String? = null,
    val date: String,
    val startTime: String,
    val intervalStart: String? = null,
    val intervalEnd: String? = null,
    val color: TaskColorDto,
    val notificationOffset: NotificationOffsetDto? = null,
)

@Serializable
internal data class CompleteRequest(val isCompleted: Boolean)

@Serializable
internal data class TaskResponse(
    val id: String,
    val title: String,
    val description: String? = null,
    val date: String,
    val startTime: String,
    val intervalStart: String? = null,
    val intervalEnd: String? = null,
    val color: TaskColorDto,
    val notificationOffset: NotificationOffsetDto? = null,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String,
)

@Serializable
internal data class TaskListResponse(
    val items: List<TaskResponse>,
    val completed: Int,
    val total: Int,
)
