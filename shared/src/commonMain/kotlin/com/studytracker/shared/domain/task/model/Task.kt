package com.studytracker.shared.domain.task.model

import kotlinx.datetime.LocalDate

public data class Task(
    val id: String,
    val title: String,
    val description: String?,
    val date: LocalDate,
    val startTime: String,
    val intervalStart: String?,
    val intervalEnd: String?,
    val color: TaskColor,
    val notificationOffset: NotificationOffset?,
    val isCompleted: Boolean,
    val createdAt: String,
    val updatedAt: String,
)

public data class TaskList(
    val items: List<Task>,
    val completed: Int,
    val total: Int,
)

public data class NewTask(
    val title: String,
    val description: String?,
    val date: LocalDate,
    val startTime: String,
    val intervalStart: String? = null,
    val intervalEnd: String? = null,
    val color: TaskColor,
    val notificationOffset: NotificationOffset? = null,
)
