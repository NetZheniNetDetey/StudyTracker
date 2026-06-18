package com.studytracker.data.model

import java.util.Date

data class Task(
    val id: String = java.util.UUID.randomUUID().toString(),
    val name: String,
    val description: String = "",
    val color: String = "#2B6FE8",
    val date: Date = Date(),
    val startTime: String = "00:00",
    val endTime: String = "00:00",
    val reminderMinutes: Int = -1, // -1 = off, 15, 60, 1440
    val isDone: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)
