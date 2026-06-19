package com.studytracker.shared.domain.auth.model

public data class RegisterParams(
    val email: String,
    val password: String,
    val firstName: String,
    val lastName: String,
    val middleName: String? = null,
)
