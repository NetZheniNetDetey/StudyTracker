package com.studytracker.shared.network.plugins

import io.ktor.client.HttpClientConfig
import io.ktor.client.plugins.defaultRequest
import io.ktor.http.ContentType
import io.ktor.http.contentType

public fun HttpClientConfig<*>.installDefaultRequest(
    baseUrl: String? = null,
) {
    followRedirects = true

    defaultRequest {
        contentType(ContentType.Application.Json)
        if (!baseUrl.isNullOrBlank()) {
            url(baseUrl)
        }
    }
}
