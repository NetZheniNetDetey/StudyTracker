package com.studytracker.shared.domain.task.model

public enum class TaskColor {
    BLUE, RED, ORANGE, GRAY, GREEN, YELLOW, TEAL, PURPLE,
}

public val TaskColor.hex: String
    get() = when (this) {
        TaskColor.BLUE -> "#2F6BFF"
        TaskColor.RED -> "#FF3B30"
        TaskColor.ORANGE -> "#FF9500"
        TaskColor.GRAY -> "#8E8E93"
        TaskColor.GREEN -> "#34C759"
        TaskColor.YELLOW -> "#FFCC00"
        TaskColor.TEAL -> "#30C0C6"
        TaskColor.PURPLE -> "#AF52DE"
    }
