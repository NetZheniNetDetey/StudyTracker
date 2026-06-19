package com.studytracker.shared.data.network

internal object ApiConsts {
    const val BASE_URL: String = "https://studytracker-api.disspear574.ru/api/v1/"
}

internal fun isAuthFreePath(path: String): Boolean =
    path.endsWith("/auth/login") ||
        path.endsWith("/auth/register") ||
        path.endsWith("/auth/refresh") ||
        path.endsWith("/auth/forgot-password")
