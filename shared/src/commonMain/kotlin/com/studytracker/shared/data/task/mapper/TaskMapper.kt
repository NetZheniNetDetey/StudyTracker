package com.studytracker.shared.data.task.mapper

import com.studytracker.shared.data.task.remote.dto.NotificationOffsetDto
import com.studytracker.shared.data.task.remote.dto.TaskColorDto
import com.studytracker.shared.data.task.remote.dto.TaskListResponse
import com.studytracker.shared.data.task.remote.dto.TaskRequest
import com.studytracker.shared.data.task.remote.dto.TaskResponse
import com.studytracker.shared.domain.task.model.NewTask
import com.studytracker.shared.domain.task.model.NotificationOffset
import com.studytracker.shared.domain.task.model.Task
import com.studytracker.shared.domain.task.model.TaskColor
import com.studytracker.shared.domain.task.model.TaskList
import kotlinx.datetime.LocalDate

internal fun TaskResponse.toDomain(): Task = Task(
    id = id,
    title = title,
    description = description,
    date = LocalDate.parse(date),
    startTime = startTime,
    intervalStart = intervalStart,
    intervalEnd = intervalEnd,
    color = color.toDomain(),
    notificationOffset = notificationOffset?.toDomain(),
    isCompleted = isCompleted,
    createdAt = createdAt,
    updatedAt = updatedAt,
)

internal fun TaskListResponse.toDomain(): TaskList = TaskList(
    items = items.map { it.toDomain() },
    completed = completed,
    total = total,
)

internal fun NewTask.toRequest(): TaskRequest = TaskRequest(
    title = title,
    description = description,
    date = date.toString(),
    startTime = startTime,
    intervalStart = intervalStart,
    intervalEnd = intervalEnd,
    color = color.toDto(),
    notificationOffset = notificationOffset?.toDto(),
)

internal fun TaskColorDto.toDomain(): TaskColor = when (this) {
    TaskColorDto.BLUE -> TaskColor.BLUE
    TaskColorDto.RED -> TaskColor.RED
    TaskColorDto.ORANGE -> TaskColor.ORANGE
    TaskColorDto.GRAY -> TaskColor.GRAY
    TaskColorDto.GREEN -> TaskColor.GREEN
    TaskColorDto.YELLOW -> TaskColor.YELLOW
    TaskColorDto.TEAL -> TaskColor.TEAL
    TaskColorDto.PURPLE -> TaskColor.PURPLE
}

internal fun TaskColor.toDto(): TaskColorDto = when (this) {
    TaskColor.BLUE -> TaskColorDto.BLUE
    TaskColor.RED -> TaskColorDto.RED
    TaskColor.ORANGE -> TaskColorDto.ORANGE
    TaskColor.GRAY -> TaskColorDto.GRAY
    TaskColor.GREEN -> TaskColorDto.GREEN
    TaskColor.YELLOW -> TaskColorDto.YELLOW
    TaskColor.TEAL -> TaskColorDto.TEAL
    TaskColor.PURPLE -> TaskColorDto.PURPLE
}

internal fun NotificationOffsetDto.toDomain(): NotificationOffset = when (this) {
    NotificationOffsetDto.TEN_MINUTES -> NotificationOffset.TEN_MINUTES
    NotificationOffsetDto.ONE_HOUR -> NotificationOffset.ONE_HOUR
    NotificationOffsetDto.ONE_DAY -> NotificationOffset.ONE_DAY
}

internal fun NotificationOffset.toDto(): NotificationOffsetDto = when (this) {
    NotificationOffset.TEN_MINUTES -> NotificationOffsetDto.TEN_MINUTES
    NotificationOffset.ONE_HOUR -> NotificationOffsetDto.ONE_HOUR
    NotificationOffset.ONE_DAY -> NotificationOffsetDto.ONE_DAY
}
